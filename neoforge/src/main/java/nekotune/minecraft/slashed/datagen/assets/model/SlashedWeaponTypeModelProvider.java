package nekotune.minecraft.slashed.datagen.assets.model;

import java.util.HashMap;
import java.util.Optional;

import nekotune.minecraft.slashed.client.content.resources.SlashedArmPoseAnimations;
import nekotune.minecraft.slashed.client.definition.WeaponTypeModelsReloadListener;
import nekotune.minecraft.slashed.client.definition.model.WeaponTypeModel;
import nekotune.minecraft.slashed.client.definition.model.WeaponTypeModel.WeaponPoseAnimations;
import nekotune.minecraft.slashed.client.definition.model.WeaponTypeModel.WeaponPoseAnimations.ChargePoseAnimations;
import nekotune.minecraft.slashed.client.definition.model.WeaponTypeModel.WeaponPoseAnimations.SwingPoseAnimations;
import nekotune.minecraft.slashed.client.definition.model.WeaponTypeModel.WeaponPoseAnimations.SwingPoseAnimations.SwingPoseAnimationSet;
import nekotune.minecraft.slashed.client.definition.model.animation.ChargePoseAnimation;
import nekotune.minecraft.slashed.client.definition.model.animation.SwingPoseAnimation;
import nekotune.minecraft.slashed.client.definition.model.animation.SwingPoseAnimation.RecoveryAnimationType;
import nekotune.minecraft.slashed.common.Slashed;
import nekotune.minecraft.slashed.common.core.content.data.SlashedWeaponTypes;
import nekotune.minecraft.slashed.common.core.definition.WeaponType;
import nekotune.minecraft.slashed.datagen.IDataGenerator;
import net.minecraft.SharedConstants;
import net.minecraft.data.PackOutput;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.PackType;
import net.neoforged.neoforge.common.data.JsonCodecProvider;

public final class SlashedWeaponTypeModelProvider extends JsonCodecProvider<WeaponTypeModel> {

    private final HashMap<ResourceKey<WeaponType>, Boolean> completion = new HashMap<>();

    public SlashedWeaponTypeModelProvider(final IDataGenerator generator) {
        super(generator.packOutput(), PackOutput.Target.RESOURCE_PACK,
                WeaponTypeModelsReloadListener.ID.getPath(), PackType.CLIENT_RESOURCES,
                WeaponTypeModel.CODEC, generator.lookupProvider(),
                Slashed.MOD_ID, generator.existingFileHelper());
    }

