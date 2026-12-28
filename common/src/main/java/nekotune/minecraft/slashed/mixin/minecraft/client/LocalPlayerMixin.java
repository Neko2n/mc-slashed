package nekotune.minecraft.slashed.mixin.minecraft.client;

import org.objectweb.asm.Opcodes;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import nekotune.minecraft.slashed.client.logic.player.MovementSpeedLogic;
import nekotune.minecraft.slashed.common.SlashedConfig;
import nekotune.minecraft.slashed.common.core.definition.WeaponCapability;
import nekotune.minecraft.slashed.common.core.definition.WeaponType;
import nekotune.minecraft.slashed.common.core.extension.SlashedItem_;
import nekotune.minecraft.slashed.common.core.extension.player.SlashedPlayer_;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.item.ItemStack;

@Mixin(value = LocalPlayer.class)
public abstract class LocalPlayerMixin {

    @Shadow
    protected int sprintTriggerTime;

    @Unique
    private float slashed$forwardImpulseBeforeUseItemModifier = 1f;

    @Unique
    private float slashed$leftImpulseBeforeUseItemModifier = 1f;

    /**
     * Apply movement speed modifiers and disable sprinting while charging
     */
    @Inject(method = "aiStep", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/player/Input;tick(ZF)V", shift = At.Shift.AFTER))
    private void slashed$runMovementLogic(final CallbackInfo ci) {
        MovementSpeedLogic.run();
        final LocalPlayer player = (LocalPlayer) (Object) this;
        final SlashedPlayer_ slashedPlayer = SlashedPlayer_.get(player);
        if (slashedPlayer.attackCharge.isCharging()
                && !SlashedConfig.CAN_SPRINT_DURING_CHARGE.get()) {
            this.sprintTriggerTime = 0;
            player.setSprinting(false);
        }
    }

    @Inject(method = "aiStep", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/player/LocalPlayer;isUsingItem()Z", ordinal = 0))
    private void slashed$beforeUseItemSlowdown(final CallbackInfo ci) {
        final LocalPlayer player = (LocalPlayer) (Object) this;
        this.slashed$forwardImpulseBeforeUseItemModifier = player.input.forwardImpulse;
        this.slashed$leftImpulseBeforeUseItemModifier = player.input.leftImpulse;
    }

    /**
     * Override hard-coded movement speed modifier for using items.
     */
    @Inject(method = "aiStep", at = @At(value = "FIELD", target = "Lnet/minecraft/client/player/LocalPlayer;autoJumpTime:I", opcode = Opcodes.GETFIELD, ordinal = 0))
    private void slashed$afterUseItemSlowdown(final CallbackInfo ci) {
        final LocalPlayer player = (LocalPlayer) (Object) this;
        if (!player.isUsingItem() || player.isPassenger())
            return;
        final ItemStack blockingItem = SlashedPlayer_.get(player).blockingState.getBlockingItem();
        final WeaponType weapon = blockingItem == null ? null : SlashedItem_.asWeapon(blockingItem);
        if (weapon == null || !weapon.capabilities().contains(WeaponCapability.BLOCK))
            return;
        player.input.forwardImpulse = this.slashed$forwardImpulseBeforeUseItemModifier;
        player.input.leftImpulse = this.slashed$leftImpulseBeforeUseItemModifier;
    }
}