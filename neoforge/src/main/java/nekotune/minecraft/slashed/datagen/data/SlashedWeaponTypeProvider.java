package nekotune.minecraft.slashed.datagen.data;

import java.util.HashMap;
import java.util.Optional;
import java.util.Set;
import java.util.function.Supplier;

import com.google.common.collect.ImmutableSet;
import com.google.common.collect.Sets;

import nekotune.minecraft.cracked_api.common.core.content.IDestructionAction;
import nekotune.minecraft.slashed.common.Slashed;
import nekotune.minecraft.slashed.common.core.content.data.SlashedWeaponTypes;
import nekotune.minecraft.slashed.common.core.content.registry.SlashedDestructionActions;
import nekotune.minecraft.slashed.common.core.content.registry.custom.SlashedCritConditions;
import nekotune.minecraft.slashed.common.core.content.registry.custom.SlashedHitEffects;
import nekotune.minecraft.slashed.common.core.content.registry.custom.SlashedSwingEffects;
import nekotune.minecraft.slashed.common.core.definition.effect.HitEffect;
import nekotune.minecraft.slashed.common.core.definition.effect.SwingEffect;
import nekotune.minecraft.slashed.common.core.definition.WeaponCapability;
import nekotune.minecraft.slashed.common.core.definition.WeaponType;
import nekotune.minecraft.slashed.common.core.definition.WeaponType.AttackEffects;
import nekotune.minecraft.slashed.common.core.definition.WeaponType.DestructionActions;
import nekotune.minecraft.slashed.common.core.definition.WeaponType.MoveSpeedModifiers;
import nekotune.minecraft.slashed.datagen.IDataGenerator;
import net.minecraft.core.RegistrySetBuilder;
import net.minecraft.data.worldgen.BootstrapContext;
import net.minecraft.resources.ResourceKey;
import net.neoforged.neoforge.common.data.DatapackBuiltinEntriesProvider;

public final class SlashedWeaponTypeProvider extends DatapackBuiltinEntriesProvider {

    private static final RegistrySetBuilder BUILDER = new RegistrySetBuilder()
            .add(WeaponType.DYNAMIC_REGISTRY_KEY, SlashedWeaponTypeProvider::bootstrap);

    private static final HashMap<ResourceKey<WeaponType>, Boolean> completion = new HashMap<>();

    public SlashedWeaponTypeProvider(final IDataGenerator generator) {
        super(generator.packOutput(), generator.lookupProvider(), BUILDER, Set.of(Slashed.MOD_ID));
    }