    @Override
    protected void gather() {
        final Optional<Float> fixed = Optional.of(6f / (float) SharedConstants.TICKS_PER_SECOND);
        final Optional<Float> scaled = Optional.empty();

        final SwingPoseAnimations swing$whack = swings(
                set(SlashedArmPoseAnimations.ATTACK_WHACK, fixed, RecoveryAnimationType.RAISE),
                set(SlashedArmPoseAnimations.DIG_WHACK, fixed, RecoveryAnimationType.RAISE));
        final SwingPoseAnimations swing$slash = swings(
                set(SlashedArmPoseAnimations.ATTACK_SLASH, fixed, RecoveryAnimationType.RAISE),
                set(SlashedArmPoseAnimations.DIG_SLASH, fixed, RecoveryAnimationType.RAISE));
        final SwingPoseAnimations swing$slashSpam = swings(
                set(SlashedArmPoseAnimations.ATTACK_SLASH_SPAM, fixed, RecoveryAnimationType.RAISE),
                set(SlashedArmPoseAnimations.DIG_SLASH_SPAM, fixed, RecoveryAnimationType.RAISE));
        final SwingPoseAnimations swing$heavy = swings(
                set(SlashedArmPoseAnimations.ATTACK_WHACK, scaled, RecoveryAnimationType.NONE),
                set(SlashedArmPoseAnimations.DIG_WHACK, scaled, RecoveryAnimationType.NONE));
        final SwingPoseAnimations swing$thrust = swings(
                set(SlashedArmPoseAnimations.ATTACK_THRUST,
                        SlashedArmPoseAnimations.ATTACK_THRUST_CHARGE,
                        scaled, RecoveryAnimationType.NONE));
        final SwingPoseAnimations swing$thrustCharge = swings(
                set(SlashedArmPoseAnimations.ATTACK_THRUST_CHARGE, scaled, RecoveryAnimationType.NONE),
                set(SlashedArmPoseAnimations.DIG_THRUST_CHARGE, scaled, RecoveryAnimationType.NONE));
        final SwingPoseAnimations swing$scoop = swings(
                set(SlashedArmPoseAnimations.ATTACK_WHACK, fixed, RecoveryAnimationType.RAISE),
                set(SlashedArmPoseAnimations.DIG_SCOOP, fixed, RecoveryAnimationType.LOWER));
        final SwingPoseAnimations swing$chop = swings(
                set(SlashedArmPoseAnimations.ATTACK_WHACK, fixed, RecoveryAnimationType.RAISE),
                set(SlashedArmPoseAnimations.DIG_CHOP, fixed, RecoveryAnimationType.RAISE));

        final ChargePoseAnimations charge$whack = charge(
                SlashedArmPoseAnimations.CHARGE_WHACK, SlashedArmPoseAnimations.CHARGE_WHACK_HEAVY);
        final ChargePoseAnimations charge$thrust = charge(
                SlashedArmPoseAnimations.CHARGE_THRUST, SlashedArmPoseAnimations.CHARGE_THRUST_HEAVY);

        add(SlashedWeaponTypes.BASIC, swing$whack, charge$whack);
        add(SlashedWeaponTypes.DRILL, swing$whack, charge$whack);
        add(SlashedWeaponTypes.SWORD, swing$slash, charge$whack);
        add(SlashedWeaponTypes.KNIFE, swing$slashSpam, charge$whack);
        add(SlashedWeaponTypes.DAGGER, swing$slashSpam, charge$whack);
        add(SlashedWeaponTypes.HEAVY, swing$heavy, charge$whack);
        add(SlashedWeaponTypes.HEAVY_SWORD, swing$heavy, charge$whack);
        add(SlashedWeaponTypes.SPEAR, swing$thrustCharge, charge$thrust);
        add(SlashedWeaponTypes.TRIDENT, swing$thrust, charge$thrust);
        add(SlashedWeaponTypes.SHOVEL, swing$scoop, charge$whack);
        add(SlashedWeaponTypes.AXE, swing$chop, charge$whack);
        validate();
    }

    private void add(final ResourceKey<WeaponType> key, final SwingPoseAnimations swing,
            final ChargePoseAnimations charge) {
        this.unconditional(key.location(),
                new WeaponTypeModel(new WeaponPoseAnimations(swing, charge)));
        this.completion.put(key, true);
    }

    private void validate() {
        boolean success = true;
        String err = "Undefined WeaponTypeModel for IDs: [";
        for (final ResourceKey<WeaponType> key : SlashedWeaponTypes.collect()) {
            if (this.completion.get(key) != true) {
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
    
    private static SwingPoseAnimations swings(final SwingPoseAnimationSet set) {
        return swings(set, set);
    }

    private static SwingPoseAnimations swings(final SwingPoseAnimationSet attack,
            final SwingPoseAnimationSet dig) {
        return new SwingPoseAnimations(attack, dig);
    }

    private static SwingPoseAnimationSet set(final ResourceLocation id,
            final Optional<Float> length, final RecoveryAnimationType recoveryType) {
        final SwingPoseAnimation swing = new SwingPoseAnimation(id, length, recoveryType);
        return new SwingPoseAnimationSet(swing, swing);
    }

    private static SwingPoseAnimationSet set(final ResourceLocation id,
            final ResourceLocation idHeavy, final Optional<Float> length,
            final RecoveryAnimationType recoveryType) {
        final SwingPoseAnimation swing = new SwingPoseAnimation(id, length, recoveryType);
        final SwingPoseAnimation swingHeavy = new SwingPoseAnimation(idHeavy, length, recoveryType);
        return new SwingPoseAnimationSet(swing, swingHeavy);
    }

    private static ChargePoseAnimations charge(final ResourceLocation swing,
            final ResourceLocation heavy) {
        return new ChargePoseAnimations(new ChargePoseAnimation(swing), new ChargePoseAnimation(heavy));
    }
}
