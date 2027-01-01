package nekotune.minecraft.slashed.common.core.definition;

import java.util.Collection;
import java.util.HashSet;
import java.util.IdentityHashMap;
import java.util.Optional;

import javax.annotation.Nullable;

import com.google.common.collect.ImmutableSet;
import com.google.common.collect.Sets;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

import nekotune.minecraft.slashed.common.Slashed;
import nekotune.minecraft.slashed.common.core.definition.destruction.VanillaDestructionAction;
import nekotune.minecraft.slashed.common.core.content.registry.custom.SlashedRegistries;
import nekotune.minecraft.slashed.common.core.definition.effect.HitEffect;
import nekotune.minecraft.slashed.common.core.definition.effect.SwingEffect;
import io.netty.buffer.ByteBuf;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderLookup.RegistryLookup;
import net.minecraft.core.Registry;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;

// TODO unique swing/hit FX depending on the used WeaponAttack
public record WeaponType(
        CritCondition critCondition,
        float swingCooldown,
        WeaponAttack attack,
        @Nullable WeaponAttack heavyAttack,
        MoveSpeedModifiers moveSpeedModifiers,
        AttackEffects effects,
        ImmutableSet<WeaponCapability> capabilities) {

    public static final ResourceKey<Registry<WeaponType>> DYNAMIC_REGISTRY_KEY = ResourceKey
            .createRegistryKey(
                    ResourceLocation.fromNamespaceAndPath(Slashed.MOD_ID, "weapon_type"));

    public static final ImmutableSet<WeaponCapability> NO_CAPABILITIES = Sets
            .immutableEnumSet(new HashSet<WeaponCapability>());

    public static final Codec<WeaponType> DIRECT_CODEC = RecordCodecBuilder.create(i -> i.group(
            SlashedRegistries.CRIT_CONDITIONS.byNameCodec().fieldOf("crit_condition")
                    .forGetter(WeaponType::critCondition),
            Codec.FLOAT.fieldOf("swing_cooldown").forGetter(WeaponType::swingCooldown),
            WeaponAttack.CODEC.fieldOf("attack").forGetter(WeaponType::attack),
            WeaponAttack.CODEC.optionalFieldOf("heavy_attack")
                    .forGetter(w -> Optional.ofNullable(w.heavyAttack())),
            MoveSpeedModifiers.CODEC.optionalFieldOf("move_speed_modifiers", MoveSpeedModifiers.NONE)
                    .forGetter(WeaponType::moveSpeedModifiers),
            AttackEffects.CODEC.optionalFieldOf("effects", AttackEffects.NONE)
                    .forGetter(WeaponType::effects),
            WeaponCapability.SET_CODEC.optionalFieldOf("capabilities", NO_CAPABILITIES)
                    .forGetter(WeaponType::capabilities))
            .apply(i, (critCondition, swingCooldown, attack, heavyAttack,
                    moveSpeedModifiers, effects, capabilities) -> new WeaponType(
                            critCondition, swingCooldown, attack, heavyAttack.orElse(null),
                            moveSpeedModifiers, effects, capabilities)));

    public static final Codec<ResourceKey<WeaponType>> KEY_CODEC = ResourceKey.codec(DYNAMIC_REGISTRY_KEY);

    public static final StreamCodec<ByteBuf, ResourceKey<WeaponType>> KEY_STREAM_CODEC = ResourceKey
            .streamCodec(DYNAMIC_REGISTRY_KEY);

    public static @Nullable WeaponType fromKey(final ResourceKey<WeaponType> key,
            final RegistryLookup<WeaponType> lookup) {
        final @Nullable WeaponType weaponType = key == null ? null
                : lookup.get(key).map(Holder::value).orElse(null);
        if (key != null && weaponType == null) {
            Slashed.LOG.warn("Unknown weapon type \"{}\"", key.location());
            return null;
        }
        return weaponType;
    }

    private static volatile IdentityHashMap<WeaponType, ResourceKey<WeaponType>> keys = new IdentityHashMap<>();

    public static void setKeys(final Collection<ResourceKey<WeaponType>> keys,
            final RegistryLookup<WeaponType> lookup) {
        final IdentityHashMap<WeaponType, ResourceKey<WeaponType>> mappings = new IdentityHashMap<>();
        for (final ResourceKey<WeaponType> key : keys) {
            final @Nullable WeaponType weaponType = fromKey(key, lookup);
            if (weaponType == null)
                continue;
            mappings.put(weaponType, key);
        }
        WeaponType.keys = mappings;
    }

    public @Nullable ResourceKey<WeaponType> key() {
        return keys.get(this);
    }

    public @Nullable ResourceLocation location() {
        final @Nullable ResourceKey<WeaponType> key = this.key();
        return key == null ? null : key.location();
    }

    public boolean vanillaMining() {
        return this.attack().destruction() instanceof VanillaDestructionAction;
    }

    public record AttackEffects(@Nullable SwingEffect swing, @Nullable HitEffect hit) {

        public static final AttackEffects NONE = new AttackEffects(null, null);

        public static final Codec<AttackEffects> CODEC = RecordCodecBuilder.create(i -> i.group(
                SlashedRegistries.SWING_EFFECTS.byNameCodec()
                        .optionalFieldOf("swing")
                        .forGetter(e -> Optional.ofNullable(e.swing())),
                SlashedRegistries.HIT_EFFECTS.byNameCodec()
                        .optionalFieldOf("hit")
                        .forGetter(e -> Optional.ofNullable(e.hit())))
                .apply(i, (swing, hit) -> new AttackEffects(swing.orElse(null), hit.orElse(null))));
    }

    public record MoveSpeedModifiers(
            float charge,
            float block,
            float attack,
            float heavyAttack,
            float dig) {

        public static final MoveSpeedModifiers NONE = new MoveSpeedModifiers(1f, 1f, 1f, 1f, 1f);

        public static final Codec<MoveSpeedModifiers> CODEC = RecordCodecBuilder.create(i -> i.group(
                Codec.FLOAT.optionalFieldOf("charge", NONE.charge())
                        .forGetter(MoveSpeedModifiers::charge),
                Codec.FLOAT.optionalFieldOf("block", NONE.block())
                        .forGetter(MoveSpeedModifiers::block),
                Codec.FLOAT.optionalFieldOf("attack", NONE.attack())
                        .forGetter(MoveSpeedModifiers::attack),
                Codec.FLOAT.optionalFieldOf("heavy_attack", NONE.heavyAttack())
                        .forGetter(MoveSpeedModifiers::heavyAttack),
                Codec.FLOAT.optionalFieldOf("dig", NONE.dig())
                        .forGetter(MoveSpeedModifiers::dig))
                .apply(i, MoveSpeedModifiers::new));
    }
}
