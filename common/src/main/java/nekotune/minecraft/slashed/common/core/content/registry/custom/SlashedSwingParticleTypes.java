package nekotune.minecraft.slashed.common.core.content.registry.custom;

import java.util.function.Supplier;

import nekotune.minecraft.platform_api.api.Platform;
import nekotune.minecraft.platform_api.common.core.AbstractRegistryProvider;
import nekotune.minecraft.slashed.common.Slashed;
import nekotune.minecraft.slashed.common.core.content.registry.SlashedParticleTypes;
import nekotune.minecraft.slashed.common.core.definition.particle.SwingParticleType;
import nekotune.minecraft.slashed.common.core.definition.particle.SwingParticleType.SwingParticleOptions;
import net.minecraft.world.phys.Vec3;;

/**
 * @see SlashedParticleTypes
 */
public final class SlashedSwingParticleTypes {

    public static final AbstractRegistryProvider<SwingParticleType> SWING_PARTICLE_TYPES = Platform.get()
            .openRegistry(Slashed.MOD_ID, () -> SlashedRegistries.SWING_PARTICLE_TYPES.registry);

    /** Swing particle for LIGHT-type weapons */
    public static final Supplier<SwingParticleType> SMALL_SLASH = SWING_PARTICLE_TYPES
            .define("small_slash", () -> new SwingParticleType((options, random) -> new SwingParticleOptions(
                    options.type(),
                    options.followEntityId(),
                    options.flipped(),
                    options.yaw(),
                    options.pitch(),
                    options.roll() + (float) random.triangle(0D, 10D),
                    options.scale(),
                    options.offset().add(
                            new Vec3(0f, -0.1f, -0.1f)))));

    /** Swing particle for BLADE-type weapons */
    public static final Supplier<SwingParticleType> SLASH = SWING_PARTICLE_TYPES
            .define("slash", () -> new SwingParticleType((options, random) -> new SwingParticleOptions(
                    options.type(),
                    options.followEntityId(),
                    options.flipped(),
                    options.yaw(),
                    options.pitch(),
                    options.roll(),
                    options.scale(),
                    options.offset().add(
                            new Vec3(0f, -0.2f, 0f)))));

    /** Swing particle for POLEARM-type weapons */
    public static final Supplier<SwingParticleType> SPEAR_STAB = SWING_PARTICLE_TYPES
            .define("spear_stab", () -> new SwingParticleType((options, random) -> {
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
            }));

    private SlashedSwingParticleTypes() {
    }
}
