package nekotune.minecraft.slashed.client.extension.debug;

import java.util.LinkedHashSet;
import java.util.List;

import javax.annotation.Nullable;
import javax.annotation.ParametersAreNonnullByDefault;

import org.joml.Matrix3f;
import org.joml.Quaternionf;

import com.mojang.blaze3d.vertex.PoseStack;

import nekotune.minecraft.slashed.common.core.definition.AttackHitbox;
import nekotune.minecraft.slashed.common.core.util.OrientedBox;
import nekotune.minecraft.slashed.mixin.minecraft.client.DebugRendererMixin;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.debug.DebugRenderer;
import net.minecraft.util.FastColor;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;

/**
 * @see DebugRendererMixin
 */
@ParametersAreNonnullByDefault
public final class AttackHitboxDebugRenderer implements DebugRenderer.SimpleDebugRenderer {

    private final LinkedHashSet<DebugHitbox> renderingHitboxes = new LinkedHashSet<>();
    private boolean isEnabled = true;

    @Override
    public void render(final PoseStack poseStack, final MultiBufferSource buffers,
            final double camX, final double camY, final double camZ) {
        if (!this.isEnabled)
            return;
        final Minecraft minecraft = Minecraft.getInstance();
        final @Nullable LocalPlayer player = minecraft.player;
        if (player == null || minecraft.showOnlyReducedInfo()
                || !minecraft.getEntityRenderDispatcher().shouldRenderHitBoxes())
            return;
        for (final DebugHitbox hitbox : this.renderingHitboxes) {
            hitbox.render(poseStack, buffers, camX, camY, camZ);
        }
    }

    @Override
    public void clear() {
        this.renderingHitboxes.clear();
    }

    public void tick() {
        if (!this.isEnabled)
            return;
        for (final DebugHitbox hitbox : List.copyOf(this.renderingHitboxes)) {
            final long now = hitbox.attacker().level().getGameTime();
            if (now - hitbox.created() > hitbox.lifespan()) {
                this.renderingHitboxes.remove(hitbox);
            }
        }
    }

    public void setEnabled(final boolean enabled) {
        this.isEnabled = enabled;
    }

    public void add(final AttackHitbox hitbox, final LivingEntity attacker,
            final int hitColor, final int missColor, final long lifespanTicks) {
        final boolean hasTarget = !hitbox.findTargets(attacker, 1f).isEmpty();
        this.renderingHitboxes.add(new DebugHitbox(
                hitbox.getBox(attacker, 1f), attacker,
                hasTarget ? hitColor : missColor,
                attacker.level().getGameTime(), lifespanTicks));
    }

    private static record DebugHitbox(OrientedBox box, LivingEntity attacker,
            int color, long created, long lifespan) {

        public void render(final PoseStack poseStack, final MultiBufferSource buffers,
                final double camX, final double camY, final double camZ) {
            final Vec3 half = this.box.half();
            poseStack.pushPose();
            poseStack.translate(
                    this.box.center().x - camX,
                    this.box.center().y - camY,
                    this.box.center().z - camZ);
            poseStack.mulPose(new Quaternionf().setFromNormalized(new Matrix3f(
                    this.box.right().scale(-1D).toVector3f(),
                    this.box.up().toVector3f(),
                    this.box.forward().toVector3f())));
            LevelRenderer.renderLineBox(poseStack, buffers.getBuffer(RenderType.lines()),
                    -half.x, -half.y, -half.z, half.x, half.y, half.z,
                    FastColor.ARGB32.red(this.color) / 255f,
                    FastColor.ARGB32.green(this.color) / 255f,
                    FastColor.ARGB32.blue(this.color) / 255f,
                    FastColor.ARGB32.alpha(this.color) / 255f);
            poseStack.popPose();
        }
    }
}
