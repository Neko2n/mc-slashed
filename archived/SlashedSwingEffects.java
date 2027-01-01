package nekotune.minecraft.slashed.common.core.content.registry.custom;

import java.util.function.Supplier;

import nekotune.minecraft.slashed.common.core.definition.effect.Effect;
import nekotune.minecraft.slashed.common.core.definition.effect.SwingEffect;
import nekotune.minecraft.slashed.common.core.definition.particle.SwingParticleOptions;
import nekotune.minecraft.slashed.common.Slashed;
import nekotune.minecraft.platform_api.api.Platform;
import nekotune.minecraft.platform_api.common.core.AbstractRegistryProvider;
import nekotune.minecraft.slashed.common.core.content.registry.SlashedParticleTypes;
import nekotune.minecraft.slashed.common.core.content.registry.SlashedSoundEvents;
import net.minecraft.world.phys.Vec3;

public final class SlashedSwingEffects {

    public static final AbstractRegistryProvider<SwingEffect> SWING_EFFECTS = Platform.get()
            .openRegistry(Slashed.MOD_ID, () -> SlashedRegistries.SWING_EFFECTS);

    public static final Supplier<SwingEffect> BASIC = SWING_EFFECTS.define("basic", () -> new SwingEffect(
            new Effect<>(
                    null,
                    new Effect.Sound(SlashedSoundEvents.BASIC_SWING, 0.25f, 0.8f, 0.1f))));

    public static final Supplier<SwingEffect> SLASH = SWING_EFFECTS.define("slash", () -> new SwingEffect(
            new Effect<>(
                    new Effect.Particle<>(
                            SlashedParticleTypes.SLASH,
                            (options, random) -> new SwingParticleOptions(
                                    options.type(),
                                    options.followEntityId(),
                                    options.flipped(),
                                    options.yaw(),
                                    options.pitch(),
                                    options.roll(),
                                    options.scale(),
                                    options.offset().add(
                                            new Vec3(0f, -0.2f, 0f)))),
                    new Effect.Sound(SlashedSoundEvents.SLASH, 0.25f, 1f, 0.1f))));

    public static final Supplier<SwingEffect> SMALL_SLASH = SWING_EFFECTS.define("small_slash", () -> new SwingEffect(
            new Effect<>(
                    new Effect.Particle<>(
                            SlashedParticleTypes.SMALL_SLASH,
                            (options, random) -> new SwingParticleOptions(
                                    options.type(),
                                    options.followEntityId(),
                                    options.flipped(),
                                    options.yaw(),
                                    options.pitch(),
                                    options.roll() + (float) random.triangle(0D, 10D),
                                    options.scale(),
                                    options.offset().add(
                                            new Vec3(0f, -0.1f, -0.1f)))),
                    new Effect.Sound(SlashedSoundEvents.SMALL_SLASH, 0.25f, 1.4f, 0.1f))));

    public static final Supplier<SwingEffect> SPEAR = SWING_EFFECTS.define("spear", () -> new SwingEffect(
            new Effect<>(
                    new Effect.Particle<>(
                            SlashedParticleTypes.SPEAR_STAB,
                            (options, random) -> {
                                final float f = (options.flipped() ? -1f : 1f);
                                return new SwingParticleOptions(
                                        options.type(),
                                        options.followEntityId(),
                                        options.flipped(),
                                        options.yaw() - 2f * f,
                                        options.pitch() + 8f,
                                        options.roll() - 80f * f,
                                        options.scale(),
                                        options.offset().add(
                                                new Vec3(-0.5f * f, 0.1f, 0.2f)));
                            }),
                    new Effect.Sound(SlashedSoundEvents.SPEAR_THRUST, 1f, 1f, 0.1f))));

    public static final Supplier<SwingEffect> HEAVY = SWING_EFFECTS.define("heavy", () -> new SwingEffect(
            new Effect<>(
                    null,
                    new Effect.Sound(SlashedSoundEvents.HEAVY_SWING, 0.25f, 0.8f, 0.1f))));

    public static final Supplier<SwingEffect> DRILL = SWING_EFFECTS.define("drill", () -> new SwingEffect(
            new Effect<>(
                    null,
                    // TODO drill sounds
                    new Effect.Sound(SlashedSoundEvents.SMALL_SLASH, 0.25f, 0.8f, 0.1f))));

    private SlashedSwingEffects() {
    }
}
