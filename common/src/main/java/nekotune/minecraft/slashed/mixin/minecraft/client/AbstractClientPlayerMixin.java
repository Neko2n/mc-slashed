package nekotune.minecraft.slashed.mixin.minecraft.client;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import nekotune.minecraft.slashed.client.logic.effects.FieldOfViewModifierLogic;
import net.minecraft.client.player.AbstractClientPlayer;

@Mixin(value = AbstractClientPlayer.class)
public abstract class AbstractClientPlayerMixin {

    @Inject(method = "getFieldOfViewModifier", at = @At("RETURN"), cancellable = true)
    private void slashed$addFieldOfViewModifiers(final CallbackInfoReturnable<Float> cir) {
        final float fovMod = FieldOfViewModifierLogic.get();
        if (fovMod != 1f) {
            cir.setReturnValue(cir.getReturnValue() * fovMod);
        }
    }
}