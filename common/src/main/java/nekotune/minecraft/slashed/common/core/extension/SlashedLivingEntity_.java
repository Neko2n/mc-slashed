package nekotune.minecraft.slashed.common.core.extension;

import java.util.function.Consumer;

import javax.annotation.Nullable;
import javax.annotation.ParametersAreNonnullByDefault;

import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import nekotune.minecraft.slashed.mixin.ClassExtensionMixin;
import nekotune.minecraft.slashed.mixin.minecraft.common.LivingEntityMixin;
import nekotune.minecraft.slashed.common.Slashed;
import nekotune.minecraft.slashed.common.SlashedConfig;
import nekotune.minecraft.slashed.common.core.definition.WeaponAttack;
import nekotune.minecraft.slashed.common.core.definition.WeaponCapability;
import nekotune.minecraft.slashed.common.core.definition.WeaponType;
import nekotune.minecraft.slashed.common.core.extension.player.PlayerHand;
import nekotune.minecraft.slashed.common.core.extension.player.SlashedPlayer_;
import nekotune.minecraft.slashed.common.core.content.registry.SlashedSoundEvents;
import net.minecraft.SharedConstants;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.util.Mth;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityEvent;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.AxeItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;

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
     * @see LivingEntityMixin#slashed$modifyHurtAmount
     */
    public float modifyHurtAmount(float amount, final DamageSource source) {
        if (source.getEntity() instanceof final Player player) {

            // Damage multipliers for specific attacks
            final @Nullable PlayerHand.Swing swing = SlashedPlayer_.get(player).getActiveAttackSwing();
            if (swing != null) {
                final @Nullable WeaponAttack attack = swing.attack;
                if (attack != null) {
                    amount *= attack.damage();
                }
            }

            // Damage scales with heat
            final @Nullable ItemStack weaponItem = source.getWeaponItem();
            if (weaponItem != null) {
                final @Nullable WeaponType weapon = SlashedItem_.asWeapon(weaponItem);
                if (weapon != null && weapon.capabilities().contains(WeaponCapability.HEAT)) {
                    final SlashedPlayer_ slashedPlayer = SlashedPlayer_.get(player);
                    final float maxDmgScale = SlashedConfig.HEAT_DAMAGE_SCALE.get().floatValue();
                    amount *= Mth.map(slashedPlayer.attackHeat.get(), 0f, 1f, 1f, maxDmgScale);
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

        // Modify how immunity frames work on weapons with no attack cooldown
        if (cir.getReturnValue() && this.entity.invulnerableTime == 20) {
            final @Nullable ItemStack usedWeaponItem = source.getWeaponItem();
            if (usedWeaponItem != null) {
                final @Nullable WeaponType weapon = SlashedItem_.asWeapon(usedWeaponItem);
                if (weapon != null && weapon.swingCooldown() == 0f) {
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

        // Scale the swing duration of weapons with their attack speed
        if (this.entity instanceof final Player player) {
            final int scaled = Math.max(1, Math.round(player.getCurrentItemAttackStrengthDelay()));
            final @Nullable WeaponType heldWeapon = SlashedItem_.get(stack.getItem())
                    .asWeapon();
            if (heldWeapon != null) {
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

    private @Nullable ItemStack getBlockingItem() {
        if (this.entity instanceof final Player player) {
            final @Nullable ItemStack item = SlashedPlayer_.get(player).blockingState.getBlockingItem();
            if (item != null)
                return item;
        }
        return this.entity.getUseItem();
    }

    private boolean isGuardWeak() {
        boolean isWeak = false;
        if (this.entity instanceof final Player player) {
            final SlashedPlayer_ slashedPlayer = SlashedPlayer_.get(player);
            isWeak = slashedPlayer.blockingState.isWeak();
        }
        return isWeak;
    }

    private boolean shouldDisableGuardItem(final DamageSource source, final float amount,
            final ItemStack blockingItem) {

        // Weapons cannot block explosions
        final @Nullable WeaponType weapon = SlashedItem_.asWeapon(blockingItem);
        if (source.is(DamageTypeTags.IS_EXPLOSION)
                && (weapon != null && !SlashedConfig.WEAPONS_BLOCK_EXPLOSIONS.get()))
            return true;

        if (source.getDirectEntity() instanceof final LivingEntity attacker) {
            final ItemStack weaponItem = attacker.getWeaponItem();

            // Config decides whether axes disable shields
            if (weaponItem.getItem() instanceof AxeItem) {
                if (SlashedConfig.AXES_DISABLE_BLOCKING.get())
                    return true;
            } else if (!(attacker.getMainHandItem().getItem() instanceof AxeItem)
                    && attacker.canDisableShield()) {
                return true;
            }

            // Attacks can be defined to disable shields
            if (attacker instanceof final Player player) {
                final SlashedPlayer_ slashedPlayer = SlashedPlayer_.get(player);
                final @Nullable PlayerHand.Swing attackSwing = slashedPlayer.getActiveAttackSwing();
                if (attackSwing != null && attackSwing.attack != null
                        && attackSwing.attack.disableShields()) {
                    return true;
                }
            }
        }

        return false;
    }

    private void breakGuard(final DamageSource source, final float amount,
            final ItemStack blockingItem, final boolean disableGuardItem) {
        this.entity.stopUsingItem();
        final double cdSeconds = disableGuardItem
                ? SlashedConfig.BLOCK_COOLDOWN_BROKEN.get()
                : SlashedConfig.BLOCK_COOLDOWN_WEAK.get();
        final int cdTicks = Mth.ceil(cdSeconds * SharedConstants.TICKS_PER_SECOND);
        if (this.entity instanceof final Player player) {
            player.getCooldowns().addCooldown(blockingItem.getItem(), cdTicks);
        }
        if (disableGuardItem)
            this.entity.level().broadcastEntityEvent(this.entity, (byte) 30);
    }

    private void blockedDamage(final DamageSource source, final float amount,
            final ItemStack blockingItem) {
        if (this.entity instanceof final Player player) {
            final SlashedPlayer_ slashedPlayer = SlashedPlayer_.get(player);

            // Apply the damage to your block strength
            final @Nullable WeaponType weapon = SlashedItem_.asWeapon(blockingItem);
            final float damageMod = weapon != null
                    ? 0.1f
                    : 0.05f;
            final float bs = slashedPlayer.blockingState.getBlockingStrength() - (amount * damageMod);
            slashedPlayer.blockingState.setBlockingStrength(bs);
        }
    }

    /**
     * Only runs on the server-side due to how {@link LivingEntity#hurt} works.
     * 
     * @see LivingEntityMixin#slashed$hookTryGuard
     */
    public boolean tryGuard(final DamageSource source, final float amount,
            final Consumer<Float> hurtCurrentlyUsedShield) {
        final @Nullable ItemStack blockingItem = this.getBlockingItem();
        if (blockingItem == null) {
            Slashed.LOG.error(
                    "SlashedLivingEntity.tryGuard called when blocking item is null for entity {}; this should never happen.",
                    this.entity.getName());
            return false;
        }
        final boolean disableGuardItem = this.shouldDisableGuardItem(source, amount, blockingItem);
        if (this.isGuardWeak() || disableGuardItem) {
            hurtCurrentlyUsedShield.accept(amount * 2f);
            this.breakGuard(source, amount, blockingItem, disableGuardItem);
            return false;
        }
        this.blockedDamage(source, amount, blockingItem);
        return true;
    }

    /**
     * Applies knockback to the entity.
     * 
     * @param forward The forward vector of the knockback, normalized
     * @param scale   The scale of the knockback in each axis
     */
    public void applyKnockback(Vec3 forward, final Vec3 scale) {
        forward = forward.normalize();
        final Vec3 right = forward.cross(new Vec3(0D, 1D, 0D));
        final Vec3 horizontal = forward.scale(scale.z).add(right.scale(scale.x));
        final double length = horizontal.length();
        if (length > 0D)
            this.entity.knockback(length, -horizontal.x, -horizontal.z);
        if (scale.y != 0D) {
            final double resistance = this.entity.getAttributeValue(Attributes.KNOCKBACK_RESISTANCE);
            final double y = scale.y * Math.max(0D, 1D - resistance);
            this.entity.setDeltaMovement(this.entity.getDeltaMovement().add(0D, y, 0D));
            this.entity.hasImpulse = true;
        }
    }

    /**
     * @see LivingEntityMixin#slashed$wrapHurtKnockback
     */
    public void hurtKnockback(final DamageSource source, final double strength,
            final double x, final double z, final Runnable original) {
        if (source.getDirectEntity() instanceof final Player player) {
            final SlashedPlayer_ slashedPlayer = SlashedPlayer_.get(player);
            final @Nullable PlayerHand.Swing swing = slashedPlayer.getActiveAttackSwing();
            if (swing != null) {
                final @Nullable WeaponAttack attack = swing.attack;
                if (attack != null) {
                    double kbModifier = 1f;

                    // Knockback scales with heat
                    final @Nullable WeaponType weapon = SlashedItem_.asWeapon(swing.itemInHand);
                    if (weapon != null && weapon.capabilities().contains(WeaponCapability.HEAT)) {
                        final float heatKbScale = SlashedConfig.HEAT_KNOCKBACK_SCALE.get().floatValue();
                        kbModifier *= Mth.map(slashedPlayer.attackHeat.get(),
                                0f, 1f, 1f, heatKbScale);
                    }

                    final Vec3 forward = new Vec3(-x, 0D, -z).normalize();
                    final Vec3 scale = attack.knockback().scale(strength * kbModifier);
                    this.applyKnockback(forward, scale);
                    return;
                }
            }
        }
        original.run();
    }
}
