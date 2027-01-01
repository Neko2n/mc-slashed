package nekotune.minecraft.slashed.datagen.assets.model.animation;

import java.util.HashMap;

import nekotune.minecraft.slashed.client.content.resources.SlashedArmPoseAnimations;
import nekotune.minecraft.slashed.client.definition.ArmPoseAnimationsReloadListener;
import nekotune.minecraft.slashed.client.definition.model.animation.ArmPoseAnimation;
import nekotune.minecraft.slashed.common.Slashed;
import nekotune.minecraft.slashed.datagen.IDataGenerator;
import net.minecraft.data.PackOutput;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.PackType;
import net.neoforged.neoforge.common.data.JsonCodecProvider;

public final class SlashedArmPoseAnimationProvider extends JsonCodecProvider<ArmPoseAnimation> {

    private final HashMap<ResourceLocation, Boolean> completion = new HashMap<>();

    public SlashedArmPoseAnimationProvider(final IDataGenerator generator) {
        super(generator.packOutput(), PackOutput.Target.RESOURCE_PACK,
                ArmPoseAnimationsReloadListener.ID.getPath(), PackType.CLIENT_RESOURCES,
                ArmPoseAnimation.CODEC, generator.lookupProvider(),
                Slashed.MOD_ID, generator.existingFileHelper());
    }

    @Override
    protected void gather() {
        define(SlashedArmPoseAnimations.ATTACK_WHACK, AttackAnimations.WHACK);
        define(SlashedArmPoseAnimations.ATTACK_SLASH, AttackAnimations.SLASH);
        define(SlashedArmPoseAnimations.ATTACK_SLASH_SPAM, AttackAnimations.SLASH_SPAM);
        define(SlashedArmPoseAnimations.ATTACK_THRUST, AttackAnimations.THRUST);
        define(SlashedArmPoseAnimations.ATTACK_THRUST_CHARGE, AttackAnimations.THRUST_CHARGE);

        define(SlashedArmPoseAnimations.DIG_WHACK, AttackAnimations.WHACK);
        define(SlashedArmPoseAnimations.DIG_SLASH, AttackAnimations.SLASH);
        define(SlashedArmPoseAnimations.DIG_SLASH_SPAM, AttackAnimations.SLASH_SPAM);
        define(SlashedArmPoseAnimations.DIG_THRUST, AttackAnimations.THRUST);
        define(SlashedArmPoseAnimations.DIG_THRUST_CHARGE, AttackAnimations.THRUST_CHARGE);
        define(SlashedArmPoseAnimations.DIG_SCOOP, DigAnimations.SCOOP);
        define(SlashedArmPoseAnimations.DIG_CHOP, DigAnimations.CHOP);

        define(SlashedArmPoseAnimations.CHARGE_WHACK, ChargeAnimations.WHACK);
        define(SlashedArmPoseAnimations.CHARGE_WHACK_HEAVY, ChargeAnimations.WHACK_HEAVY);
        define(SlashedArmPoseAnimations.CHARGE_THRUST, ChargeAnimations.THRUST);
        define(SlashedArmPoseAnimations.CHARGE_THRUST_HEAVY, ChargeAnimations.THRUST_HEAVY);
        // TODO CHARGE_SLASH & CHARGE_SLASH_HEAVY

        this.validate();
    }

    private void define(final ResourceLocation location, final ArmPoseAnimation animation) {
        this.unconditional(location, animation);
        this.completion.put(location, true);
    }

    private void validate() {
        boolean success = true;
        String err = "Undefined ArmPoseAnimations for IDs: [";
        for (final ResourceLocation location : SlashedArmPoseAnimations.collect()) {
            if (this.completion.get(location) != true) {
                err += location.toString() + ", ";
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
}
