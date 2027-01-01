package nekotune.minecraft.slashed.client.extension.debug;

import com.mojang.blaze3d.vertex.PoseStack;

import nekotune.minecraft.slashed.client.logic.SlashedClientTickLogic;
import nekotune.minecraft.slashed.mixin.ClassExtensionMixin;
import nekotune.minecraft.slashed.mixin.minecraft.client.DebugRendererMixin;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.debug.DebugRenderer;

public final class SlashedDebugRenderer_ {

    /**
     * Returns the extension associated with the given debug renderer.
     * 
     * @param debugRenderer The debug renderer to get the extension for
     * @return SlashedDebugRenderer extension for the given debug renderer
     */
    @SuppressWarnings("unchecked")
    public static SlashedDebugRenderer_ get(final DebugRenderer debugRenderer) {
        return ((ClassExtensionMixin<SlashedDebugRenderer_>) debugRenderer).slashed$getExtension();
    }

    public final DebugRenderer debugRenderer;
    public final AttackHitboxDebugRenderer attackHitboxRenderer = new AttackHitboxDebugRenderer();

    public SlashedDebugRenderer_(final DebugRenderer debugRenderer) {
        this.debugRenderer = debugRenderer;
    }

    /**
     * @see SlashedClientTickLogic#run
     */
    public void tick() {
        this.attackHitboxRenderer.tick();
    }

    /**
     * @see DebugRendererMixin#slashed$hookRender
     */
    public void render(final PoseStack poseStack, final MultiBufferSource buffers,
            final double camX, final double camY, final double camZ) {
        this.attackHitboxRenderer.render(poseStack, buffers, camX, camY, camZ);
    }

    /**
     * @see DebugRendererMixin#slashed$hookClear
     */
    public void clear() {
        this.attackHitboxRenderer.clear();
    }
}
