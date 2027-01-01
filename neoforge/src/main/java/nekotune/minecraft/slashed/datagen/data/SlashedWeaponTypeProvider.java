package nekotune.minecraft.slashed.datagen.data;

import java.util.HashMap;
import java.util.Set;
import com.google.common.collect.ImmutableSet;
import com.google.common.collect.Sets;

import nekotune.minecraft.slashed.common.Slashed;
import nekotune.minecraft.slashed.common.core.content.data.SlashedWeaponTypes;
import nekotune.minecraft.slashed.common.core.content.registry.SlashedDestructionActions;
import nekotune.minecraft.slashed.common.core.content.registry.custom.SlashedCritConditions;
import nekotune.minecraft.slashed.common.core.content.registry.custom.SlashedHitEffects;
import nekotune.minecraft.slashed.common.core.content.registry.custom.SlashedSwingEffects;
import nekotune.minecraft.slashed.common.core.definition.AttackHitbox;
import nekotune.minecraft.slashed.common.core.definition.WeaponAttack;
import nekotune.minecraft.slashed.common.core.definition.WeaponCapability;
import nekotune.minecraft.slashed.common.core.definition.WeaponType;
import nekotune.minecraft.slashed.common.core.definition.WeaponAttack.SweepingCapability;
import nekotune.minecraft.slashed.common.core.definition.WeaponType.AttackEffects;
import nekotune.minecraft.slashed.common.core.definition.WeaponType.MoveSpeedModifiers;
import nekotune.minecraft.slashed.datagen.IDataGenerator;
import net.minecraft.core.RegistrySetBuilder;
import net.minecraft.data.worldgen.BootstrapContext;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.common.data.DatapackBuiltinEntriesProvider;

public final class SlashedWeaponTypeProvider extends DatapackBuiltinEntriesProvider {

    private static final RegistrySetBuilder BUILDER = new RegistrySetBuilder()
            .add(WeaponType.DYNAMIC_REGISTRY_KEY, SlashedWeaponTypeProvider::bootstrap);

    private static final HashMap<ResourceKey<WeaponType>, Boolean> completion = new HashMap<>();

    public SlashedWeaponTypeProvider(final IDataGenerator generator) {
        super(generator.packOutput(), generator.lookupProvider(), BUILDER, Set.of(Slashed.MOD_ID));
    }

