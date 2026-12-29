package nekotune.minecraft.slashed.datagen.assets.model.animation;

import java.util.List;

import org.joml.Vector3f;

import nekotune.minecraft.slashed.client.definition.model.animation.ArmPoseAnimation;
import nekotune.minecraft.slashed.client.definition.model.animation.Easing;
import nekotune.minecraft.slashed.client.definition.model.animation.PoseKeyframe;
import nekotune.minecraft.slashed.client.definition.model.animation.Easing.Curve;
import nekotune.minecraft.slashed.client.definition.model.animation.Easing.Direction;

final class ChargeAnimations {

    private static final Easing LINEAR = new Easing(Curve.LINEAR, Direction.IN);
    private static final Easing QUAD_IN = new Easing(Curve.QUAD, Direction.IN);
    private static final Easing SINE_IN = new Easing(Curve.SINE, Direction.IN);

    public static final ArmPoseAnimation WHACK = new ArmPoseAnimation(List.of(
            new PoseKeyframe(0f, LINEAR, new Vector3f(), new Vector3f()),
            new PoseKeyframe(1f, QUAD_IN, new Vector3f(0f, 1.6f, 1.6f), new Vector3f(5f, 0f, 0f))));

    /** Applied on top of a finished {@link #WHACK} */
    public static final ArmPoseAnimation WHACK_HEAVY = new ArmPoseAnimation(List.of(
            new PoseKeyframe(0f, LINEAR, new Vector3f(), new Vector3f()),
            new PoseKeyframe(1f, QUAD_IN, new Vector3f(0f, 0.87f, 0.73f), new Vector3f(2f, 0f, 0f))));

    /** Tilts the weapon forwards while pulling it back */
    public static final ArmPoseAnimation THRUST = new ArmPoseAnimation(List.of(
            new PoseKeyframe(0.0f, LINEAR, new Vector3f(0f, 0f, 0f), new Vector3f(0f, 0f, 0f)),
            new PoseKeyframe(0.7f, SINE_IN, new Vector3f(1.27f, 0.62f, 3.96f), new Vector3f(-53.1f, 0f, 0f)),
            new PoseKeyframe(1.0f, LINEAR, new Vector3f(1.6f, 2f, 5.6f), new Vector3f(-65f, 0f, 0f))));

    /** Applied on top of a finished {@link #THRUST} */
    public static final ArmPoseAnimation THRUST_HEAVY = new ArmPoseAnimation(List.of(
            new PoseKeyframe(0f, LINEAR, new Vector3f(), new Vector3f()),
            new PoseKeyframe(1f, QUAD_IN, new Vector3f(0f, -0.39f, 1.06f), new Vector3f(2f, 0f, 0f))));

    private ChargeAnimations() {
    }
}
