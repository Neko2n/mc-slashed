package nekotune.minecraft.slashed.common.core.extension.player;

import javax.annotation.Nullable;

import nekotune.minecraft.slashed.client.extension.model.SlashedItemInHandRenderer_;
import nekotune.minecraft.slashed.common.SlashedConfig;
import nekotune.minecraft.slashed.common.SlashedDependencies;
import nekotune.minecraft.slashed.common.core.definition.WeaponCapability;
import nekotune.minecraft.slashed.common.core.definition.WeaponType;
import nekotune.minecraft.slashed.common.core.extension.SlashedItemStack_;
import nekotune.minecraft.slashed.common.core.extension.SlashedItem_;
import nekotune.minecraft.slashed.common.core.network.payload.SwingBroadcastPayload;
import nekotune.minecraft.slashed.common.core.network.payload.SwingPayload;
import nekotune.minecraft.slashed.common.integration.reliablegliders.SlashedReliableGlidersIntegration;
import nekotune.minecraft.platform_api.api.Platform;
import io.netty.buffer.ByteBuf;
import net.minecraft.core.Holder;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.util.ByIdMap;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.HitResult;

public final class PlayerHand {

    public final SlashedPlayer_ slashedPlayer;
    public final InteractionHand interactionHand;
    private long equipTicker = 0;
    private float swingRecovery = 1f;
    private ItemStack lastHeldItem = ItemStack.EMPTY;
    private @Nullable Swing activeSwing = null;
    private @Nullable Swing lastSwing = null;
    private Swing.Type lastSwingType = Swing.Type.ATTACK;
    private ItemStack lastSwingItem = ItemStack.EMPTY;
    private long ticksSinceLastSwing = 0;
    private boolean lastSwingWasFlipped = false;
    private long swingFXCooldownTicks = 0;

    public PlayerHand(final SlashedPlayer_ slashedPlayer, final InteractionHand hand) {
        this.slashedPlayer = slashedPlayer;
        this.interactionHand = hand;
    }

    /**
     * @see SlashedPlayer_#tick
     */
    public void tick() {
        this.equipTicker++;
        final ItemStack heldItem = this.getItemInHand();
        if (!SlashedItemStack_.sameItemIgnoreDurability(heldItem, this.lastHeldItem)) {
            this.equipTicker = 0;
            this.swingRecovery = 1f;
            this.lastHeldItem = heldItem;
        } else {
            this.swingRecovery = this.getSwingRecovery(1f);
        }

        final @Nullable Swing swing = this.getLastSwing();
        if (swing != null) {
            swing.tick();
            if (swing.getProgress(0f) >= 1f) {
                this.activeSwing = null;
            }
        }

        this.ticksSinceLastSwing++;
        this.swingFXCooldownTicks = Math.max(this.swingFXCooldownTicks - 1, 0);
    }

    public long ticksSinceLastSwing() {
        return this.ticksSinceLastSwing;
    }

    public Swing.Type lastSwingType() {
        return this.lastSwingType;
    }

    public boolean isOffhand() {
        return this.interactionHand == InteractionHand.OFF_HAND;
    }

    /**
     * @return The item the player is currently holding in this hand
     */
    public ItemStack getItemInHand() {
        return this.slashedPlayer.player.getItemInHand(this.interactionHand);
    }

    /**
     * @return The attack strength delay of the currently held item, in partial
     *         ticks.
     */
    public float getCurrentItemAttackStrengthDelay() {
        final ItemStack heldItem = this.slashedPlayer.player.getItemInHand(this.interactionHand);
        final @Nullable WeaponType weapon = SlashedItem_.asWeapon(heldItem);
        if (weapon != null && weapon.cooldownRequirement() == 0f)
            return Float.MIN_NORMAL;
        return (float) (1f / this.getAttributeValue(Attributes.ATTACK_SPEED) * 20f);
    }

