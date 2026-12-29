package nekotune.minecraft.slashed.client.definition.model;

import java.util.Optional;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

import nekotune.minecraft.slashed.client.definition.model.animation.ChargePoseAnimation;
import nekotune.minecraft.slashed.client.definition.model.animation.SwingPoseAnimation;

public record WeaponTypeModel(WeaponPoseAnimations animations) {

    public static final Codec<WeaponTypeModel> CODEC = RecordCodecBuilder.create(i -> i.group(
            WeaponPoseAnimations.CODEC.fieldOf("animations").forGetter(WeaponTypeModel::animations))
            .apply(i, WeaponTypeModel::new));

    public static record WeaponPoseAnimations(SwingPoseAnimations swing, ChargePoseAnimations charge) {

        public static final Codec<WeaponPoseAnimations> CODEC = RecordCodecBuilder.create(i -> i.group(
                SwingPoseAnimations.CODEC.fieldOf("swing").forGetter(WeaponPoseAnimations::swing),
                ChargePoseAnimations.CODEC.fieldOf("charge").forGetter(WeaponPoseAnimations::charge))
                .apply(i, WeaponPoseAnimations::new));

        public static record SwingPoseAnimations(SwingPoseAnimationSet attack,
                SwingPoseAnimationSet dig) {

            public static final Codec<SwingPoseAnimations> CODEC = RecordCodecBuilder.create(i -> i.group(
                    SwingPoseAnimationSet.CODEC.fieldOf("attack")
                            .forGetter(SwingPoseAnimations::attack),
                    SwingPoseAnimationSet.CODEC.optionalFieldOf("dig")
                            .forGetter(s -> Optional.of(s.dig())))
                    .apply(i, (attack, dig) -> new SwingPoseAnimations(
                            attack, dig.orElse(attack))));

            public static record SwingPoseAnimationSet(SwingPoseAnimation swing,
                    SwingPoseAnimation heavySwing) {

                public static final Codec<SwingPoseAnimationSet> CODEC = RecordCodecBuilder.create(i -> i.group(
                        SwingPoseAnimation.CODEC.fieldOf("swing")
                                .forGetter(SwingPoseAnimationSet::swing),
                        SwingPoseAnimation.CODEC.optionalFieldOf("heavy_swing")
                                .forGetter(s -> Optional.of(s.heavySwing())))
                        .apply(i, (swing, heavySwing) -> new SwingPoseAnimationSet(
                                swing, heavySwing.orElse(swing))));
            }
        }

        public static record ChargePoseAnimations(ChargePoseAnimation swing, ChargePoseAnimation heavy) {

            public static final Codec<ChargePoseAnimations> CODEC = RecordCodecBuilder.create(i -> i.group(
                    ChargePoseAnimation.CODEC.fieldOf("swing")
                            .forGetter(ChargePoseAnimations::swing),
                    ChargePoseAnimation.CODEC.optionalFieldOf("heavy")
                            .forGetter(s -> Optional.of(s.heavy())))
                    .apply(i, (swing, heavy) -> new ChargePoseAnimations(
                            swing, heavy.orElse(swing))));
        }
    }
}
