package nekotune.minecraft.slashed.datagen.assets.lang;

import nekotune.minecraft.slashed.datagen.IDataGenerator;
import nekotune.minecraft.slashed.datagen.assets.lang.SlashedLanguageProvider.Translations.Config.ConfigTranslation;

public final class SlashedLanguageProvider$en_us extends SlashedLanguageProvider {

    public SlashedLanguageProvider$en_us(final IDataGenerator generator) {
        super(generator, "en_us");
    }

    @Override
    protected Translations translations() {
        return new Translations(this.items(), this.subtitles(), this.config());
    }

    private Translations.Items items() {
        return new Translations.Items(
                "Dagger",
                "Black Shard",
                "Drill",
                "Chainsaw");
    }

    private Translations.Subtitles subtitles() {
        return new Translations.Subtitles(
                /* small_slash */ "Small Weapon Slashes",
                /* spear_thrust */ "Spear Thrusts",
                /* spear_stab */ "Spear Hits",
                /* slash */ "Weapon Slashes",
                /* small_cut */ "Small Weapon Cuts",
                /* cut */ "Weapon Cuts",
                /* basic_swing */ "Weapon Swings",
                /* heavy_swing */ "Heavy Weapon Swings",
                /* blade_block */ "Weapon Blocks",
                /* heavy_charge_swing */ "Attack Charges",
                /* heavy_charge_crit */ "Attack Overcharges");
    }

