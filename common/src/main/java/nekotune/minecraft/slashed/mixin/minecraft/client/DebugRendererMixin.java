package nekotune.minecraft.slashed.mixin.minecraft.client;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.mojang.blaze3d.vertex.PoseStack;

import nekotune.minecraft.slashed.client.extension.debug.SlashedDebugRenderer_;
import nekotune.minecraft.slashed.mixin.ClassExtensionMixin;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.debug.DebugRenderer;

@Mixin(value = DebugRenderer.class)
public abstract class DebugRendererMixin implements ClassExtensionMixin<SlashedDebugRenderer_> {

    @Unique
    private final SlashedDebugRenderer_ slashed$debugRendererExtension = new SlashedDebugRenderer_((DebugRenderer) (Object) this);
    
    @Override
    public SlashedDebugRenderer_ slashed$getExtension() {
        return this.slashed$debugRendererExtension;
    }

    @Inject(method = "render", at = @At("TAIL"))
    private void slashed$hookRender(final PoseStack poseStack,
            final MultiBufferSource.BufferSource buffers, final double camX, final double camY,
            final double camZ, final CallbackInfo ci) {
        this.slashed$debugRendererExtension.render(poseStack, buffers, camX, camY, camZ);
    }

    @Inject(method = "clear", at = @At("TAIL"))
    private void slashed$hookClear(final CallbackInfo ci) {
        this.slashed$debugRendererExtension.clear();
    }
}
