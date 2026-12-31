package nekotune.minecraft.slashed.mixin.minecraft.client;

import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import nekotune.minecraft.slashed.client.logic.player.ClientMiningLogic;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.MultiPlayerGameMode;

@Mixin(value = MultiPlayerGameMode.class)
public abstract class MultiPlayerGameModeMixin {

    @Shadow
    @Final
    private Minecraft minecraft;

    @Shadow
    public abstract void stopDestroyBlock();

    @Inject(method = "continueDestroyBlock", at = @At("HEAD"), cancellable = true)
    private void slashed$interruptContinueDestroyBlock(final CallbackInfoReturnable<Boolean> cir) {
        if (!ClientMiningLogic.UseVanillaMining.get()) {
            this.stopDestroyBlock();
            cir.setReturnValue(false);
        }
    }

    @Inject(method = "startDestroyBlock", at = @At("HEAD"), cancellable = true)
    private void slashed$interruptStartDestroyBlock(final CallbackInfoReturnable<Boolean> cir) {
        if (!ClientMiningLogic.UseVanillaMining.get()) {
            cir.setReturnValue(false);
        }
    }
}