    private static void bootstrap(final BootstrapContext<WeaponType> context) {

        final AttackHitbox piercing = new AttackHitbox(Vec3.ZERO, 0.5f, 0.5f, 1f, 0f, false);
        final AttackHitbox reachPiercing = new AttackHitbox(Vec3.ZERO, 0.5f, 0.5f, 1f, 1f, false);
        final AttackHitbox largeSwing = new AttackHitbox(new Vec3(0f, -0.5f, 0f), 1f, 1.25f, 1f, 0f, false);
        final AttackHitbox slash = new AttackHitbox(new Vec3(0f, -0.5f, 0.25f), 1.25f, 0.5f, 1f, -1f, false);

        final SweepingCapability sweepingEdgeI = new SweepingCapability(new Vec3(1D, 0.25D, 1D), 0f, 0.5f);
        final SweepingCapability sweepingEdgeII = new SweepingCapability(new Vec3(1D, 0.25D, 1D), 0f, 0.667f);
        final SweepingCapability largeSweepingEdgeI = new SweepingCapability(new Vec3(1.5D, 0.5D, 1.5D), 0f, 0.5f);
        final SweepingCapability largeSweepingEdgeII = new SweepingCapability(new Vec3(1.5D, 0.5D, 1.5D), 0f, 0.667f);
        final SweepingCapability largeSweepingEdgeIII = new SweepingCapability(new Vec3(1.5D, 0.5D, 1.5D), 0f, 0.75f);
        final SweepingCapability shortSweepingEdgeI = new SweepingCapability(new Vec3(0.5D, 0.2D, 0.5D), -1f, 0.5f);

        register(context, SlashedWeaponTypes.SWORD, new WeaponType(
                SlashedCritConditions.FALLING.get(), 1f,
                new WeaponAttack(
                        /* damage */ 1f,
                        /* charge */ 0f,
                        /* knockback */ new Vec3(0D, 0D, 1D),
                        /* disableShields */ false,
                        /* hitbox */ slash,
                        /* sweeping */ sweepingEdgeI,
                        /* destruction */ SlashedDestructionActions.BLOCK.get()),
                new WeaponAttack(
                        /* damage */ 1.5f,
                        /* charge */ 1.5f,
                        /* knockback */ new Vec3(0D, 0D, 2D),
                        /* disableShields */ true,
                        /* hitbox */ slash,
                        /* sweeping */ sweepingEdgeII,
                        /* destruction */ SlashedDestructionActions.BLOCK_HEAVY.get()),
                new MoveSpeedModifiers(0.5f, 0.5f, 0.5f, 0.25f, 0.5f),
                new AttackEffects(SlashedSwingEffects.SLASH.get(), SlashedHitEffects.CUT.get()),
                capabilities(WeaponCapability.DUAL_WIELD, WeaponCapability.BLOCK)));

        register(context, SlashedWeaponTypes.BASIC, new WeaponType(
                SlashedCritConditions.FALLING.get(), 1f,
                new WeaponAttack(
                        /* damage */ 1f,
                        /* charge */ 0f,
                        /* knockback */ new Vec3(0D, 0D, 1D),
                        /* disableShields */ false,
                        /* hitbox */ null,
                        /* sweeping */ null,
                        /* destruction */ SlashedDestructionActions.BLOCK.get()),
                new WeaponAttack(
                        /* damage */ 1.5f,
                        /* charge */ 1.5f,
                        /* knockback */ new Vec3(0D, 0D, 2D),
                        /* disableShields */ true,
                        /* hitbox */ null,
                        /* sweeping */ sweepingEdgeI,
                        /* destruction */ SlashedDestructionActions.BLOCK_HEAVY.get()),
                new MoveSpeedModifiers(0.5f, 1f, 0.5f, 0.25f, 0.5f),
                new AttackEffects(SlashedSwingEffects.BASIC.get(), null),
                WeaponType.NO_CAPABILITIES));

        final WeaponType knife = new WeaponType(
                SlashedCritConditions.PROXIMITY.get(), 0f,
                new WeaponAttack(
                        /* damage */ 1f,
                        /* charge */ 0f,
                        /* knockback */ new Vec3(0D, 0D, 0.5D),
                        /* disableShields */ false,
                        /* hitbox */ null,
                        /* sweeping */ shortSweepingEdgeI,
                        /* destruction */ SlashedDestructionActions.VANILLA.get()),
                null,
                MoveSpeedModifiers.NONE,
                new AttackEffects(SlashedSwingEffects.SMALL_SLASH.get(), SlashedHitEffects.SMALL_CUT.get()),
                capabilities(WeaponCapability.HEAT, WeaponCapability.DUAL_WIELD));
        register(context, SlashedWeaponTypes.KNIFE, knife);
        register(context, SlashedWeaponTypes.DAGGER, knife);

        register(context, SlashedWeaponTypes.HEAVY, new WeaponType(
                SlashedCritConditions.FALLING.get(), 0.75f,
                new WeaponAttack(
                        /* damage */ 1f,
                        /* charge */ 0.75f,
                        /* knockback */ new Vec3(0D, 0D, 2D),
                        /* disableShields */ true,
                        /* hitbox */ largeSwing,
                        /* sweeping */ largeSweepingEdgeI,
                        /* destruction */ SlashedDestructionActions.CRATER.get()),
                new WeaponAttack(
                        /* damage */ 1.5f,
                        /* charge */ 1.5f,
                        /* knockback */ new Vec3(0D, 0D, 4D),
                        /* disableShields */ true,
                        /* hitbox */ largeSwing,
                        /* sweeping */ largeSweepingEdgeII,
                        /* destruction */ SlashedDestructionActions.CRATER_HEAVY.get()),
                new MoveSpeedModifiers(0.5f, 1f, 0.25f, 0.1f, 0.25f),
                new AttackEffects(SlashedSwingEffects.HEAVY.get(), null),
                capabilities(WeaponCapability.TWO_HANDED)));

        register(context, SlashedWeaponTypes.HEAVY_SWORD, new WeaponType(
                SlashedCritConditions.FALLING.get(), 0.75f,
                new WeaponAttack(
                        /* damage */ 1f,
                        /* charge */ 0.75f,
                        /* knockback */ new Vec3(0D, 0D, 2D),
                        /* disableShields */ true,
                        /* hitbox */ largeSwing,
                        /* sweeping */ largeSweepingEdgeII,
                        /* destruction */ SlashedDestructionActions.CRATER.get()),
                new WeaponAttack(
                        /* damage */ 1.5f,
                        /* charge */ 1.5f,
                        /* knockback */ new Vec3(0D, 0D, 4D),
                        /* disableShields */ true,
                        /* hitbox */ largeSwing,
                        /* sweeping */ largeSweepingEdgeIII,
                        /* destruction */ SlashedDestructionActions.CRATER_HEAVY.get()),
                new MoveSpeedModifiers(0.5f, 0.1f, 0.25f, 0.1f, 0.25f),
                new AttackEffects(SlashedSwingEffects.HEAVY.get(), null),
                capabilities(WeaponCapability.BLOCK, WeaponCapability.TWO_HANDED)));

        register(context, SlashedWeaponTypes.SPEAR, new WeaponType(
                SlashedCritConditions.SPRINTING.get(), 0.75f,
                new WeaponAttack(
                        /* damage */ 1f,
                        /* charge */ 0.75f,
                        /* knockback */ new Vec3(0D, 0D, 2D),
                        /* disableShields */ false,
                        /* hitbox */ piercing,
                        /* sweeping */ null,
                        /* destruction */ SlashedDestructionActions.BLOCK.get()),
                new WeaponAttack(
                        /* damage */ 1.5f,
                        /* charge */ 1.5f,
                        /* knockback */ new Vec3(0D, 0D, 4D),
                        /* disableShields */ true,
                        /* hitbox */ reachPiercing,
                        /* sweeping */ null,
                        /* destruction */ SlashedDestructionActions.BLOCK_HEAVY.get()),
                new MoveSpeedModifiers(0.5f, 1f, 0.25f, 0.1f, 0.25f),
                new AttackEffects(SlashedSwingEffects.SPEAR.get(), SlashedHitEffects.SPEAR_STAB.get()),
                capabilities(WeaponCapability.TWO_HANDED)));

        register(context, SlashedWeaponTypes.TRIDENT, new WeaponType(
                SlashedCritConditions.SPRINTING.get(), 1f,
                new WeaponAttack(
                        /* damage */ 1f,
                        /* charge */ 0f,
                        /* knockback */ new Vec3(0D, 0D, 1D),
                        /* disableShields */ false,
                        /* hitbox */ null,
                        /* sweeping */ null,
                        /* destruction */ SlashedDestructionActions.BLOCK.get()),
                new WeaponAttack(
                        /* damage */ 1.5f,
                        /* charge */ 1.5f,
                        /* knockback */ new Vec3(0D, 0D, 2D),
                        /* disableShields */ true,
                        /* hitbox */ piercing,
                        /* sweeping */ null,
                        /* destruction */ SlashedDestructionActions.BLOCK_HEAVY.get()),
                new MoveSpeedModifiers(0.5f, 1f, 0.5f, 0.25f, 0.5f),
                new AttackEffects(SlashedSwingEffects.SPEAR.get(), SlashedHitEffects.SPEAR_STAB.get()),
                capabilities(WeaponCapability.DUAL_WIELD)));

        register(context, SlashedWeaponTypes.DRILL, new WeaponType(
                SlashedCritConditions.PROXIMITY.get(), 0f,
                new WeaponAttack(
                        /* damage */ 1f,
                        /* charge */ 0.2f,
                        /* knockback */ new Vec3(0D, 0D, 0.5D),
                        /* disableShields */ true,
                        /* hitbox */ null,
                        /* sweeping */ shortSweepingEdgeI,
                        /* destruction */ SlashedDestructionActions.VANILLA.get()),
                null,
                new MoveSpeedModifiers(1f, 1f, 0.8f, 1f, 0.4f),
                new AttackEffects(SlashedSwingEffects.DRILL.get(), SlashedHitEffects.SMALL_CUT.get()),
                capabilities(WeaponCapability.HEAT, WeaponCapability.HOLD_ATTACK)));

        register(context, SlashedWeaponTypes.AXE, new WeaponType(
                SlashedCritConditions.FALLING.get(), 1f,
                new WeaponAttack(
                        /* damage */ 1f,
                        /* charge */ 0f,
                        /* knockback */ new Vec3(0D, 0D, 1D),
                        /* disableShields */ true,
                        /* hitbox */ null,
                        /* sweeping */ null,
                        /* destruction */ SlashedDestructionActions.BLOCK.get()),
                new WeaponAttack(
                        /* damage */ 1.5f,
                        /* charge */ 1.5f,
                        /* knockback */ new Vec3(0D, 0D, 2D),
                        /* disableShields */ true,
                        /* hitbox */ largeSwing,
                        /* sweeping */ sweepingEdgeI,
                        /* destruction */ SlashedDestructionActions.BLOCK_HEAVY.get()),
                new MoveSpeedModifiers(0.5f, 0.5f, 0.4f, 0.2f, 0.4f),
                new AttackEffects(SlashedSwingEffects.SLASH.get(), SlashedHitEffects.CUT.get()),
                capabilities(WeaponCapability.DUAL_WIELD)));

        register(context, SlashedWeaponTypes.SHOVEL, new WeaponType(
                SlashedCritConditions.FALLING.get(), 1f,
                new WeaponAttack(
                        /* damage */ 1f,
                        /* charge */ 0f,
                        /* knockback */ new Vec3(0D, 0D, 1D),
                        /* disableShields */ false,
                        /* hitbox */ null,
                        /* sweeping */ null,
                        /* destruction */ SlashedDestructionActions.BLOCK.get()),
                new WeaponAttack(
                        /* damage */ 1.5f,
                        /* charge */ 1.5f,
                        /* knockback */ new Vec3(0D, 0D, 2D),
                        /* disableShields */ true,
                        /* hitbox */ null,
                        /* sweeping */ sweepingEdgeI,
                        /* destruction */ SlashedDestructionActions.CRATER.get()),
                new MoveSpeedModifiers(0.5f, 0.5f, 0.5f, 0.25f, 0.5f),
                new AttackEffects(SlashedSwingEffects.SLASH.get(), SlashedHitEffects.CUT.get()),
                capabilities(WeaponCapability.DUAL_WIELD)));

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

    private static ImmutableSet<WeaponCapability> capabilities(final WeaponCapability... capabilities) {
        return Sets.immutableEnumSet(Set.of(capabilities));
    }
}
