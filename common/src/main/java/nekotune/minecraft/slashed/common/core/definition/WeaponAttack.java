package nekotune.minecraft.slashed.common.core.definition;

import java.util.Optional;

import javax.annotation.Nullable;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

import nekotune.minecraft.cracked_api.api.CrackedAPI;
import nekotune.minecraft.cracked_api.common.core.content.IDestructionAction;
import nekotune.minecraft.slashed.common.core.content.registry.SlashedDestructionActions;
import net.minecraft.world.phys.Vec3;

/**
 * Represents an attack that can be used by a weapon.
 * 
 * @param damage         The damage of the attack, as a multiplier of the
 *                       weapon's base damage
 * @param charge         The charge required to perform the attack, as a
 *                       multiplier of the weapon's cooldown time
 * @param knockback      The knockback of the attack, as a scaled vector
 * @param disableShields Whether the attack disables shields
 * @param hitbox         The hitbox of the attack, or null if the attack is
 *                       hitscan (vanilla logic)
 * @param sweeping       The sweeping capability of the attack, or null if the
 *                       attack does not have sweeping
 * @param destruction    How the attack should mine blocks (vanilla mining is
 *                       represented by
 *                       {@link SlashedDestructionActions#VANILLA})
 */
public record WeaponAttack(
        float damage,
        float charge,
        Vec3 knockback,
        boolean disableShields,
        @Nullable AttackHitbox hitbox,
        @Nullable SweepingCapability sweeping,
        IDestructionAction destruction) {

    public static final Codec<WeaponAttack> CODEC = RecordCodecBuilder.create(i -> i.group(
            Codec.FLOAT.optionalFieldOf("damage", 1f)
                    .forGetter(WeaponAttack::damage),
            Codec.FLOAT.optionalFieldOf("charge", 0f)
                    .forGetter(WeaponAttack::charge),
            Vec3.CODEC.optionalFieldOf("knockback", new Vec3(0D, 0D, 1D))
                    .forGetter(WeaponAttack::knockback),
            Codec.BOOL.optionalFieldOf("disable_shields", false)
                    .forGetter(WeaponAttack::disableShields),
            AttackHitbox.CODEC.optionalFieldOf("hitbox")
                    .forGetter(a -> Optional.ofNullable(a.hitbox())),
            SweepingCapability.CODEC.optionalFieldOf("sweeping")
                    .forGetter(a -> Optional.ofNullable(a.sweeping())),
            CrackedAPI.Registries.DESTRUCTION_ACTIONS.byNameCodec().optionalFieldOf("destruction")
                    .xmap(o -> o.orElseGet(SlashedDestructionActions.VANILLA),
                            a -> Optional.of(a))
                    .forGetter(WeaponAttack::destruction))
            .apply(i,
                    (damage, charge, knockback, disableShields, hitbox, sweeping, destruction) -> new WeaponAttack(
                            damage, charge, knockback, disableShields, hitbox.orElse(null), sweeping.orElse(null),
                            destruction)));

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
