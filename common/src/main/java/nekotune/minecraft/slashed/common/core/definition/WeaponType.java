package nekotune.minecraft.slashed.common.core.definition;

import java.util.HashSet;
import java.util.Optional;

import com.google.common.collect.ImmutableSet;
import com.google.common.collect.Sets;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

import nekotune.minecraft.persistent_destruction.api.PersistentDestructionAPI;
import nekotune.minecraft.persistent_destruction.common.core.content.IDestructionAction;
import nekotune.minecraft.slashed.common.Slashed;
import nekotune.minecraft.slashed.common.core.content.SwingPose;
import nekotune.minecraft.slashed.common.core.content.destruction.VanillaDestructionAction;
import nekotune.minecraft.slashed.common.core.content.registry.SlashedDestructionActions;
import nekotune.minecraft.slashed.common.core.content.registry.custom.SlashedRegistries;
import io.netty.buffer.ByteBuf;
import net.minecraft.core.Registry;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;

public record WeaponType(
        CritCondition critCondition,
        float chargeRequirement,
        float cooldownRequirement,
        float chargeSlowdown,
        AttackEffects effects,
        SwingPose pose,
        IDestructionAction destructionAction,
        ImmutableSet<WeaponCapability> capabilities) {

    public static final ResourceKey<Registry<WeaponType>> DYNAMIC_REGISTRY_KEY = ResourceKey
            .createRegistryKey(
                    ResourceLocation.fromNamespaceAndPath(Slashed.MOD_ID, "weapon_type"));

    public static final ImmutableSet<WeaponCapability> NO_CAPABILITIES = Sets
            .immutableEnumSet(new HashSet<WeaponCapability>());

    public static final float DEFAULT_CHARGE_SLOWDOWN = 0.5f;

    public static final Codec<WeaponType> DIRECT_CODEC = RecordCodecBuilder.create(i -> i.group(
            SlashedRegistries.CRIT_CONDITIONS.byNameCodec().fieldOf("crit_condition")
                    .forGetter(WeaponType::critCondition),
            Codec.FLOAT.optionalFieldOf("charge_requirement", 0f)
                    .forGetter(WeaponType::chargeRequirement),
            Codec.FLOAT.optionalFieldOf("cooldown_requirement", 1f)
                    .forGetter(WeaponType::cooldownRequirement),
            Codec.FLOAT.optionalFieldOf("charge_slowdown", DEFAULT_CHARGE_SLOWDOWN)
                    .forGetter(WeaponType::chargeSlowdown),
            AttackEffects.CODEC.optionalFieldOf("effects", AttackEffects.NONE)
                    .forGetter(WeaponType::effects),
            SwingPose.CODEC.optionalFieldOf("pose", SwingPose.WHACK)
                    .forGetter(WeaponType::pose),
            PersistentDestructionAPI.Registries.DESTRUCTION_ACTIONS.byNameCodec()
                    .optionalFieldOf("destruction_action")
                    .xmap(o -> o.orElseGet(SlashedDestructionActions.VANILLA),
                            a -> Optional.of(a))
                    .forGetter(WeaponType::destructionAction),
            WeaponCapability.SET_CODEC.optionalFieldOf("capabilities", NO_CAPABILITIES)
                    .forGetter(WeaponType::capabilities))
            .apply(i, WeaponType::new));

    public static final Codec<ResourceKey<WeaponType>> KEY_CODEC = ResourceKey.codec(DYNAMIC_REGISTRY_KEY);

    public static final StreamCodec<ByteBuf, ResourceKey<WeaponType>> KEY_STREAM_CODEC = ResourceKey
            .streamCodec(DYNAMIC_REGISTRY_KEY);

    public boolean vanillaMining() {
        return this.destructionAction() instanceof VanillaDestructionAction;
    }

    public record AttackEffects(Optional<SwingEffect> swing, Optional<HitEffect> hit) {

        public static final AttackEffects NONE = new AttackEffects(Optional.empty(), Optional.empty());

        public static final Codec<AttackEffects> CODEC = RecordCodecBuilder.create(i -> i.group(
                SlashedRegistries.SWING_EFFECTS.byNameCodec().optionalFieldOf("swing")
                        .forGetter(AttackEffects::swing),
                SlashedRegistries.HIT_EFFECTS.byNameCodec().optionalFieldOf("hit")
                        .forGetter(AttackEffects::hit))
                .apply(i, AttackEffects::new));
    }
}
