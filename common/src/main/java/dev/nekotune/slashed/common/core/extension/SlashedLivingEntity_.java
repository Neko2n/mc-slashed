package dev.nekotune.slashed.common.core.extension;

import javax.annotation.Nullable;
import javax.annotation.ParametersAreNonnullByDefault;

import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import dev.nekotune.slashed.mixin.ClassExtensionMixin;
import dev.nekotune.slashed.mixin.minecraft.common.LivingEntityMixin;
import dev.nekotune.slashed.common.SlashedConfig;
import dev.nekotune.slashed.common.core.content.AttackType;
import dev.nekotune.slashed.common.core.definition.WeaponCapability;
import dev.nekotune.slashed.common.core.extension.player.SlashedPlayer_;
import dev.nekotune.slashed.common.core.content.registry.SlashedSoundEvents;
import net.minecraft.SharedConstants;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.util.Mth;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityEvent;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.AxeItem;
import net.minecraft.world.item.ItemStack;

/**
 * Extended logic appended to LivingEntity entities.
 *
 * @see LivingEntityMixin
 */
@ParametersAreNonnullByDefault
public final class SlashedLivingEntity_ {

    /**
     * Returns the extension associated with the given entity.
     *
     * @param entity The entity to get the extension for
     * @return SlashedLivingEntity extension for the given entity
     */
    @SuppressWarnings("unchecked")
    public static SlashedLivingEntity_ get(final LivingEntity entity) {
        return ((ClassExtensionMixin<SlashedLivingEntity_>) entity).slashed$getExtension();
    }

    public final LivingEntity entity;

    public SlashedLivingEntity_(final LivingEntity entity) {
        this.entity = entity;
    }

    /**
     * @see LivingEntityMixin#slashed$hookGetKnockback
     */
    public void getKnockback(final Entity target, final DamageSource damageSource,
            final CallbackInfoReturnable<Float> cir) {
        final Entity attacker = damageSource.getEntity();
        if (attacker instanceof final Player player) {
            final SlashedItem_ slashedItem = SlashedItem_.get(player.getWeaponItem().getItem());
            final @Nullable WeaponCapability heldWeapon = slashedItem.asWeapon();
            if (heldWeapon == null)
                return;
            final SlashedPlayer_ slashedPlayer = SlashedPlayer_.get(player);

            // Scale the knockback of LIGHT-type weapons with the player's heat
            if (heldWeapon.attackType() == AttackType.SPAM) {
                final float maxKbModifier = heldWeapon.attackType().shouldCrit(player, this.entity) ? 1.5f : 1f;
                final float kbModifier = Mth.map(slashedPlayer.attackHeat.get(), 0f, 1f, 0.5f, maxKbModifier);
                cir.setReturnValue(cir.getReturnValue() * kbModifier);
                return;
            }

            // Scale the knockback of HEAVY-type weapons with your attack charge
            if (heldWeapon.attackType() == AttackType.CHARGE) {
                final float attackCharge = slashedPlayer.attackCharge.get(0f);
                final float maxKbModifier = SlashedConfig.HEAVY_KNOCKBACK_SCALE.get().floatValue();
                float kbModifier = Mth.map(Math.max(1f, attackCharge), 1f, 2f, 1f, maxKbModifier);
                kbModifier *= heldWeapon.attackType().shouldCrit(player, target) ? 2f : 1f;
                cir.setReturnValue(cir.getReturnValue() * kbModifier);
                return;
            }
        }
    }

    /**
     * @see LivingEntityMixin#slashed$modifyHurtAmount
     */
    public float modifyHurtAmount(final float amount, final DamageSource source) {

        // Scale the damage of LIGHT-type weapons with the player's heat
        if (source.getEntity() instanceof final Player player) {
            final @Nullable ItemStack weaponItem = source.getWeaponItem();
            if (weaponItem != null) {
                final SlashedItem_ slashedItem = SlashedItem_.get(weaponItem.getItem());
                if (slashedItem.isAttackType(AttackType.SPAM)) {
                    final SlashedPlayer_ slashedPlayer = SlashedPlayer_.get(player);
                    final float minDmgScale = SlashedConfig.HEAT_DAMAGE_SCALE.get().floatValue();
                    return amount * Mth.map(slashedPlayer.attackHeat.get(), 0f, 1f, minDmgScale, 1f);
                }
            }
        }
        return amount;
    }

    /**
     * @see LivingEntityMixin#slashed$hookHurt
     */
    public void hurt(final DamageSource source, final float amount,
            final CallbackInfoReturnable<Boolean> cir) {

        // Modify how immunity frames work on LIGHT-type weapons
        if (cir.getReturnValue() && this.entity.invulnerableTime == 20) {
            final @Nullable ItemStack usedWeaponItem = source.getWeaponItem();
            if (usedWeaponItem != null) {
                final SlashedItem_ slashedItem = SlashedItem_.get(usedWeaponItem.getItem());
                if (slashedItem.isAttackType(AttackType.SPAM)) {
                    final double attackSpeed;
                    if (source.getEntity() instanceof final LivingEntity attacker) {
                        attackSpeed = Math.max(2D, attacker.getAttributeValue(Attributes.ATTACK_SPEED));
                    } else {
                        attackSpeed = 4D;
                    }
                    final long iframes = Math.round(Mth.map(attackSpeed, 2D, 4D, 5D, 1D));
                    this.entity.invulnerableTime = 10 + (int) iframes;
                }
            }
        }
    }

