package nekotune.minecraft.slashed.datagen.assets.lang;

import java.util.function.Supplier;

import nekotune.minecraft.slashed.common.Slashed;
import nekotune.minecraft.slashed.common.SlashedConfig;
import nekotune.minecraft.slashed.common.core.content.registry.SlashedItems;
import nekotune.minecraft.slashed.common.core.content.registry.SlashedSoundEvents;
import nekotune.minecraft.slashed.datagen.IDataGenerator;
import net.minecraft.sounds.SoundEvent;
import net.neoforged.neoforge.common.ModConfigSpec;
import net.neoforged.neoforge.common.data.LanguageProvider;

public abstract sealed class SlashedLanguageProvider
        extends LanguageProvider
        permits SlashedLanguageProvider$en_us {

    public SlashedLanguageProvider(final IDataGenerator generator, final String locale) {
        super(generator.packOutput(), Slashed.MOD_ID, locale);
    }

    protected abstract Translations translations();

    @Override
    protected final void addTranslations() {
        final Translations translations = this.translations();

        // Items
        addItem(SlashedItems.DAGGER, translations.items.dagger);
        addItem(SlashedItems.BLACK_SHARD, translations.items.black_shard);
        addItem(SlashedItems.DRILL, translations.items.drill);
        addItem(SlashedItems.CHAINSAW, translations.items.chainsaw);

        // Subtitles
        addSubtitle(SlashedSoundEvents.SMALL_SLASH, translations.subtitles.small_slash);
        addSubtitle(SlashedSoundEvents.SPEAR_THRUST, translations.subtitles.spear_thrust);
        addSubtitle(SlashedSoundEvents.SPEAR_STAB, translations.subtitles.spear_stab);
        addSubtitle(SlashedSoundEvents.SLASH, translations.subtitles.slash);
        addSubtitle(SlashedSoundEvents.SMALL_CUT, translations.subtitles.small_cut);
        addSubtitle(SlashedSoundEvents.CUT, translations.subtitles.cut);
        addSubtitle(SlashedSoundEvents.BASIC_SWING, translations.subtitles.basic_swing);
        addSubtitle(SlashedSoundEvents.HEAVY_SWING, translations.subtitles.heavy_swing);
        addSubtitle(SlashedSoundEvents.BLADE_BLOCK, translations.subtitles.blade_block);
        addSubtitle(SlashedSoundEvents.HEAVY_CHARGE_SWING, translations.subtitles.heavy_charge_swing);
        addSubtitle(SlashedSoundEvents.HEAVY_CHARGE_CRIT, translations.subtitles.heavy_charge_crit);

        // Config
        add(Slashed.MOD_ID + ".configuration.title", translations.config.title);
        final String commonSection = Slashed.MOD_ID + ".configuration.section." + Slashed.MOD_ID + ".common.toml";
        add(commonSection, translations.config.common_section);
        add(commonSection + ".title", translations.config.common_section_title);
        addConfig(SlashedConfig.PROCEDURAL_WEAPON_TYPES, translations.config.procedural_weapon_types);
        addConfig(SlashedConfig.TWO_HANDED_SPEED, translations.config.two_handed_speed);
        addConfig(SlashedConfig.ONLY_WEAPONS_CRIT, translations.config.only_weapons_crit);
        addConfig(SlashedConfig.HEAT_PER_HIT, translations.config.heat_per_hit);
        addConfig(SlashedConfig.HEAT_DRAIN, translations.config.heat_drain);
        addConfig(SlashedConfig.HEAT_DAMAGE_SCALE, translations.config.heat_damage_scale);
        addConfig(SlashedConfig.HEAT_RESETS_ON_HURT, translations.config.heat_resets_on_hurt);
        addConfig(SlashedConfig.COMBAT_WEAR_COOLDOWN, translations.config.combat_wear_cooldown);
        addConfig(SlashedConfig.CAN_ATTACK_ON_COOLDOWN, translations.config.can_attack_on_cooldown);
        addConfig(SlashedConfig.SWING_SOUNDS, translations.config.swing_sounds);
        addConfig(SlashedConfig.SWING_PARTICLES, translations.config.swing_particles);
        addConfig(SlashedConfig.HIT_SOUNDS, translations.config.hit_sounds);
        addConfig(SlashedConfig.HIT_PARTICLES, translations.config.hit_particles);
        addConfig(SlashedConfig.WEAPON_BLOCK_PRIORITIZE_OFFHAND, translations.config.weapon_block_prioritize_offhand);
        addConfig(SlashedConfig.WEAPONS_BLOCK_EXPLOSIONS, translations.config.weapons_block_explosions);
        addConfig(SlashedConfig.WEAPON_BLOCK_TIMER, translations.config.weapon_block_timer);
        addConfig(SlashedConfig.SHIELD_BLOCK_TIMER, translations.config.shield_block_timer);
        addConfig(SlashedConfig.BLOCK_COOLDOWN_WEAK, translations.config.block_cooldown_weak);
        addConfig(SlashedConfig.BLOCK_COOLDOWN_BROKEN, translations.config.block_cooldown_broken);
        addConfig(SlashedConfig.AXES_DISABLE_BLOCKING, translations.config.axes_disable_blocking);
        addConfig(SlashedConfig.TOGGLE_SCOOP_ANIMATION, translations.config.toggle_scoop_animation);
        addConfig(SlashedConfig.HEAVY_ATTACKS_DISABLE_BLOCK, translations.config.heavy_attacks_disable_block);
        addConfig(SlashedConfig.HEAVY_KNOCKBACK_SCALE, translations.config.heavy_knockback_scale);
        addConfig(SlashedConfig.CAN_SPRINT_DURING_CHARGE, translations.config.heavy_charge_sprint);
        addConfig(SlashedConfig.ATTACK_CHARGE_FOV_STRENGTH, translations.config.heavy_charge_fov_strength);
        addConfig(SlashedConfig.ATTACK_CHARGE_SOUNDS, translations.config.heavy_charge_sounds);
        addConfig(SlashedConfig.CAN_CHARGE_DURING_EQUIP, translations.config.charge_during_equip);
        addConfig(SlashedConfig.WEAKNESS_OVERHAUL, translations.config.weakness_overhaul);
        addConfig(SlashedConfig.STRENGTH_OVERHAUL, translations.config.strength_overhaul);
        addConfig(SlashedConfig.NETWORK_LENIENCY, translations.config.network_leniency);
    }

    private void addSubtitle(final Supplier<SoundEvent> sound, final String text) {
        final String key = "subtitles." + sound.get().getLocation().toLanguageKey();
        add(key, text);
    }

    private void addConfig(final ModConfigSpec.ConfigValue<?> value,
            final Translations.Config.ConfigTranslation translation) {
        final String key = "config." + Slashed.MOD_ID + "." + String.join(".", value.getPath());
        add(key, translation.title);
        add(key + ".tooltip", translation.tooltip);
    }

    protected static record Translations(
            Translations.Items items,
            Translations.Subtitles subtitles,
            Translations.Config config) {

        public static record Items(
                String dagger,
                String black_shard,
                String drill,
                String chainsaw) {
        }

        public static record Subtitles(
                String small_slash,
                String spear_thrust,
                String spear_stab,
                String slash,
                String small_cut,
                String cut,
                String basic_swing,
                String heavy_swing,
                String blade_block,
                String heavy_charge_swing,
                String heavy_charge_crit) {
        }

        public static record Config(
                String title,
                String common_section,
                String common_section_title,
                ConfigTranslation procedural_weapon_types,
                ConfigTranslation two_handed_speed,
                ConfigTranslation only_weapons_crit,
                ConfigTranslation heat_per_hit,
                ConfigTranslation heat_drain,
                ConfigTranslation heat_damage_scale,
                ConfigTranslation heat_knockback_scale,
                ConfigTranslation heat_resets_on_hurt,
                ConfigTranslation combat_wear_cooldown,
                ConfigTranslation can_attack_on_cooldown,
                ConfigTranslation swing_sounds,
                ConfigTranslation swing_particles,
                ConfigTranslation hit_sounds,
                ConfigTranslation hit_particles,
                ConfigTranslation weapon_block_prioritize_offhand,
                ConfigTranslation weapons_block_explosions,
                ConfigTranslation weapon_block_timer,
                ConfigTranslation shield_block_timer,
                ConfigTranslation block_cooldown_weak,
                ConfigTranslation block_cooldown_broken,
                ConfigTranslation axes_disable_blocking,
                ConfigTranslation toggle_scoop_animation,
                ConfigTranslation heavy_attacks_disable_block,
                ConfigTranslation heavy_knockback_scale,
                ConfigTranslation heavy_charge_sprint,
                ConfigTranslation heavy_charge_fov_strength,
                ConfigTranslation heavy_charge_sounds,
                ConfigTranslation charge_during_equip,
                ConfigTranslation weakness_overhaul,
                ConfigTranslation strength_overhaul,
                ConfigTranslation network_leniency
        ) {

            public static record ConfigTranslation(
                    String title,
                    String tooltip
            ) {}
        }
    }
}
