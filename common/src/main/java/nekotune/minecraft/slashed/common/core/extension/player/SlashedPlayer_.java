package nekotune.minecraft.slashed.common.core.extension.player;

import java.util.Set;
import java.util.function.Consumer;

import javax.annotation.Nullable;
import javax.annotation.ParametersAreNonnullByDefault;

import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import nekotune.minecraft.slashed.mixin.ClassExtensionMixin;
import nekotune.minecraft.slashed.mixin.minecraft.client.MinecraftMixin;
import nekotune.minecraft.slashed.mixin.minecraft.common.PlayerMixin;
import nekotune.minecraft.slashed.common.SlashedConfig;
import nekotune.minecraft.slashed.common.core.definition.WeaponAttack.SweepingCapability;
import nekotune.minecraft.slashed.common.core.definition.WeaponAttack;
import nekotune.minecraft.slashed.common.core.definition.WeaponCapability;
import nekotune.minecraft.slashed.common.core.definition.WeaponType;
import nekotune.minecraft.slashed.common.core.definition.effect.HitEffect;
import nekotune.minecraft.slashed.common.core.extension.SlashedItemStack_;
import nekotune.minecraft.slashed.common.core.extension.SlashedItem_;
import net.minecraft.SharedConstants;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.stats.Stats;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

// TODO bonus damage and FX for charged/heavy attacks
/**
 * Extended logic appended to Player entities.
 * 
 * @see PlayerMixin
 */
@ParametersAreNonnullByDefault
public final class SlashedPlayer_ {

    static final int DUAL_WIELD_FLIP_WINDOW_TICKS = 10;

    /**
     * @see PlayerMixin#slashed$hookDefineSynchedData
     */
    public static void defineSynchedData(final SynchedEntityData.Builder builder, final SynchedData synchedData) {
        builder.define(synchedData.attackHeat(), 0f);
        builder.define(synchedData.blockingStrength(), 1f);
        builder.define(synchedData.isCharging(), false);
    }

    /**
     * Returns the extension associated with the given player.
     * 
     * @param player The player to get the extension for
     * @return SlashedPlayer extension for the given player
     */
    @SuppressWarnings("unchecked")
    public static SlashedPlayer_ get(final Player player) {
        return ((ClassExtensionMixin<SlashedPlayer_>) player).slashed$getExtension();
    }

    public final Player player;

    public final BlockingStateTracker blockingState;
    public final AttackHeatTracker attackHeat;
    public final AttackChargeTracker attackCharge;
    public final PlayerHand mainhand = new PlayerHand(this, InteractionHand.MAIN_HAND);
    public final PlayerHand offhand = new PlayerHand(this, InteractionHand.OFF_HAND);
    public final Set<PlayerHand> hands = Set.of(this.mainhand, this.offhand);

    protected PlayerHand lastSwingHand = this.mainhand;
    protected @Nullable PlayerHand.Swing pendingAttackSwing = null;
    protected @Nullable PlayerHand.Swing activeAttackSwing = null;
    protected int dualWieldFlipTicks = 0;
    private boolean exposeRealOffhand = false;

    public SlashedPlayer_(final Player player, final SynchedData synchedData) {
        this.player = player;

        this.blockingState = new BlockingStateTracker(this, synchedData.blockingStrength());
        this.attackHeat = new AttackHeatTracker(this, synchedData.attackHeat());
        this.attackCharge = new AttackChargeTracker(this, synchedData.isCharging());
    }

    /**
     * @return The player's hands
     */
    public Set<PlayerHand> hands() {
        return this.hands;
    }

    /**
     * @return False if the offhand should be unusable, true normally.
     */
    public boolean isOffhandEnabled() {
        final ItemStack mainHandItem = this.player.getMainHandItem();
        if (!mainHandItem.isEmpty()
                && SlashedItemStack_.get(mainHandItem).isTwoHanded())
            return false;
        final ItemStack offHandItem = this.player.getInventory().offhand.get(0);
        if (!offHandItem.isEmpty()
                && SlashedItemStack_.get(offHandItem).isTwoHanded())
            return false;
        return true;
    }

    /**
     * Runs the given action with the item in the player's offhand slot exposed.
     * 
     * @param action The action to run while the offhand item is exposed
     * @apiNote When {@link SlashedPlayer_#isOffhandEnabled} is false, the offhand
     *          is shown as empty. Use this method to guard against conditions which
     *          may cause the player to lose the item.
     * @see SlashedPlayer_#getItemBySlot
     * @see ServerGamePacketListenerImplMixin#slashed$swapRealOffhand
     */
    public void withRealOffhand(final Runnable action) {
        final boolean previous = this.exposeRealOffhand;
        this.exposeRealOffhand = true;
        try {
            action.run();
        } finally {
            this.exposeRealOffhand = previous;
        }
    }