    private static void bootstrap(final BootstrapContext<WeaponType> context) {

        register(context, SlashedWeaponTypes.SWORD, new WeaponType(
                SlashedCritConditions.FALLING.get(), 1f, 0f,
                new MoveSpeedModifiers(0.5f, 0.5f, 0.5f, 0.25f, 0.5f),
                effects(SlashedSwingEffects.SLASH, SlashedHitEffects.CUT),
                destructionActions(SlashedDestructionActions.BLOCK, SlashedDestructionActions.BLOCK_HEAVY),
                capabilities(WeaponCapability.DUAL_WIELD, WeaponCapability.BLOCK, WeaponCapability.HEAVY_ATTACK)));

        register(context, SlashedWeaponTypes.BASIC, new WeaponType(
                SlashedCritConditions.FALLING.get(), 1f, 0f,
                new MoveSpeedModifiers(0.5f, 1f, 0.5f, 0.25f, 0.5f),
                swingEffect(SlashedSwingEffects.BASIC),
                destructionActions(SlashedDestructionActions.BLOCK, SlashedDestructionActions.BLOCK_HEAVY),
                capabilities(WeaponCapability.HEAVY_ATTACK)));

        final WeaponType knife = new WeaponType(
                SlashedCritConditions.PROXIMITY.get(), 0f, 0f,
                MoveSpeedModifiers.NONE,
                effects(SlashedSwingEffects.SMALL_SLASH, SlashedHitEffects.SMALL_CUT),
                DestructionActions.VANILLA.get(),
                capabilities(WeaponCapability.HEAT, WeaponCapability.DUAL_WIELD));
        register(context, SlashedWeaponTypes.KNIFE, knife);
        register(context, SlashedWeaponTypes.DAGGER, knife);

        register(context, SlashedWeaponTypes.HEAVY, new WeaponType(
                SlashedCritConditions.FALLING.get(), 0.75f, 0.75f,
                new MoveSpeedModifiers(0.5f, 1f, 0.25f, 0.1f, 0.25f),
                swingEffect(SlashedSwingEffects.HEAVY),
                destructionActions(SlashedDestructionActions.CRATER, SlashedDestructionActions.CRATER_HEAVY),
                capabilities(WeaponCapability.HEAVY_ATTACK, WeaponCapability.DISABLE_SHIELD)));

        register(context, SlashedWeaponTypes.HEAVY_SWORD, new WeaponType(
                SlashedCritConditions.FALLING.get(), 0.75f, 0.75f,
                new MoveSpeedModifiers(0.5f, 0.1f, 0.25f, 0.1f, 0.25f),
                swingEffect(SlashedSwingEffects.HEAVY),
                destructionActions(SlashedDestructionActions.CRATER, SlashedDestructionActions.CRATER_HEAVY),
                capabilities(WeaponCapability.BLOCK, WeaponCapability.HEAVY_ATTACK, WeaponCapability.DISABLE_SHIELD)));

        register(context, SlashedWeaponTypes.SPEAR, new WeaponType(
                SlashedCritConditions.SPRINTING.get(), 0.75f, 0.75f,
                new MoveSpeedModifiers(0.5f, 1f, 0.25f, 0.1f, 0.25f),
                effects(SlashedSwingEffects.SPEAR, SlashedHitEffects.SPEAR_STAB),
                destructionActions(SlashedDestructionActions.BLOCK, SlashedDestructionActions.BLOCK_HEAVY),
                capabilities(WeaponCapability.HEAVY_ATTACK)));

        register(context, SlashedWeaponTypes.TRIDENT, new WeaponType(
                SlashedCritConditions.SPRINTING.get(), 1f, 0f,
                new MoveSpeedModifiers(0.5f, 1f, 0.5f, 0.25f, 0.5f),
                effects(SlashedSwingEffects.SPEAR, SlashedHitEffects.SPEAR_STAB),
                destructionActions(SlashedDestructionActions.BLOCK, SlashedDestructionActions.BLOCK_HEAVY),
                capabilities(WeaponCapability.HEAVY_ATTACK, WeaponCapability.DUAL_WIELD)));

        register(context, SlashedWeaponTypes.DRILL, new WeaponType(
                SlashedCritConditions.PROXIMITY.get(), 0f, 0f,
                new MoveSpeedModifiers(1f, 1f, 0.8f, 1f, 0.4f),
                effects(SlashedSwingEffects.DRILL, SlashedHitEffects.SMALL_CUT),
                DestructionActions.VANILLA.get(),
                capabilities(WeaponCapability.HEAT)));

        validate();
    }

    private static void register(final BootstrapContext<WeaponType> context,
            final ResourceKey<WeaponType> key, final WeaponType weaponType) {
        context.register(key, weaponType);
        completion.put(key, true);
    }

    private static void validate() {
        boolean success = true;
        String err = "Missing WeaponType data for IDs: [";
        for (final ResourceKey<WeaponType> key : SlashedWeaponTypes.collect()) {
            if (completion.get(key) != true) {
                err += key.location().toString() + ", ";
                success = false;
            }
        }
        if (err.endsWith(", "))
            err = err.substring(0, err.length() - 2);
        err += "]";
        if (!success) {
            throw new NullPointerException(err);
        }
    }

    private static AttackEffects swingEffect(final Supplier<SwingEffect> swing) {
        return new AttackEffects(Optional.of(swing.get()), Optional.empty());
    }

    // private static AttackEffects hitEffect(final Supplier<HitEffect> hit) {
    // return new AttackEffects(Optional.empty(), Optional.of(hit.get()));
    // }

    private static AttackEffects effects(final Supplier<SwingEffect> swing,
            final Supplier<HitEffect> hit) {
        return new AttackEffects(Optional.of(swing.get()), Optional.of(hit.get()));
    }

    private static DestructionActions destructionActions(final Supplier<? extends IDestructionAction> attack,
            final Supplier<? extends IDestructionAction> heavyAttack) {
        return new DestructionActions(attack.get(), heavyAttack.get());
    }

    private static ImmutableSet<WeaponCapability> capabilities(final WeaponCapability... capabilities) {
        return Sets.immutableEnumSet(Set.of(capabilities));
    }
}
