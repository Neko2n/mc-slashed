package nekotune.minecraft.slashed.common.core.definition;

import java.util.Optional;

import javax.annotation.Nullable;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

import nekotune.minecraft.cracked_api.api.CrackedAPI;
import nekotune.minecraft.cracked_api.common.core.content.IDestructionAction;
import nekotune.minecraft.slashed.common.core.content.registry.SlashedDestructionActions;
import net.minecraft.world.phys.Vec3;

public record WeaponAttack(
        float charge,
        float knockback,
        boolean disableShields,
        @Nullable SweepingCapability sweeping,
        IDestructionAction destruction) {

    public static final Codec<WeaponAttack> CODEC = RecordCodecBuilder.create(i -> i.group(
            Codec.FLOAT.optionalFieldOf("charge", 0f).forGetter(WeaponAttack::charge),
            Codec.FLOAT.optionalFieldOf("knockback", 1f).forGetter(WeaponAttack::knockback),
            Codec.BOOL.optionalFieldOf("disable_shields", false).forGetter(WeaponAttack::disableShields),
            SweepingCapability.CODEC.optionalFieldOf("sweeping")
                    .forGetter(a -> Optional.ofNullable(a.sweeping())),
            CrackedAPI.Registries.DESTRUCTION_ACTIONS.byNameCodec()
                    .optionalFieldOf("destruction")
                    .xmap(o -> o.orElseGet(SlashedDestructionActions.VANILLA),
                            a -> Optional.of(a))
                    .forGetter(WeaponAttack::destruction))
            .apply(i, (charge, knockback, disableShields, sweeping, destruction) -> new WeaponAttack(
                    charge, knockback, disableShields, sweeping.orElse(null), destruction)));

    /**
     * An attack's ability to deal AOE damage.
     * 
     * @param targetBoundingBoxAdjustment The adjustment of the target's bounding
     *                                    box, in blocks, made before checking if
     *                                    they're within range of the AOE
     * @param reachDistanceAdjustment     The adjustment of the attacker's entity
     *                                    interaction range attribute, in blocks,
     *                                    made before checking which entities are
     *                                    within range of the AOE
     * @param damageScale                 The proportion of the original attack's
     *                                    damage which is dealt to enemies caught in
     *                                    the AOE
     */
    public record SweepingCapability(
            Vec3 targetBoundingBoxAdjustment,
            float reachDistanceAdjustment,
            float damageScale) {

        public static final Codec<SweepingCapability> CODEC = RecordCodecBuilder.create(i -> i.group(
                Vec3.CODEC.fieldOf("target_bounding_box_adjustment")
                        .forGetter(SweepingCapability::targetBoundingBoxAdjustment),
                Codec.FLOAT.fieldOf("reach_distance_scale").forGetter(SweepingCapability::reachDistanceAdjustment),
                Codec.FLOAT.fieldOf("damage_scale").forGetter(SweepingCapability::damageScale))
                .apply(i, SweepingCapability::new));
    }
}