    /**
     * @return Whether the player is currently dual-wielding weapons
     */
    public boolean isDualWielding() {
        final Item offhandItem = this.player.getOffhandItem().getItem();
        final @Nullable WeaponType offhandWeapon = SlashedItem_.get(offhandItem).asWeapon();
        return this.isOffhandEnabled()
                && offhandWeapon != null
                && offhandWeapon.capabilities().contains(WeaponCapability.DUAL_WIELD);
    }

    /**
     * @return The last hand the player swung with
     */
    public PlayerHand getLastSwingHand() {
        return this.lastSwingHand;
    }

    /**
     * @return The active swing representing the current ongoing attack, or null if
     *         there is no active attack resulting from a swing at the given moment.
     * @see PlayerHand#swing Assignment
     * @see SlashedPlayer_#attack$RETURN Cleanup
     */
    public @Nullable PlayerHand.Swing getActiveAttackSwing() {
        return this.activeAttackSwing;
    }

    /**
     * @see PlayerMixin#slashed$hookTick
     */
    public void tick(final CallbackInfo ci) {
        this.blockingState.tick();
        this.attackHeat.tick();
        this.attackCharge.tick();
        this.mainhand.tick();
        this.offhand.tick();

        this.dualWieldFlipTicks = Math.max(this.dualWieldFlipTicks - 1, 0);

        // Drain blocking strength while holding block
        if (this.player.isBlocking()) {
            final @Nullable ItemStack blockingItem = this.blockingState.lastBlockItem;
            final boolean isBlade = blockingItem != null
                    && SlashedItem_.get(blockingItem.getItem()).canBlock();
            final float blockingTimerSeconds = isBlade
                    ? SlashedConfig.WEAPON_BLOCK_TIMER.get().floatValue()
                    : SlashedConfig.SHIELD_BLOCK_TIMER.get().floatValue();
            this.blockingState.blockingStrengthDrainPerTick = blockingTimerSeconds == 0f
                    ? 0f
                    : 1f / (blockingTimerSeconds * SharedConstants.TICKS_PER_SECOND);
        } else {
            this.blockingState.blockingStrengthDrainPerTick = 0f;
        }
    }

    /**
     * @see PlayerMixin#slashed$wrapAttack
     */
    public void attack$WRAP(final Entity target, final Consumer<Entity> original) {
        final @Nullable PlayerHand.Swing previous = this.activeAttackSwing;
        this.activeAttackSwing = this.pendingAttackSwing;
        this.pendingAttackSwing = null;
        try {
            original.accept(target);
        } finally {
            this.activeAttackSwing = previous;
        }
    }

    /**
     * @see PlayerMixin#slashed$hookSuccessfulAttack
     */
    public void attack$TAIL(final Entity target) {
        if (this.player.isAutoSpinAttack()
                || !(target instanceof LivingEntity))
            return;

        final @Nullable PlayerHand.Swing swing = this.getActiveAttackSwing();
        if (swing != null) {

            final ItemStack weaponItem = swing != null
                    ? swing.itemInHand
                    : this.player.getWeaponItem();
            final @Nullable WeaponType heldWeapon = SlashedItem_.asWeapon(weaponItem);
            if (heldWeapon == null)
                return;

            // Accrue heat when attacking
            if (heldWeapon.capabilities().contains(WeaponCapability.HEAT)) {
                float heatGain = SlashedConfig.HEAT_PER_HIT.get().floatValue();
                if (heldWeapon.critCondition().shouldCrit(this.player, target, swing.hand))
                    heatGain *= 2f;
                this.attackHeat.add(heatGain);
            }

            // Play weapon-specific hit effects
            final @Nullable HitEffect hitEffect = heldWeapon.effects().hit();
            if (hitEffect != null)
                hitEffect.play(this.player, target);
        }

        if (this.player.level() instanceof final ServerLevel serverLevel) {

            // Sweep attack
            this.sweepAttack(serverLevel, target);
        }
    }

    private void sweepAttack(final ServerLevel level, final Entity target) {
        final @Nullable PlayerHand.Swing swing = this.getActiveAttackSwing();
        final ItemStack weaponItem = swing != null
                ? swing.itemInHand
                : this.player.getWeaponItem();
        final @Nullable WeaponType heldWeapon = SlashedItem_.asWeapon(weaponItem);
        if (heldWeapon == null)
            return;
        final @Nullable WeaponAttack attack = swing != null
                ? swing.attack
                : heldWeapon.attack();
        if (attack == null)
            return;
        final @Nullable SweepingCapability sweeping = attack.sweeping();
        if (sweeping == null)
            return;
        final float swingStrength = swing != null
                ? swing.strength
                : 1f;
        final DamageSource source = this.player.damageSources().playerAttack(this.player);
        final float damage = (float) (swing != null
                ? swing.hand.getAttributeValueAsMainhand(Attributes.ATTACK_DAMAGE)
                : this.player.getAttributeValue(Attributes.ATTACK_DAMAGE));
        final float ratio = (float) (swing != null
                ? swing.hand.getAttributeValueAsMainhand(Attributes.SWEEPING_DAMAGE_RATIO)
                : this.player.getAttributeValue(Attributes.SWEEPING_DAMAGE_RATIO));
        final float scale = Mth.lerp(ratio, sweeping.damageScale(), 1f);
        final float yaw = this.player.getYRot() * Mth.DEG_TO_RAD;
        final Vec3 inflate = sweeping.targetBoundingBoxAdjustment();
        final AABB area = target.getBoundingBox().inflate(inflate.x, inflate.y, inflate.z);

        for (final LivingEntity other : level.getEntitiesOfClass(LivingEntity.class, area)) {
            if (other == this.player
                    || other == target
                    || this.player.isAlliedTo(other)
                    || (other instanceof final ArmorStand stand && stand.isMarker())
                    || !this.player.canInteractWithEntity(other.getBoundingBox(),
                            sweeping.reachDistanceAdjustment()))
                continue;
            final float enchantBonus = EnchantmentHelper.modifyDamage(level, weaponItem, other, source, damage)
                    - damage;
            if (other.hurt(source, (damage + enchantBonus * swingStrength) * scale)) {
                other.knockback(0.4F, Mth.sin(yaw), -Mth.cos(yaw));
                EnchantmentHelper.doPostAttackEffects(level, other, source);
            }
        }
    }