    /**
     * Gets the current value of the given attribute for this hand.
     *
     * @param attribute The attribute to read
     * @return The attribute's value, or 0 if the player doesn't have the attribute
     * @implNote Includes modifiers from other sources, like status effects and
     *           armor.
     */
    public double getAttributeValue(final Holder<Attribute> attribute) {
        final Player player = this.slashedPlayer.player;
        if (this.interactionHand == InteractionHand.MAIN_HAND)
            return player.getAttributeValue(attribute);

        final @Nullable AttributeInstance instance = player.getAttributes().getInstance(attribute);
        if (instance == null)
            return 0D;
        final AttributeInstance copy = new AttributeInstance(attribute, $ -> {
        });
        copy.replaceFrom(instance);
        player.getMainHandItem().forEachModifier(EquipmentSlot.MAINHAND, (other, modifier) -> {
            if (other.value() == attribute.value())
                copy.removeModifier(modifier.id());
        });
        player.getItemInHand(this.interactionHand).forEachModifier(EquipmentSlot.MAINHAND, (other, modifier) -> {
            if (other.value() == attribute.value()) {
                copy.removeModifier(modifier.id());
                copy.addTransientModifier(modifier);
            }
        });
        return copy.getValue();
    }

    /**
     * @return The progress of recovering from a non-mining swing,
     *         in the range of 0-1.
     */
    public float getSwingRecovery(final float adjustTicks) {
        final float delta = adjustTicks / this.getCurrentItemAttackStrengthDelay();
        return Math.clamp(this.swingRecovery + delta, 0f, 1f);
    }

    /**
     * @return The progress of equipping a new item, in the range of 0-1.
     */
    public float getEquipProgress(final float adjustTicks) {
        final float d = this.getCurrentItemAttackStrengthDelay();
        return Mth.clamp(((float) this.equipTicker + adjustTicks) / d, 0.0f, 1.0f);
    }

    /**
     * @return Whether the hand has recovered from an attack.
     */
    public boolean isSwingRecovered() {
        final float leniency = this.slashedPlayer.player.level().isClientSide()
                ? 0f
                : SlashedConfig.NETWORK_LENIENCY.get().floatValue();
        return SlashedConfig.CAN_ATTACK_ON_COOLDOWN.get()
                || this.getSwingRecovery(leniency) >= 0.8f;
    }

    public void onAttack(final Entity target) {
        final SlashedPlayer_ slashedPlayer = this.slashedPlayer;
        final Player player = slashedPlayer.player;

        if (target instanceof LivingEntity) {
            final SlashedItem_ slashedItem = SlashedItem_.get(player.getWeaponItem().getItem());
            final @Nullable WeaponType heldWeapon = slashedItem
                    .asWeapon();
            if (heldWeapon != null) {

                // Accrue heat when attacking
                if (heldWeapon.capabilities().contains(WeaponCapability.HEAT)) {
                    float heatGain = SlashedConfig.HEAT_PER_HIT.get().floatValue();
                    if (heldWeapon.critCondition().shouldCrit(player, target))
                        heatGain *= 2f;
                    this.slashedPlayer.attackHeat.add(heatGain);
                }

                // Play weapon-specific hit effects
                heldWeapon.effects().hit().ifPresent(hitEffect -> hitEffect.play(player, target));
            }
        }
    }

    /**
     * @return Whether this hand can be used
     */
    public boolean canUseHand() {
        if (SlashedDependencies.RELIABLE_GLIDERS.isLoaded()) {
            if (!SlashedReliableGlidersIntegration
                    .canUseHand(this.slashedPlayer.player, this.interactionHand))
                return false;
        }
        return true;
    }

    /**
     * Checks if the hand can swing.
     * 
     * @return Whether the hand can swing
     */
    public boolean canSwing() {
        if (!this.isSwingRecovered()
                || !this.canUseHand())
            return false;
        return true;
    }