    /**
     * @see LivingEntityMixin#slashed$hookHandleEntityEvent
     */
    public void handleEntityEvent(final byte id, final CallbackInfo ci) {
        ItemStack stack = this.entity.getUseItem();
        if (stack.isEmpty())
            stack = this.entity.getMainHandItem();
        final SlashedItem_ slashedItem = SlashedItem_.get(stack.getItem());
        switch (id) {
            case EntityEvent.ATTACK_BLOCKED:

                // Blocking with a blade plays a unique sound
                if (slashedItem.canBlock()) {
                    this.entity.playSound(SlashedSoundEvents.BLADE_BLOCK.get(), 0.5f,
                            0.8f + this.entity.level().getRandom().nextFloat() * 0.4f);

                    ci.cancel();
                }
                break;
            case EntityEvent.SHIELD_DISABLED:

                // Blades play unique sounds when their block is disabled
                if (slashedItem.canBlock()) {
                    this.entity.playSound(SoundEvents.ITEM_BREAK, 0.8f,
                            0.8f + this.entity.level().getRandom().nextFloat() * 0.4f);
                    ci.cancel();
                }
                break;
        }
    }

    /**
     * @see LivingEntityMixin#slashed$hookGetCurrentSwingDuration
     */
    public int getCurrentSwingDuration(final int original) {
        final ItemStack stack = this.entity.getMainHandItem();

        // Scale the swing duration (animation) of specific weapons with
        // their attack speed
        if (this.entity instanceof final Player player) {
            final int scaled = Math.max(1, Math.round(player.getCurrentItemAttackStrengthDelay()));
            final @Nullable WeaponCapability heldWeapon = SlashedItem_.get(stack.getItem())
                    .asWeapon();
            if (heldWeapon != null && heldWeapon.pose().isDurationScaled) {
                return scaled;
            }
        }
        return original;
    }

    /**
     * @see LivingEntityMixin#slashed$hookGetBlockingDelay
     */
    public int modifyBlockingDelay(final int original) {
        return 0;
    }

    /**
     * Only runs on the server-side due to how {@link LivingEntity#hurt} works
     * 
     * @see LivingEntityMixin#slashed$hookBlockedDamage
     */
    public void blockedDamage(final DamageSource source, final float amount) {
        final ItemStack blockingItem = this.entity.getUseItem();
        if (blockingItem.isEmpty())
            return;
        boolean isWeak = false;
        if (this.entity instanceof final Player player) {
            final SlashedPlayer_ slashedPlayer = SlashedPlayer_.get(player);
            isWeak = slashedPlayer.blockingState.isWeak();
        }
        final boolean disableBlock = this.shouldDisableBlock(source, amount);
        if (isWeak || disableBlock) {
            this.entity.stopUsingItem();
            final double cdSeconds = disableBlock
                    ? SlashedConfig.BLOCK_COOLDOWN_BROKEN.get()
                    : SlashedConfig.BLOCK_COOLDOWN_WEAK.get();
            final int cdTicks = Mth.ceil(cdSeconds * SharedConstants.TICKS_PER_SECOND);
            if (this.entity instanceof final Player player) {
                player.getCooldowns().addCooldown(blockingItem.getItem(), cdTicks);
            }
            if (disableBlock)
                this.entity.level().broadcastEntityEvent(this.entity, (byte) 30);
            this.entity.hurt(source, amount);
        } else {
            if (this.entity instanceof final Player player) {
                final SlashedPlayer_ slashedPlayer = SlashedPlayer_.get(player);

                // Apply the damage to your block strength
                final SlashedItem_ slashedItem = SlashedItem_.get(blockingItem.getItem());
                final float damageMod = slashedItem.canBlock()
                        ? 0.1f
                        : 0.05f;
                final float bs = slashedPlayer.blockingState.getBlockingStrength() - (amount * damageMod);
                slashedPlayer.blockingState.setBlockingStrength(bs);
            }
        }
    }

    private boolean shouldDisableBlock(final DamageSource source, final float amount) {
        final ItemStack blockingItem = this.entity.getUseItem();

        // Explosions disable blocking for blades
        final SlashedItem_ slashedItem = SlashedItem_.get(blockingItem.getItem());
        if (source.is(DamageTypeTags.IS_EXPLOSION)
                && slashedItem.canBlock()
                && !SlashedConfig.WEAPONS_BLOCK_EXPLOSIONS.get())
            return true;

        if (source.getDirectEntity() instanceof final LivingEntity attacker) {
            final ItemStack weapon = attacker.getWeaponItem();

            // Axes disable blocking
            if (weapon.getItem() instanceof AxeItem
                    && SlashedConfig.AXES_DISABLE_BLOCKING.get())
                return true;

            // Heavy weapons disable blocking
            if (SlashedItem_.get(weapon.getItem()).isAttackType(AttackType.CHARGE)) {
                if (attacker instanceof final Player player) {
                    if (SlashedConfig.HEAVY_ALWAYS_DISABLES_BLOCK.get()
                            || AttackType.CHARGE.shouldCrit(player, attacker))
                        return true;
                } else {
                    return true;
                }
            }
        }

        return false;
    }

    // /** @see LivingEntityMixin#slashed$hookStartUsingItem */
    // public void startUsingItem(final InteractionHand hand, final CallbackInfo ci)
    // {
    // if (hand == InteractionHand.OFF_HAND
    // && this.entity instanceof final Player player) {
    // final SlashedPlayer_ slashedPlayer = SlashedPlayer_.get(player);
    // if (!slashedPlayer.isOffhandEnabled())
    // ci.cancel();
    // }
    // }
}
