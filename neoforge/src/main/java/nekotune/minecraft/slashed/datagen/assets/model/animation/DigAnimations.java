package nekotune.minecraft.slashed.datagen.assets.model.animation;

import java.util.List;

import org.joml.Vector3f;

import nekotune.minecraft.slashed.client.definition.model.animation.ArmPoseAnimation;
import nekotune.minecraft.slashed.client.definition.model.animation.Easing;
import nekotune.minecraft.slashed.client.definition.model.animation.PoseKeyframe;
import nekotune.minecraft.slashed.client.definition.model.animation.Easing.Curve;
import nekotune.minecraft.slashed.client.definition.model.animation.Easing.Direction;

final class DigAnimations {

    private static final Easing LINEAR = new Easing(Curve.LINEAR, Direction.IN);
    private static final Easing QUAD_IN = new Easing(Curve.QUAD, Direction.IN);
    private static final Easing SINE_IN = new Easing(Curve.SINE, Direction.IN);
    private static final Easing SINE_OUT = new Easing(Curve.SINE, Direction.OUT);
    private static final Easing CIRCLE_OUT = new Easing(Curve.CIRCLE, Direction.OUT);

    // TODO improve scooping animation
    /** Like {@link AttackAnimations#WHACK}, but mostly inverted */
    public static final ArmPoseAnimation SCOOP = new ArmPoseAnimation(List.of(
            new PoseKeyframe(0.0f, LINEAR, new Vector3f(0f, 0f, 0f), new Vector3f(0f, 0f, 0f)),
            new PoseKeyframe(0.025f, SINE_IN, new Vector3f(-0.25f, 0.25f, -0.25f), new Vector3f(-23.4f, 42.7f, 13.1f)),
            new PoseKeyframe(0.05f, SINE_OUT, new Vector3f(-0.51f, 0.51f, -0.5f), new Vector3f(-104.6f, 71.4f, 76.6f)),
            new PoseKeyframe(0.125f, LINEAR, new Vector3f(-1.29f, 1.29f, -1.22f), new Vector3f(-128.7f, 51f, 65.4f)),
            new PoseKeyframe(0.25f, SINE_OUT, new Vector3f(-2.61f, 2.61f, -2.26f), new Vector3f(-147.4f, 39.5f, 56.1f)),
            new PoseKeyframe(0.375f, SINE_IN, new Vector3f(-3.91f, 3.91f, -2.96f), new Vector3f(-136.9f, 49.9f, 55.9f)),
            new PoseKeyframe(0.675f, LINEAR, new Vector3f(-6.25f, 6.25f, -2.73f), new Vector3f(13.3f, 69.8f, -17.2f)),
            new PoseKeyframe(0.75f, LINEAR, new Vector3f(-6.4f, 6.4f, -2.26f), new Vector3f(32.4f, 60.4f, -21.4f)),
            new PoseKeyframe(0.825f, LINEAR, new Vector3f(-6.19f, 6.19f, -1.67f), new Vector3f(32.8f, 33.1f, -15.5f)),
            new PoseKeyframe(0.925f, LINEAR, new Vector3f(-4.85f, 4.85f, -0.75f), new Vector3f(23.6f, -5f, -13.9f)),
            new PoseKeyframe(0.975f, LINEAR, new Vector3f(-3.05f, 3.05f, -0.25f), new Vector3f(13.7f, -9.3f, -11f)),
            new PoseKeyframe(1.0f, QUAD_IN, new Vector3f(0f, 0f, 0f), new Vector3f(0f, 0f, 0f))));
            
    // TODO chopping animation
    /** Like {@link AttackAnimations#SLASH}, but with an interruption to represent hitting the block */
    public static final ArmPoseAnimation CHOP = new ArmPoseAnimation(List.of(
            new PoseKeyframe(0.0f, LINEAR, new Vector3f(0f, 0f, 0f), new Vector3f(0f, 0f, 0f)),
            new PoseKeyframe(0.025f, CIRCLE_OUT, new Vector3f(-3.81f, 2.68f, 6.01f), new Vector3f(-68.8f, 15.1f, 14.5f)),
            new PoseKeyframe(0.05f, LINEAR, new Vector3f(-5.17f, 3.14f, 4.99f), new Vector3f(-93.1f, 22f, 29.7f)),
            new PoseKeyframe(0.1f, LINEAR, new Vector3f(-6.7f, 2.88f, 1.64f), new Vector3f(-120.4f, 25.4f, 53.4f)),
            new PoseKeyframe(0.175f, LINEAR, new Vector3f(-7.74f, 1.42f, -1.85f), new Vector3f(-136.8f, 24.6f, 71.1f)),
            new PoseKeyframe(0.275f, LINEAR, new Vector3f(-7.98f, -0.87f, -3.59f), new Vector3f(-139.4f, 25.9f, 73.5f)),
            new PoseKeyframe(0.4f, LINEAR, new Vector3f(-7.32f, -3.14f, -2.87f), new Vector3f(-127f, 30.4f, 56.5f)),
            new PoseKeyframe(0.625f, LINEAR, new Vector3f(-4.89f, -4.6f, 1.58f), new Vector3f(-81.2f, 19.1f, 6.3f)),
            new PoseKeyframe(0.75f, LINEAR, new Vector3f(-3.27f, -3.96f, 2.74f), new Vector3f(-57.2f, 1.5f, -6.6f)),
            new PoseKeyframe(0.875f, LINEAR, new Vector3f(-1.61f, -2.34f, 1.95f), new Vector3f(-30f, -8.3f, -4.3f)),
            new PoseKeyframe(1.0f, LINEAR, new Vector3f(0f, 0f, 0f), new Vector3f(0f, 0f, 0f))));

    private DigAnimations() {
    }
}
