package nekotune.minecraft.slashed.client.definition.model.animation;

import java.util.Locale;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

import net.minecraft.util.StringRepresentable;

public record Easing(Curve curve, Direction direction) {

    public static final Codec<Easing> CODEC = RecordCodecBuilder.create(i -> i.group(
            Curve.CODEC.fieldOf("curve").forGetter(Easing::curve),
            Direction.CODEC.fieldOf("direction").forGetter(Easing::direction))
            .apply(i, Easing::new));

    public float apply(final float alpha) {
        return this.curve.apply(alpha, this.direction);
    }

    public static enum Curve implements StringRepresentable, CurveFunction {
        LINEAR((final float alpha, final Direction direction) -> alpha),
        CIRCLE((final float alpha, final Direction direction) -> switch (direction) {
            case IN -> (float) (1D - Math.sqrt(1D - Math.pow(alpha, 2D)));
            case OUT -> (float) Math.sqrt(1D - Math.pow(alpha - 1D, 2D));
            case IN_OUT -> alpha < 0.5f
                    ? (float) ((1D - Math.sqrt(1D - Math.pow(2D * alpha, 2D))) / 2D)
                    : (float) ((Math.sqrt(1D - Math.pow(2D - 2D * alpha, 2D)) + 1D) / 2D);
        }),
        QUAD((final float alpha, final Direction direction) -> switch (direction) {
            case IN -> (float) Math.pow(alpha, 2D);
            case OUT -> (float) (1D - Math.pow(1D - alpha, 2D));
            case IN_OUT -> alpha < 0.5f
                    ? (float) (2D * Math.pow(alpha, 2D))
                    : (float) (1D - Math.pow(2D - 2D * alpha, 2D) / 2D);
        }),
        SINE((final float alpha, final Direction direction) -> switch (direction) {
            case IN -> (float) (1D - Math.cos(alpha * Math.PI / 2D));
            case OUT -> (float) Math.sin(alpha * Math.PI / 2D);
            case IN_OUT -> (float) ((1D - Math.cos(alpha * Math.PI)) / 2D);
        }),
        CUBE((final float alpha, final Direction direction) -> switch (direction) {
            case IN -> (float) Math.pow(alpha, 3D);
            case OUT -> (float) (1D - Math.pow(1D - alpha, 3D));
            case IN_OUT -> alpha < 0.5f
                    ? (float) (4D * Math.pow(alpha, 3D))
                    : (float) (1D - Math.pow(2D - 2D * alpha, 3D) / 2D);
        }),
        QUART((final float alpha, final Direction direction) -> switch (direction) {
            case IN -> (float) Math.pow(alpha, 4D);
            case OUT -> (float) (1D - Math.pow(1D - alpha, 4D));
            case IN_OUT -> alpha < 0.5f
                    ? (float) (8D * Math.pow(alpha, 4D))
                    : (float) (1D - Math.pow(2D - 2D * alpha, 4D) / 2D);
        }),
        QUINT((final float alpha, final Direction direction) -> switch (direction) {
            case IN -> (float) Math.pow(alpha, 5D);
            case OUT -> (float) (1D - Math.pow(1D - alpha, 5D));
            case IN_OUT -> alpha < 0.5f
                    ? (float) (16D * Math.pow(alpha, 5D))
                    : (float) (1D - Math.pow(2D - 2D * alpha, 5D) / 2D);
        }),
        BACK((final float alpha, final Direction direction) -> switch (direction) {
            case IN -> (float) (2.70158D * Math.pow(alpha, 3D) - 1.70158D * Math.pow(alpha, 2D));
            case OUT -> (float) (1D + 2.70158D * Math.pow(alpha - 1D, 3D) + 1.70158D * Math.pow(alpha - 1D, 2D));
            case IN_OUT -> alpha < 0.5f
                    ? (float) (Math.pow(2D * alpha, 2D) * (3.5949095D * 2D * alpha - 2.5949095D) / 2D)
                    : (float) ((Math.pow(2D * alpha - 2D, 2D)
                            * (3.5949095D * (2D * alpha - 2D) + 2.5949095D) + 2D) / 2D);
        }),
        EXPO((final float alpha, final Direction direction) -> switch (direction) {
            case IN -> alpha <= 0f ? 0f : (float) Math.pow(2D, 10D * alpha - 10D);
            case OUT -> alpha >= 1f ? 1f : (float) (1D - Math.pow(2D, -10D * alpha));
            case IN_OUT -> {
                if (alpha <= 0f)
                    yield 0f;
                if (alpha >= 1f)
                    yield 1f;
                yield alpha < 0.5f
                        ? (float) (Math.pow(2D, 20D * alpha - 10D) / 2D)
                        : (float) ((2D - Math.pow(2D, -20D * alpha + 10D)) / 2D);
            }
        });

        public static final StringRepresentableCodec<Curve> CODEC = StringRepresentable
                .fromEnum(Curve::values);

        private final CurveFunction func;

        private Curve(final CurveFunction func) {
            this.func = func;
        }

        @Override
        public float apply(final float alpha, final Direction direction) {
            return this.func.apply(alpha, direction);
        }

        @Override
        public String getSerializedName() {
            return this.name().toLowerCase(Locale.ROOT);
        }
    }

    public static enum Direction implements StringRepresentable {
        IN,
        OUT,
        IN_OUT;

        public static final StringRepresentableCodec<Direction> CODEC = StringRepresentable
                .fromEnum(Direction::values);

        @Override
        public String getSerializedName() {
            return this.name().toLowerCase(Locale.ROOT);
        }
    }

    @FunctionalInterface
    public static interface CurveFunction {
        public float apply(final float alpha, final Direction direction);
    }
}
