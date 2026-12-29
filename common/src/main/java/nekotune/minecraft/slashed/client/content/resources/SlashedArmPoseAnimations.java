package nekotune.minecraft.slashed.client.content.resources;

import java.util.HashSet;
import java.util.Set;

import nekotune.minecraft.slashed.client.definition.model.animation.ArmPoseAnimation;
import nekotune.minecraft.slashed.common.Slashed;
import net.minecraft.resources.ResourceLocation;

/**
 * Built-in {@link ArmPoseAnimation} types used by the mod's built-in weapon
 * types.
 */
public final class SlashedArmPoseAnimations {

    private static final HashSet<ResourceLocation> SET = new HashSet<>();

    public static Set<ResourceLocation> collect() {
        return Set.copyOf(SET);
    }

    public static final ResourceLocation ATTACK_WHACK = defineAttack("whack", false);
    public static final ResourceLocation ATTACK_SLASH = defineAttack("slash", false);
    public static final ResourceLocation ATTACK_SLASH_SPAM = defineAttack("slash_spam", false);
    public static final ResourceLocation ATTACK_THRUST = defineAttack("thrust", false);
    public static final ResourceLocation ATTACK_THRUST_CHARGE = defineAttack("thrust_charge", false);

    public static final ResourceLocation DIG_WHACK = defineDig("whack", false);
    public static final ResourceLocation DIG_SLASH = defineDig("slash", false);
    public static final ResourceLocation DIG_SLASH_SPAM = defineDig("slash_spam", false);
    public static final ResourceLocation DIG_THRUST = defineDig("thrust", false);
    public static final ResourceLocation DIG_THRUST_CHARGE = defineDig("thrust_charge", false);
    public static final ResourceLocation DIG_SCOOP = defineDig("scoop", false);
    // public static final ResourceLocation DIG_CHOP = defineDig("chop", false);
    
    public static final ResourceLocation CHARGE_WHACK = defineCharge("whack", false);
    public static final ResourceLocation CHARGE_WHACK_HEAVY = defineCharge("whack", true);
    public static final ResourceLocation CHARGE_THRUST = defineCharge("thrust", false);
    public static final ResourceLocation CHARGE_THRUST_HEAVY = defineCharge("thrust", true);
    // public static final ResourceLocation CHARGE_SLASH = defineCharge("slash", false);
    // public static final ResourceLocation CHARGE_SLASH_HEAVY = defineCharge("slash", true);

    private static ResourceLocation defineAttack(final String path, final boolean isHeavy) {
        return define("swing/attack/" + path + (isHeavy ? "_heavy" : ""));
    }
    
    private static ResourceLocation defineDig(final String path, final boolean isHeavy) {
        return define("swing/dig/" + path + (isHeavy ? "_heavy" : ""));
    }
    
    private static ResourceLocation defineCharge(final String path, final boolean isHeavy) {
        return define("charge/" + path + (isHeavy ? "_heavy" : ""));
    }

    private static ResourceLocation define(final String path) {
        final ResourceLocation location = ResourceLocation.fromNamespaceAndPath(Slashed.MOD_ID, path);
        SET.add(location);
        return location;
    }

    private SlashedArmPoseAnimations() {
    }

    public static record SwingAnimations(ResourceLocation swing, ResourceLocation heavy) {
    }
}
