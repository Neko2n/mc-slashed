package nekotune.minecraft.slashed.common.core.extension.player;

import nekotune.minecraft.slashed.common.SlashedConfig;
import nekotune.minecraft.slashed.common.core.definition.WeaponAttack;
import nekotune.minecraft.slashed.common.core.definition.WeaponType;
import nekotune.minecraft.slashed.common.core.extension.SlashedItem_;
import nekotune.minecraft.slashed.common.core.network.payload.StartChargingPayload;
import nekotune.minecraft.slashed.common.core.network.payload.InterruptChargingPayload;

import javax.annotation.Nullable;

import nekotune.minecraft.platform_api.api.Platform;
import net.minecraft.SharedConstants;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Player;

/**
 * Tracks the player's charge state for charged attacks.
 */
public final class AttackChargeTracker {

    private final SlashedPlayer_ slashedPlayer;
    private final EntityDataAccessor<Boolean> isChargingAccessor;
    private boolean isChargingClientTracker = false;
    private float swingCharge = 0f;
    private float heavyCharge = 0f;

    public AttackChargeTracker(final SlashedPlayer_ slashedPlayer,
            final EntityDataAccessor<Boolean> isChargingAccessor) {
        this.slashedPlayer = slashedPlayer;
        this.isChargingAccessor = isChargingAccessor;
    }

    /**
     * @return Whether the player is currently charging up an attack.
     */
    public boolean isCharging() {
        final Player player = this.slashedPlayer.player;
        if (player.isLocalPlayer())
            return this.isChargingClientTracker;
        return player.getEntityData().get(this.isChargingAccessor);
    }

    /**
     * Gets the player's current charge progress for swinging.
     * 
     * @param partialTicks Offset in ticks to check the player's charge progress at.
     * @return Charge value between [0, 1]. 0 = no charge, 1 = full charge.
     */
    public float getSwingCharge(final float partialTicks) {
        final Player player = this.slashedPlayer.player;
        final SlashedItem_ slashedItem = SlashedItem_.get(player.getMainHandItem().getItem());
        final @Nullable WeaponType weapon = slashedItem.asWeapon();
        final float chargeRequirement = weapon != null ? weapon.attack().charge() : 0f;
        if (chargeRequirement == 0f)
            return 1f;
        if (partialTicks == 0f)
            return this.swingCharge;
        final float attackStrengthDelay = player.getCurrentItemAttackStrengthDelay();
        final float delta = partialTicks * Math.min(2f / SharedConstants.TICKS_PER_SECOND, 1f / attackStrengthDelay);
        final float unclamped;
        if (this.isCharging()) {
            final float divisor = Math.max(Float.MIN_NORMAL, chargeRequirement);
            final float added = Math.max(0f, Math.min(1f, this.swingCharge + delta / divisor) - this.swingCharge);
            unclamped = this.swingCharge + added;
        } else {
            unclamped = this.swingCharge - delta / 2f - delta * 2f * Mth.sqrt(Mth.sqrt(this.swingCharge));
        }
        return Mth.clamp(unclamped, 0f, 1f);
    }

    /**
     * Gets the player's current charge progress for a heavy attack.
     * 
     * @param partialTicks Offset in ticks to check the player's charge progress at.
     * @return Charge value between [0, 1]. 0 = no charge, 1 = full charge.
     */
    public float getHeavyCharge(final float partialTicks) {
        final Player player = this.slashedPlayer.player;
        final @Nullable WeaponType heldWeapon = SlashedItem_.asWeapon(player.getMainHandItem());
        if (this.getSwingCharge(partialTicks) < 1f
                || heldWeapon == null)
            return 0f;
        final @Nullable WeaponAttack heavyAttack = heldWeapon.heavyAttack();
        if (heavyAttack == null)
            return 0f;
        if (partialTicks == 0f)
            return this.heavyCharge;
        final float attackStrengthDelay = player.getCurrentItemAttackStrengthDelay();
        final float delta = partialTicks * Math.min(2f / SharedConstants.TICKS_PER_SECOND, 1f / attackStrengthDelay);
        final float unclamped;
        if (this.isCharging()) {
            unclamped = this.heavyCharge + delta / heavyAttack.charge();
        } else {
            unclamped = this.heavyCharge - delta / 2f - delta * 2f * Mth.sqrt(Mth.sqrt(this.heavyCharge));
        }
        return Mth.clamp(unclamped, 0f, 1f);
    }

