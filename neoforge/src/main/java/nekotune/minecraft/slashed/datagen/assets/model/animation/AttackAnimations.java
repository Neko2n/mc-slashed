package nekotune.minecraft.slashed.datagen.assets.model.animation;

import java.util.List;

import org.joml.Vector3f;

import nekotune.minecraft.slashed.client.definition.model.animation.ArmPoseAnimation;
import nekotune.minecraft.slashed.client.definition.model.animation.Easing;
import nekotune.minecraft.slashed.client.definition.model.animation.PoseKeyframe;
import nekotune.minecraft.slashed.client.definition.model.animation.Easing.Curve;
import nekotune.minecraft.slashed.client.definition.model.animation.Easing.Direction;

final class AttackAnimations {

    private static final Easing BACK_OUT = new Easing(Curve.BACK, Direction.OUT);
    private static final Easing CIRCLE_OUT = new Easing(Curve.CIRCLE, Direction.OUT);
    private static final Easing EXPO_IN = new Easing(Curve.EXPO, Direction.IN);
    private static final Easing EXPO_OUT = new Easing(Curve.EXPO, Direction.OUT);
    private static final Easing LINEAR = new Easing(Curve.LINEAR, Direction.IN);
    private static final Easing QUAD_IN = new Easing(Curve.QUAD, Direction.IN);
    private static final Easing QUAD_OUT = new Easing(Curve.QUAD, Direction.OUT);
    private static final Easing SINE_IN_OUT = new Easing(Curve.SINE, Direction.IN_OUT);
    private static final Easing SINE_OUT = new Easing(Curve.SINE, Direction.OUT);

    /** Derived from vanilla's default swinging animation */
    public static final ArmPoseAnimation WHACK = new ArmPoseAnimation(List.of(
            new PoseKeyframe(0.0f, LINEAR, new Vector3f(0f, 0f, 0f), new Vector3f(0f, 0f, 0f)),
            new PoseKeyframe(0.025f, QUAD_OUT, new Vector3f(-3.05f, 2.68f, -0.25f), new Vector3f(-33.2f, -2.8f, 20.2f)),
            new PoseKeyframe(0.1f, SINE_OUT, new Vector3f(-5.36f, 2.93f, -0.99f), new Vector3f(-56.9f, -9f, 34.8f)),
            new PoseKeyframe(0.2f, LINEAR, new Vector3f(-6.31f, 1.04f, -1.88f), new Vector3f(-66.3f, -13.1f, 39.1f)),
            new PoseKeyframe(0.4f, LINEAR, new Vector3f(-5.85f, -2.37f, -3.04f), new Vector3f(-63.4f, -14.8f, 29.8f)),
            new PoseKeyframe(0.55f, LINEAR, new Vector3f(-4.64f, -3.2f, -3.16f), new Vector3f(-52.3f, -16.8f, 17.7f)),
            new PoseKeyframe(0.8f, LINEAR, new Vector3f(-2.08f, -1.97f, -1.88f), new Vector3f(-24.1f, -17.9f, 6.5f)),
            new PoseKeyframe(1.0f, LINEAR, new Vector3f(0f, 0f, 0f), new Vector3f(0f, 0f, 0f))));

    /** Swings more sideways along the "blade" of the weapon */
    public static final ArmPoseAnimation SLASH = new ArmPoseAnimation(List.of(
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

    /** Like {@link #SLASH}, but tuned for weapons without an attack cooldown */
    public static final ArmPoseAnimation SLASH_SPAM = new ArmPoseAnimation(List.of(
            new PoseKeyframe(0.0f, LINEAR, new Vector3f(0f, 0f, 0f), new Vector3f(0f, 0f, 0f)),
            new PoseKeyframe(0.025f, CIRCLE_OUT, new Vector3f(-3.81f, 2.67f, 6.01f), new Vector3f(-68.8f, 15.1f, 14.5f)),
            new PoseKeyframe(0.05f, LINEAR, new Vector3f(-5.17f, 3.11f, 4.99f), new Vector3f(-93.1f, 22f, 29.7f)),
            new PoseKeyframe(0.1f, LINEAR, new Vector3f(-6.7f, 2.73f, 1.64f), new Vector3f(-120.4f, 25.4f, 53.4f)),
            new PoseKeyframe(0.175f, LINEAR, new Vector3f(-7.74f, 0.96f, -1.85f), new Vector3f(-136.8f, 24.6f, 71.1f)),
            new PoseKeyframe(0.275f, LINEAR, new Vector3f(-7.98f, -2f, -3.59f), new Vector3f(-139.4f, 25.9f, 73.5f)),
            new PoseKeyframe(0.4f, LINEAR, new Vector3f(-7.32f, -5.45f, -2.87f), new Vector3f(-127f, 30.4f, 56.5f)),
            new PoseKeyframe(0.6f, LINEAR, new Vector3f(-5.2f, -8.95f, 1.13f), new Vector3f(-86.3f, 22.2f, 10.8f)),
            new PoseKeyframe(0.725f, LINEAR, new Vector3f(-3.6f, -8.95f, 2.67f), new Vector3f(-62.1f, 4.9f, -5.4f)),
            new PoseKeyframe(0.85f, LINEAR, new Vector3f(-1.94f, -6.41f, 2.24f), new Vector3f(-35.8f, -7.7f, -5.6f)),
            new PoseKeyframe(1.0f, LINEAR, new Vector3f(0f, 0f, 0f), new Vector3f(0f, 0f, 0f))));

    /** {@link #THRUST}, but starts from the end of {@link ChargeAnimations#THRUST} */
    public static final ArmPoseAnimation THRUST_CHARGE = new ArmPoseAnimation(List.of(
            new PoseKeyframe(0.0f, LINEAR, new Vector3f(1.6f, 2f, 5.6f), new Vector3f(-65f, 0f, 0f)),
            new PoseKeyframe(0.05f, SINE_IN_OUT, new Vector3f(1.6f, 2.56f, 11.77f), new Vector3f(-70f, 0f, 0f)),
            new PoseKeyframe(0.2f, BACK_OUT, new Vector3f(0f, 2.56f, 1.37f), new Vector3f(-70f, 0f, 0f)),
            new PoseKeyframe(0.6f, EXPO_IN, new Vector3f(0f, 2.35f, 1.51f), new Vector3f(-66.5f, 0f, 0f)),
            new PoseKeyframe(0.7f, QUAD_IN, new Vector3f(0f, 0.55f, 1.64f), new Vector3f(-35f, 0f, 0f)),
            new PoseKeyframe(1.0f, EXPO_OUT, new Vector3f(0f, 0f, 0f), new Vector3f(0f, 0f, 0f))));

    public static final ArmPoseAnimation THRUST;

    static {
        final Easing linear = new Easing(Curve.LINEAR, Direction.IN);
        final Vector3f zero = new Vector3f();
        final Vector3f tilt = new Vector3f(-70f, 0f, 0f);
        final Vector3f extended = new Vector3f(0f, 2.56f, 1.37f);

        THRUST = new ArmPoseAnimation(List.of(
                new PoseKeyframe(0f, linear, zero, zero),
                new PoseKeyframe(0.05f, new Easing(Curve.SINE, Direction.IN_OUT),
                        new Vector3f(1.6f, 2.56f, 11.77f), tilt),
                new PoseKeyframe(0.2f, new Easing(Curve.BACK, Direction.OUT), extended, tilt),
                new PoseKeyframe(0.4f, linear, extended, tilt),
                new PoseKeyframe(1f, new Easing(Curve.EXPO, Direction.IN_OUT), zero, zero)));
    }

    private AttackAnimations() {
    }
}