    /**
     * Checks if the hand can swing.
     * 
     * @param swingType The type of swing / what's being swung at
     * @return Whether the hand can swing
     */
    public boolean canSwing(final Swing.Type swingType) {
        if (!this.canSwing())
            return false;

        if (swingType == Swing.Type.ATTACK) {
            final @Nullable WeaponType heldWeapon = SlashedItem_.asWeapon(this.getItemInHand());
            if (!this.isOffhand()
                    && heldWeapon != null
                    && heldWeapon.chargeRequirement() > 0f
                    && this.slashedPlayer.attackCharge.getSwingCharge(0f) < 0.8f)
                return false;
            final float leniency = this.slashedPlayer.player.level().isClientSide()
                    ? 0f
                    : SlashedConfig.NETWORK_LENIENCY.get().floatValue();
            if (this.getEquipProgress(leniency) <= 0.8f)
                return false;
        }

        final ItemStack heldItem = this.getItemInHand();
        final SlashedItem_ slashedItem = SlashedItem_.get(heldItem.getItem());
        final @Nullable WeaponType heldWeapon = slashedItem.asWeapon();

        final boolean isSpamAttack = heldWeapon != null
                && heldWeapon.cooldownRequirement() == 0f
                && swingType == Swing.Type.ATTACK;

        final @Nullable Swing active = this.getActiveSwing();
        if (active != null && !isSpamAttack) {
            if (this.slashedPlayer.isDualWielding()
                    || active.getProgress(1f) < 0.5f)
                return false;
        }

        if (this.isOffhand()) {
            if (!this.slashedPlayer.isOffhandEnabled())
                return false;
            if (heldWeapon == null || !heldWeapon.capabilities().contains(WeaponCapability.DUAL_WIELD))
                return false;
            if (swingType != Swing.Type.ATTACK)
                return false;
            final float leniency = this.slashedPlayer.player.level().isClientSide()
                    ? 0f
                    : SlashedConfig.NETWORK_LENIENCY.get().floatValue();
            if (this.slashedPlayer.mainhand.getSwingRecovery(leniency) < 0.6f)
                return false;
        }

        return true;
    }

    public boolean canSwing(final HitResult swingAt) {
        return this.canSwing(Swing.Type.fromHitResult(swingAt.getType()));
    }

    /**
     * Tries to swing the hand at the given target.
     * 
     * @param swingAt The exact target being swung at
     * @return True if the swing succeeded, false if it failed.
     */
    public boolean trySwing(final HitResult swingAt) {
        if (!this.canSwing(swingAt))
            return false;
        this.swing(swingAt);
        return true;
    }

    /**
     * Tries to swing the hand.
     * 
     * @param swingType The type of swing / what's being swung at
     * @return True if the swing succeeded, false if it failed.
     */
    public boolean trySwing(final Swing.Type swingType) {
        if (!this.canSwing(swingType))
            return false;
        this.swing(swingType);
        return true;
    }

    private void swing(final HitResult swingAt) {
        final Swing.Type swingType = Swing.Type.fromHitResult(swingAt.getType());
        this.swing(swingType);
    }

    private void swing(final Swing.Type swingType) {
        final Player player = this.slashedPlayer.player;

        final ItemStack swingItem = player.getItemInHand(this.interactionHand);
        final boolean isDualWielding = this.slashedPlayer.isDualWielding();
        final boolean isFlippedDirection;
        if (isDualWielding && this.isOffhand()) {
            isFlippedDirection = true;
        } else {
            final boolean isSameItem = SlashedItemStack_
                    .sameItemIgnoreDurability(this.lastSwingItem, swingItem);
            final boolean isSameHand = this.slashedPlayer.lastSwingHand() == this;
            final @Nullable WeaponType weapon = SlashedItem_.asWeapon(swingItem);
            final boolean isSpamWeapon = weapon != null
                    && weapon.cooldownRequirement() == 0f;
            isFlippedDirection = this.ticksSinceLastSwing <= 5
                    && isSpamWeapon
                    && !this.lastSwingWasFlipped
                    && isSameItem
                    && isSameHand;
        }

        float duration = 6f;
        final @Nullable WeaponType weapon = SlashedItem_.get(swingItem.getItem()).asWeapon();
        if (weapon != null && (swingType != Swing.Type.DIG || !weapon.vanillaMining())) {
            duration = this.getCurrentItemAttackStrengthDelay();
        }
        final boolean isHeavy = this.slashedPlayer.attackCharge.shouldHeavyAttack();
        final Swing swing = new Swing(swingItem, this.interactionHand, swingType, duration,
                isHeavy, this.activeSwing);
        if (duration > 0f)
            this.activeSwing = swing;
        this.lastSwing = swing;
        this.slashedPlayer.attackCharge.consume();

        if (swingType == Swing.Type.ATTACK) {
            this.slashedPlayer.startAttack(this, this.getSwingRecovery(0.5f));
        }
        this.swingRecovery = 0f;

        if (player.isLocalPlayer()) {
            Platform.get().network().sendToServer(
                    new SwingPayload(this.interactionHand, swingType));
        } else if (!player.level().isClientSide()) {
            Platform.get().network().sendToClientsTrackingEntity(player,
                    new SwingBroadcastPayload(player.getId(), this.interactionHand, swingType));
        }

        final ItemStack heldItem = player.getItemInHand(this.interactionHand);
        final SlashedItem_ slashedItem = SlashedItem_.get(heldItem.getItem());
        final @Nullable WeaponType heldWeapon = slashedItem.asWeapon();
        if (heldWeapon != null
                && this.swingFXCooldownTicks == 0) {
            heldWeapon.effects().swing()
                    .ifPresent(swingEffect -> swingEffect.play(player, isFlippedDirection));
            final boolean isLocalClient = player.isLocalPlayer() && player.level().isClientSide();
            this.swingFXCooldownTicks = isLocalClient ? 1 : 4;
        }

        this.lastSwingType = swingType;
        this.lastSwingItem = swingItem;
        this.lastSwingWasFlipped = isFlippedDirection;
        this.ticksSinceLastSwing = 0;
    }