    /**
     * @return Whether releasing charge would result in swinging the weapon.
     * @implNote Gives a slight buffer around full charge to account for
     *           network jitter.
     */
    public boolean shouldSwing() {
        return this.getSwingCharge(0f) >= 0.95f;
    }

    /**
     * @return Whether releasing charge would result in a charged attack.
     * @implNote Gives a slight buffer around full overcharge to account for
     *           network jitter.
     */
    public boolean shouldHeavyAttack() {
        final Player player = this.slashedPlayer.player;
        final @Nullable WeaponType heldWeapon = SlashedItem_.asWeapon(player.getMainHandItem());
        return heldWeapon != null
                && heldWeapon.heavyAttack() != null
                && this.getHeavyCharge(0f) >= 0.95f;
    }

    /**
     * Sets the player's charging state to true.
     * 
     * @implNote Does nothing if the player is already charging an attack.
     */
    public void start() {
        if (slashedPlayer.attackCharge.isCharging())
            return;
        final Player player = this.slashedPlayer.player;
        if (player.isLocalPlayer()) {
            Platform.get().network().sendToServer(new StartChargingPayload());
            this.isChargingClientTracker = true;
        } else if (!player.level().isClientSide) {
            player.getEntityData().set(this.isChargingAccessor, true);
        }
    }

    /**
     * Sets the player's charging state to false.
     * 
     * @implNote Does nothing if the player isn't charging an attack.
     */
    public void interrupt() {
        if (!this.slashedPlayer.attackCharge.isCharging())
            return;
        if (this.slashedPlayer.player.isLocalPlayer())
            Platform.get().network().sendToServer(new InterruptChargingPayload());
        this.stop();
    }

    /**
     * Sets the player's charging state to false and resets their charge.
     * 
     * @implNote Does nothing if the player isn't charging an attack.
     * @see PlayerHand#swing
     */
    protected void consume() {
        if (!this.slashedPlayer.attackCharge.isCharging())
            return;
        this.swingCharge = 0f;
        this.heavyCharge = 0f;
        this.stop();
    }

    private void stop() {
        final Player player = this.slashedPlayer.player;
        if (player.isLocalPlayer()) {
            this.isChargingClientTracker = false;
        } else if (!player.level().isClientSide()) {
            player.getEntityData().set(this.isChargingAccessor, false);
        }
    }

    /**
     * @return True if the player is able to charge up their attack.
     */
    public boolean canCharge() {
        final Player player = this.slashedPlayer.player;
        if (player.isUsingItem() || !player.isAlive())
            return false;
        if (!this.slashedPlayer.mainhand.canUseHand())
            return false;
        final SlashedItem_ slashedItem = SlashedItem_.get(player.getMainHandItem().getItem());
        final @Nullable WeaponType weapon = slashedItem.asWeapon();
        if (weapon == null)
            return false;
        final float leniency = player.level().isClientSide()
                ? 0f
                : SlashedConfig.NETWORK_LENIENCY.get().floatValue();
        final float swingRecovery = this.slashedPlayer.mainhand.getSwingRecovery(leniency);
        final float equipProgress = this.slashedPlayer.mainhand.getEquipProgress(leniency);
        final @Nullable WeaponAttack heavyAttack = weapon.heavyAttack();
        return swingRecovery >= 0.5f
                && (weapon.attack().charge() == 0f || swingRecovery >= 0.8f)
                && (weapon.attack().charge() > 0f
                        || (heavyAttack != null && heavyAttack.charge() > 0f))
                && (equipProgress >= 0.8f || SlashedConfig.CAN_CHARGE_DURING_EQUIP.get());
    }

    /**
     * @see SlashedPlayer_#tick
     */
    public void tick() {
        final boolean canCharge = this.canCharge();
        if (!canCharge && this.isCharging())
            this.interrupt();
        this.swingCharge = canCharge ? this.getSwingCharge(1f) : 0f;
        this.heavyCharge = canCharge ? this.getHeavyCharge(1f) : 0f;
    }
}