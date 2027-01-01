package nekotune.minecraft.slashed.client.definition.model;

import java.util.Map;
import java.util.Optional;

import javax.annotation.Nullable;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

import nekotune.minecraft.slashed.client.definition.model.animation.ChargePoseAnimation;
import nekotune.minecraft.slashed.client.definition.model.animation.SwingPoseAnimation;
import nekotune.minecraft.slashed.client.definition.model.effects.HitEffect;
import nekotune.minecraft.slashed.client.definition.model.effects.SwingEffect;
import net.minecraft.resources.ResourceLocation;

public record WeaponTypeModel(WeaponPoseAnimations animations, WeaponEffects effects) {
    
    private static volatile Map<ResourceLocation, WeaponTypeModel> mappings = Map.of();
    
    /**
     * Gets the {@link WeaponTypeModel} associated with the given weapon type.
     * 
     * @param id The ID of the weapon type to look up
     * @return The {@link WeaponTypeModel}, or null if no model is
     *         associated with the given weapon type
     */
    public static @Nullable WeaponTypeModel get(final ResourceLocation id) {
        return mappings.get(id);
    }

    public static void setMappings(final Map<ResourceLocation, WeaponTypeModel> mappings) {
        WeaponTypeModel.mappings = mappings;
    }

    public static final Codec<WeaponTypeModel> CODEC = RecordCodecBuilder.create(i -> i.group(
            WeaponPoseAnimations.CODEC.fieldOf("animations").forGetter(WeaponTypeModel::animations),
            WeaponEffects.CODEC.fieldOf("effects").forGetter(WeaponTypeModel::effects))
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

        public static record ChargePoseAnimations(ChargePoseAnimation swing, ChargePoseAnimation heavySwing) {

            public static final Codec<ChargePoseAnimations> CODEC = RecordCodecBuilder.create(i -> i.group(
                    ChargePoseAnimation.CODEC.fieldOf("swing")
                            .forGetter(ChargePoseAnimations::swing),
                    ChargePoseAnimation.CODEC.optionalFieldOf("heavy_swing")
                            .forGetter(s -> Optional.of(s.heavySwing())))
                    .apply(i, (swing, heavy) -> new ChargePoseAnimations(
                            swing, heavy.orElse(swing))));
        }
    }

    public static record WeaponEffects(SwingEffects swing, HitEffects hit) {

        public static final Codec<WeaponEffects> CODEC = RecordCodecBuilder.create(i -> i.group(
                SwingEffects.CODEC.fieldOf("swing").forGetter(WeaponEffects::swing),
                HitEffects.CODEC.fieldOf("hit").forGetter(WeaponEffects::hit))
                .apply(i, WeaponEffects::new));

        public static record SwingEffects(SwingEffectSet attack, SwingEffectSet dig) {

            public static final Codec<SwingEffects> CODEC = RecordCodecBuilder.create(i -> i.group(
                    SwingEffectSet.CODEC.fieldOf("attack")
                            .forGetter(SwingEffects::attack),
                    SwingEffectSet.CODEC.optionalFieldOf("dig")
                            .forGetter(s -> Optional.of(s.dig())))
                    .apply(i, (attack, dig) -> new SwingEffects(
                            attack, dig.orElse(attack))));

            public static record SwingEffectSet(SwingEffect swing, SwingEffect heavySwing) {

                public static final Codec<SwingEffectSet> CODEC = RecordCodecBuilder.create(i -> i.group(
                        SwingEffect.CODEC.fieldOf("swing")
                                .forGetter(SwingEffectSet::swing),
                        SwingEffect.CODEC.optionalFieldOf("heavy_swing")
                                .forGetter(s -> Optional.of(s.heavySwing())))
                        .apply(i, (swing, heavySwing) -> new SwingEffectSet(
                                swing, heavySwing.orElse(swing))));
            }
        }

        public static record HitEffects(HitEffect swing, HitEffect heavySwing) {

            public static final Codec<HitEffects> CODEC = RecordCodecBuilder.create(i -> i.group(
                    HitEffect.CODEC.fieldOf("swing")
                            .forGetter(HitEffects::swing),
                    HitEffect.CODEC.optionalFieldOf("heavy_swing")
                            .forGetter(s -> Optional.of(s.heavySwing())))
                    .apply(i, (swing, heavySwing) -> new HitEffects(
                            swing, heavySwing.orElse(swing))));
        }
    }
}
