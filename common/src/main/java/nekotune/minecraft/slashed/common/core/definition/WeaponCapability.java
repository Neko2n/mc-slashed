package nekotune.minecraft.slashed.common.core.definition;

import java.util.Optional;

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

public record WeaponCapability(
        CritCondition critCondition,
        float chargeRequirement,
        float cooldownRequirement,
        AttackEffects effects,
        SwingPose pose,
        IDestructionAction destructionAction,
        boolean hasBlockingCapability,
        boolean dualWield) {

    public static final ResourceKey<Registry<WeaponCapability>> DYNAMIC_REGISTRY_KEY = ResourceKey
            .createRegistryKey(
                    ResourceLocation.fromNamespaceAndPath(Slashed.MOD_ID, "weapon_type"));

    public static final Codec<WeaponCapability> DIRECT_CODEC = RecordCodecBuilder.create(i -> i.group(
            SlashedRegistries.CRIT_CONDITIONS.byNameCodec().fieldOf("crit_condition")
                    .forGetter(WeaponCapability::critCondition),
            Codec.FLOAT.optionalFieldOf("charge_requirement", 0f)
                    .forGetter(WeaponCapability::chargeRequirement),
            Codec.FLOAT.optionalFieldOf("cooldown_requirement", 1f)
                    .forGetter(WeaponCapability::cooldownRequirement),
            AttackEffects.CODEC.optionalFieldOf("effects", AttackEffects.NONE)
                    .forGetter(WeaponCapability::effects),
            SwingPose.CODEC.optionalFieldOf("pose", SwingPose.WHACK)
                    .forGetter(WeaponCapability::pose),
            PersistentDestructionAPI.Registries.DESTRUCTION_ACTIONS.byNameCodec()
                    .optionalFieldOf("destruction_action")
                    .xmap(o -> o.orElseGet(SlashedDestructionActions.VANILLA),
                            a -> Optional.of(a))
                    .forGetter(WeaponCapability::destructionAction),
            Codec.BOOL.optionalFieldOf("has_block_capability", false)
                    .forGetter(WeaponCapability::hasBlockingCapability),
            Codec.BOOL.optionalFieldOf("dual_wield", false)
                    .forGetter(WeaponCapability::dualWield))
            .apply(i, WeaponCapability::new));

    public static final Codec<ResourceKey<WeaponCapability>> KEY_CODEC = ResourceKey.codec(DYNAMIC_REGISTRY_KEY);

    public static final StreamCodec<ByteBuf, ResourceKey<WeaponCapability>> KEY_STREAM_CODEC = ResourceKey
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