    private Translations.Config config() {
        return new Translations.Config(
                "Slashed Configuration",
                /* common_section */ "Common Settings",
                /* common_section_title */ "Slashed Common Settings",
                /* procedural_weapon_types */ new ConfigTranslation(
                        "Procedural Weapon Types",
                        "Whether items should be procedurally given weapon types. Set to false to only assign weapon types manually through datapacks."),
                /* two_handed_speed */ new ConfigTranslation(
                        "Two-Handed Attack Speed",
                        "All weapons at or below this attack speed are procedurally assigned to be two-handed. Set to 0 if you'd prefer for only manually tagged items to be two-handed. Set to 4 if you want all items to be two-handed."),
                /* only_weapons_crit */ new ConfigTranslation(
                        "Only Weapons Can Crit",
                        "Whether critical hits should be limited to weapons. If set to false, items without a weapon type can critically hit under the same conditions as in vanilla."),
                /* heat_per_hit */ new ConfigTranslation(
                        "Heat Gained Per Hit",
                        "The amount of heat (multiplier to damage/knockback dealt with weapons with the heat capability) that is gained with each successful hit from a weapon with the heat capability. Set to 0 to globally disable the heat system."),
                /* heat_drain */ new ConfigTranslation(
                        "Heat Loss Per Second",
                        "The amount of heat (multiplier to damage/knockback dealt with weapons with the heat capability) that is lost passively each second."),
                /* heat_damage_scale */ new ConfigTranslation(
                        "Heat Damage Scaling",
                        "The maximum % of damage dealt with a hit from a weapon with the heat capability depending on your heat level. At 2.0, weapons will do 200% damage at 100% heat."),
                /* heat_knockback_scale */ new ConfigTranslation(
                        "Heat Knockback Scaling",
                        "The maximum % of knockback dealt with a hit from a weapon with the heat capability depending on your heat level. At 2.0, weapons will do 200% knockback at 100% heat."),
                /* heat_resets_on_hurt */ new ConfigTranslation(
                        "Heat Resets After Taking Damage",
                        "Should heat (% of total damage dealt with spam-type weapons) reset when you take damage."),
                /* combat_wear_cooldown */ new ConfigTranslation(
                        "Durability Loss Cooldown",
                        "The number of seconds after attacking for which durability loss from attacks should be disabled. Helps keep spam-type weapons from melting apart."),
                /* can_attack_on_cooldown */ new ConfigTranslation(
                        "Can Attack During Cooldown",
                        "Whether you can attack during your attack cooldown. In vanilla, this is true."),
                /* swing_sounds */ new ConfigTranslation(
                        "Swing Sounds Enabled",
                        "Whether sounds should play when swinging weapons."),
                /* swing_particles */ new ConfigTranslation(
                        "Swing Particles Enabled",
                        "Whether swinging weapons should spawn particles."),
                /* hit_sounds */ new ConfigTranslation(
                        "Hit Sounds Enabled",
                        "Whether sounds should play when hitting enemies with weapons."),
                /* hit_particles */ new ConfigTranslation(
                        "Hit Particles Enabled",
                        "Whether hitting enemies with weapons should spawn particles."),
                /* weapon_block_prioritize_offhand */ new ConfigTranslation(
                        "Weapon Blocking Prioritizes Offhand",
                        "Whether to prioritize using the item held in your offhand over blocking with a weapon."),
                /* weapons_block_explosions */ new ConfigTranslation(
                        "Weapon Block Explosions",
                        "Whether blocking with weapons blocks explosions."),
                /* weapon_block_timer */ new ConfigTranslation(
                        "Weapon Block Duration",
                        "How many seconds you can hold block with weapons before your block becomes \"weak\". Set to 0 for no limit."),
                /* shield_block_timer */ new ConfigTranslation(
                        "Shield Block Duration",
                        "How many seconds you can hold block with shields before your block becomes \"weak\". Set to 0 for no limit."),
                /* block_cooldown_weak */ new ConfigTranslation(
                        "Block Cooldown (Weak)",
                        "How long of a cooldown, in seconds, should be applied to items after a \"weak\" block."),
                /* block_cooldown_broken */ new ConfigTranslation(
                        "Block Cooldown (Broken)",
                        "How long of a cooldown, in seconds, should be applied when your block is broken (eg. when your shield is hit by an axe). In vanilla, this is 5 seconds."),
                /* axes_disable_blocking */ new ConfigTranslation(
                        "Strong Axes",
                        "Whether axes should be able to break past shields/blades. If set to false, only charged attacks can break past shields/blades."),
                /* toggle_scoop_animation */ new ConfigTranslation(
                        "Shovels Scoop",
                        "Should weapons which deal upwards knockback (shovels) have a \"scoop\" swinging animation."),
                /* heavy_attacks_disable_block */ new ConfigTranslation(
                        "Heavy Attacks Always Disable Block",
                        "Whether heavy attacks should always break past shields/blades."),
                /* heavy_knockback_scale */ new ConfigTranslation(
                        "Heavy Attack Knockback Scaling",
                        "How much should knockback scale with the charge of a heavy weapon swing. 1 is no scaling, 2 is doubled knockback at maximum charge."),
                /* heavy_charge_sprint */ new ConfigTranslation(
                        "Can Sprint While Charging Attacks",
                        "Whether you can sprint while charging an attack."),
                /* heavy_charge_fov_strength */ new ConfigTranslation(
                        "Attack Charging FOV Modifier",
                        "How much your FOV should zoom in while charging an attack. 0 = no zoom, 1 = full zoom."),
                /* heavy_charge_sounds */ new ConfigTranslation(
                        "Attack Charging Sound Cues Enabled",
                        "Whether sounds should play when different stages of charge are reached while charging an attack."),
                /* charge_during_equip */ new ConfigTranslation(
                        "Can Charge Attacks While Equipping",
                        "Should the player be able to start charging attacks while their weapon is still equipping. If true, you can immediately begin charging as soon as you begin holding the item."),
                /* weakness_overhaul */ new ConfigTranslation(
                        "Weakness Overhaul",
                        "Whether the Weakness effect should reduce attack damage by a compounding percentage instead of by a flat amount. Ensures Weakness is applied to all weapon types fairly."),
                /* strength_overhaul */ new ConfigTranslation(
                        "Strength Overhaul",
                        "Whether the Strength effect should increase attack damage by a percentage instead of by a flat amount. Ensures Strength is applied to all weapon types fairly."),
                /* network_leniency */ new ConfigTranslation(
                        "Network Leniency",
                        "How much leniency, in ticks, the server should give for all time-sensitive checks. Only change this if you know what you are doing."));
    }
}
