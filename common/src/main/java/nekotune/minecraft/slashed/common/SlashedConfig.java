package nekotune.minecraft.slashed.common;

import net.neoforged.neoforge.common.ModConfigSpec;

public class SlashedConfig {

    /** Registered as {@code ModConfig.Type.COMMON} */
    public static final ModConfigSpec SPEC;

    /** Whether or not weapon types should be procedurally assigned. */
    public static final ModConfigSpec.BooleanValue PROCEDURAL_WEAPON_TYPES;

    /** The speed threshold (upper-bound) for weapons to be two-handed. */
    public static final ModConfigSpec.ConfigValue<Double> TWO_HANDED_SPEED;

    /** Whether or not non-weapons should be able to critically hit. */
    public static final ModConfigSpec.BooleanValue ONLY_WEAPONS_CRIT;

    /**
     * The amount of "heat" you gain with each successful hit (damage % for
     * weapons with no attack cooldown)
     */
    public static final ModConfigSpec.ConfigValue<Double> HEAT_PER_HIT;

    /**
     * The rate per second at which your "heat" drains (damage/knockback % for
     * weapons with the heat capability)
     */
    public static final ModConfigSpec.ConfigValue<Double> HEAT_DRAIN;

    /** The % of damage weapons with the heat capability deal when at full heat. */
    public static final ModConfigSpec.ConfigValue<Double> HEAT_DAMAGE_SCALE;

    /** The % of knockback weapons with the heat capability deal when at full heat. */
    public static final ModConfigSpec.ConfigValue<Double> HEAT_KNOCKBACK_SCALE;

    /** Whether heat should reset when you take damage. */
    public static final ModConfigSpec.BooleanValue HEAT_RESETS_ON_HURT;

    /**
     * The number of seconds after attacking that durability loss from attacks
     * should be disabled.
     */
    public static final ModConfigSpec.ConfigValue<Double> COMBAT_WEAR_COOLDOWN;

    /** Whether you should be able to attack during your attack cooldown. */
    public static final ModConfigSpec.BooleanValue CAN_ATTACK_ON_COOLDOWN;

    /** Whether sounds should play when swinging weapons */
    public static final ModConfigSpec.BooleanValue SWING_SOUNDS;

    /** Whether swinging weapons should play a particle animation */
    public static final ModConfigSpec.BooleanValue SWING_PARTICLES;

    /** Whether sounds should play when hitting enemies with weapons */
    public static final ModConfigSpec.BooleanValue HIT_SOUNDS;

    /** Whether hitting enemies with weapons should spawn particles */
    public static final ModConfigSpec.BooleanValue HIT_PARTICLES;

    /** Whether the offhand should be prioritized over blocking with weapons */
    public static final ModConfigSpec.BooleanValue WEAPON_BLOCK_PRIORITIZE_OFFHAND;

    /** Whether you should be able to block explosions with weapons */
    public static final ModConfigSpec.BooleanValue WEAPONS_BLOCK_EXPLOSIONS;

    /** How long you should be able to hold down block with a weapon */
    public static final ModConfigSpec.ConfigValue<Double> WEAPON_BLOCK_TIMER;

    /** How long you should be able to hold down block with a shield */
    public static final ModConfigSpec.ConfigValue<Double> SHIELD_BLOCK_TIMER;

    /** The cooldown placed on your item, in seconds, after a weak block */
    public static final ModConfigSpec.ConfigValue<Double> BLOCK_COOLDOWN_WEAK;

    /** The cooldown placed on your item, in seconds, when your block is broken */
    public static final ModConfigSpec.ConfigValue<Double> BLOCK_COOLDOWN_BROKEN;

    /** Whether axes should disable blocking, or only HEAVY-type weapons */
    public static final ModConfigSpec.BooleanValue AXES_DISABLE_BLOCKING;

    /** Whether items which deal upwards knockback (shovels) should "scoop" */
    public static final ModConfigSpec.BooleanValue TOGGLE_SCOOP_ANIMATION;

    /** Whether heavy attacks always disable block */
    public static final ModConfigSpec.BooleanValue HEAVY_ATTACKS_DISABLE_BLOCK;

    /** How much knockback scales with the charge of a heavy attack */
    public static final ModConfigSpec.ConfigValue<Double> HEAVY_KNOCKBACK_SCALE;

    /** Whether you can sprint while charging attacks */
    public static final ModConfigSpec.BooleanValue CAN_SPRINT_DURING_CHARGE;

    /** How much the player's FOV should change while charging attacks */
    public static final ModConfigSpec.ConfigValue<Double> ATTACK_CHARGE_FOV_STRENGTH;

    /** Whether sounds are played when charging up attacks */
    public static final ModConfigSpec.BooleanValue ATTACK_CHARGE_SOUNDS;

    /** Whether attacks can start charging while the item is still equipping. */
    public static final ModConfigSpec.BooleanValue CAN_CHARGE_DURING_EQUIP;

    /** Whether to change weakness to be a percentage modifier */
    public static final ModConfigSpec.BooleanValue WEAKNESS_OVERHAUL;

    /** Whether to change strength to be a percentage modifier */
    public static final ModConfigSpec.BooleanValue STRENGTH_OVERHAUL;