    /**
     * Only runs on the server-side due to how {@link Player#hurt} works
     * 
     * @see PlayerMixin#slashed$hookHurt
     */
    public void hurt(final DamageSource source, final float amount,
            final CallbackInfoReturnable<Boolean> cir) {

        // Reset heat when you take damage
        if (cir.getReturnValue()) {
            if (SlashedConfig.HEAT_RESETS_ON_HURT.get()) {
                this.attackHeat.set(0f);
            }
        }
    }

    /**
     * @see MinecraftMixin#slashed$hookSwing
     */
    public @Nullable PlayerHand.Swing trySwing(final HitResult swingAt) {
        final boolean isDualWielding = this.isDualWielding();
        final Item mainhandItem = this.mainhand.getItemInHand().getItem();
        final Item offhandItem = this.offhand.getItemInHand().getItem();
        final @Nullable WeaponType mainhandWeapon = SlashedItem_.get(mainhandItem).asWeapon();
        final @Nullable WeaponType offhandWeapon = SlashedItem_.get(offhandItem).asWeapon();
        final boolean offhandFirst = isDualWielding
                && mainhandWeapon == offhandWeapon
                && this.dualWieldFlipTicks > 0;
        final PlayerHand tryFirst = offhandFirst
                ? this.offhand
                : this.mainhand;
        final PlayerHand trySecond = offhandFirst
                ? this.mainhand
                : this.offhand;
        @Nullable
        PlayerHand.Swing swing = tryFirst.trySwing(swingAt);
        if (swing == null)
            swing = trySecond.trySwing(swingAt);
        return swing;
    }

    /**
     * Only runs on the server-side due to how {@link Player#hurt} works
     * 
     * @see PlayerMixin#slashed$hookHurtCurrentlyUsedShield
     */
    public void hurtCurrentlyUsedShield(final float damageAmount, final CallbackInfo ci) {
        final @Nullable ItemStack blockingItem = this.blockingState.getBlockingItem();
        if (blockingItem == null)
            return;

        final SlashedItem_ slashedItem = SlashedItem_.get(blockingItem.getItem());
        if (slashedItem.canBlock()) {
            if (!this.player.level().isClientSide()) {
                this.player.awardStat(Stats.ITEM_USED.get(blockingItem.getItem()));
            }

            // Damage the blade item's durability
            if (damageAmount >= 3.0f) {
                final InteractionHand interactionHand = this.player.getUsedItemHand();
                blockingItem.hurtAndBreak(1 + Mth.floor(damageAmount), this.player,
                        Player.getSlotForHand(interactionHand));
                if (blockingItem.isEmpty()) {
                    if (interactionHand == InteractionHand.MAIN_HAND) {
                        this.player.setItemSlot(EquipmentSlot.MAINHAND, ItemStack.EMPTY);
                    } else {
                        this.player.setItemSlot(EquipmentSlot.OFFHAND, ItemStack.EMPTY);
                    }
                    this.player.stopUsingItem();
                    this.player.playSound(SoundEvents.ITEM_BREAK, 0.8f,
                            0.8f + this.player.level().random.nextFloat() * 0.4f);
                }
            }
            ci.cancel();
        }
    }

    /**
     * @see SlashedPlayer_#withRealOffhand
     * @see PlayerMixin#slashed$hookGetItemBySlot
     */
    public void getItemBySlot(final EquipmentSlot slot,
            final CallbackInfoReturnable<ItemStack> cir) {
        if (slot == EquipmentSlot.OFFHAND
                && !this.exposeRealOffhand
                && !this.isOffhandEnabled())
            cir.setReturnValue(ItemStack.EMPTY);
    }

    public static record SynchedData(
            EntityDataAccessor<Float> attackHeat,
            EntityDataAccessor<Float> blockingStrength,
            EntityDataAccessor<Boolean> isCharging) {
    }
}