    /**
     * Gets the currently active swing for this hand.
     * 
     * @return The active swing, or null if the hand is not swinging.
     */
    public @Nullable Swing getActiveSwing() {
        return this.activeSwing;
    }

    /**
     * Gets the last swing this hand executed.
     * 
     * @return The last swing, or null if the hand has never swung.
     */
    public @Nullable Swing getLastSwing() {
        return this.lastSwing;
    }

    public final class Swing {

        public final ItemStack swingItem;
        public final InteractionHand hand;
        public final Swing.Type swingType;
        public final float durationTicks;
        public final boolean isHeavy;
        private final @Nullable Swing interrupted;
        private int ticks = -2;

        protected Swing(final ItemStack swingItem, final InteractionHand hand,
                final Swing.Type swingType, final float durationTicks,
                final boolean isHeavy, final @Nullable Swing interrupted) {
            this.swingItem = swingItem;
            this.hand = hand;
            this.swingType = swingType;
            this.durationTicks = durationTicks;
            this.isHeavy = isHeavy;
            this.interrupted = interrupted;
        }

        protected void tick() {
            this.ticks++;
        }

        /**
         * Gets the current progress of the swing.
         * 
         * @param partialTicks Offset in partial ticks to read the progress at
         * @return The progress value of the swing, in the range of [0, 1)
         */
        public float getProgress(final float partialTicks) {
            return Mth.clamp((this.ticks + partialTicks) / this.durationTicks, 0f, 1f);
        }

        /**
         * Gets the current progress of the swing animation.
         * 
         * @param partialTicks  Offset in partial ticks to read the progress at
         * @param durationTicks The duration of the animation in partial ticks
         * @return The progress value of the swing animation, in the range of [0, 1]
         * @see SlashedItemInHandRenderer_
         * @implNote Accounts for interrupted swings, lerping between them
         */
        public float getAnimationProgress(final float partialTicks,
                final float durationTicks) {
            final float interruptedProgress = interrupted == null
                    ? 0f
                    : interrupted.getProgress(1f);
            if (this.ticks < 0 && interruptedProgress > 0f)
                return Mth.lerp(partialTicks, interruptedProgress, 1f);
            return Mth.clamp((this.ticks + partialTicks) / durationTicks, 0f, 1f);
        }

        public static enum Type {
            ATTACK,
            DIG;

            public static final StreamCodec<ByteBuf, Swing.Type> STREAM_CODEC = ByteBufCodecs.idMapper(
                    ByIdMap.continuous(Swing.Type::ordinal, Swing.Type.values(),
                            ByIdMap.OutOfBoundsStrategy.ZERO),
                    Swing.Type::ordinal);

            public static Swing.Type fromHitResult(final HitResult.Type hitType) {
                return switch (hitType) {
                    case BLOCK -> Swing.Type.DIG;
                    case ENTITY, MISS -> Swing.Type.ATTACK;
                };
            }
        }
    }
}