    /** Leniency (in ticks) on the server for time-sensitive logic */
    public static final ModConfigSpec.ConfigValue<Double> NETWORK_LENIENCY;

    static {
        final ModConfigSpec.Builder builder = new ModConfigSpec.Builder();

        PROCEDURAL_WEAPON_TYPES = toggle(builder, "procedural_weapon_types",
                true);

        TWO_HANDED_SPEED = inRangeContinuous(builder, "two_handed_speed",
                1D, 0D, 4D);

        ONLY_WEAPONS_CRIT = toggle(builder, "only_weapons_crit",
                true);

        HEAT_PER_HIT = inRangeContinuous(builder, "heat_per_hit",
                0.15D, 0D, 1D);

        HEAT_DRAIN = inRangeContinuous(builder, "heat_drain",
                0.5D, Float.MIN_VALUE, Float.MAX_VALUE);

        HEAT_DAMAGE_SCALE = inRangeContinuous(builder, "heat_damage_scale",
                2D, 1D, Double.MAX_VALUE);

        HEAT_KNOCKBACK_SCALE = inRangeContinuous(builder, "heat_knockback_scale",
                2D, 1D, Double.MAX_VALUE);

        HEAT_RESETS_ON_HURT = toggle(builder, "heat_resets_on_hurt",
                true);

        COMBAT_WEAR_COOLDOWN = inRangeContinuous(builder, "combat_wear_cooldown",
                0.5D, 0D, Float.MAX_VALUE);

        CAN_ATTACK_ON_COOLDOWN = toggle(builder, "can_attack_on_cooldown",
                false);

        SWING_SOUNDS = toggle(builder, "swing_sounds",
                true);

        SWING_PARTICLES = toggle(builder, "swing_particles",
                true);

        HIT_SOUNDS = toggle(builder, "hit_sounds",
                true);

        HIT_PARTICLES = toggle(builder, "hit_particles",
                true);

        WEAPON_BLOCK_PRIORITIZE_OFFHAND = toggle(builder, "weapon_block_prioritize_offhand",
                true);

        WEAPONS_BLOCK_EXPLOSIONS = toggle(builder, "weapons_block_explosions",
                false);

        WEAPON_BLOCK_TIMER = inRangeContinuous(builder, "weapon_block_timer",
                0.5D, 0D, Float.MAX_VALUE);

        SHIELD_BLOCK_TIMER = inRangeContinuous(builder, "shield_block_timer",
                0D, 0D, Float.MAX_VALUE);

        BLOCK_COOLDOWN_WEAK = inRangeContinuous(builder, "block_cooldown_weak",
                2D, 0D, Float.MAX_VALUE);

        BLOCK_COOLDOWN_BROKEN = inRangeContinuous(builder, "block_cooldown_broken",
                5D, 0D, Float.MAX_VALUE);

        AXES_DISABLE_BLOCKING = toggle(builder, "axes_disable_blocking",
                true);

        TOGGLE_SCOOP_ANIMATION = toggle(builder, "toggle_scoop_animation",
                true);

        HEAVY_ATTACKS_DISABLE_BLOCK = toggle(builder, "heavy_attacks_disable_block",
                true);

        HEAVY_KNOCKBACK_SCALE = inRangeContinuous(builder, "heavy_knockback_scale",
                2D, 1D, Float.MAX_VALUE);

        CAN_SPRINT_DURING_CHARGE = toggle(builder, "heavy_charge_sprint",
                true);

        ATTACK_CHARGE_FOV_STRENGTH = inRangeContinuous(builder, "heavy_charge_fov_strength",
                0.15D, 0D, 1D);

        ATTACK_CHARGE_SOUNDS = toggle(builder, "heavy_charge_sounds",
                true);

        CAN_CHARGE_DURING_EQUIP = toggle(builder, "charge_during_equip",
                false);

        WEAKNESS_OVERHAUL = toggle(builder, "weakness_overhaul",
                true);

        STRENGTH_OVERHAUL = toggle(builder, "strength_overhaul",
                true);

        NETWORK_LENIENCY = inRangeContinuous(builder, "network_leniency",
                2D, 0D, 20D);

        SPEC = builder.build();
    }

    private static ModConfigSpec.BooleanValue toggle(final ModConfigSpec.Builder builder,
            final String key, final boolean defaultValue) {
        return builder.translation(translation(key))
                .define(key, defaultValue);
    }

    private static ModConfigSpec.ConfigValue<Double> inRangeContinuous(final ModConfigSpec.Builder builder,
            final String key, final double defaultValue, final double minValue,
            final double maxValue) {
        return builder.translation(translation(key))
                .defineInRange(key, defaultValue, minValue, maxValue);
    }

    // private static ModConfigSpec.ConfigValue<Integer> inRangeDiscrete(final
    // ModConfigSpec.Builder builder,
    // final String key, final int defaultValue, final int minValue,
    // final int maxValue) {
    // return builder.translation(translation(key))
    // .defineInRange(key, defaultValue, minValue, maxValue);
    // }

    private static String translation(final String key) {
        return "config.slashed." + key;
    }
}
