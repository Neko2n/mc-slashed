package nekotune.minecraft.slashed.common.core.content.registry;

import java.util.function.Supplier;

import nekotune.minecraft.slashed.common.Slashed;
import nekotune.minecraft.slashed.common.core.definition.SlashParticleOptions;
import nekotune.minecraft.platform_api.api.Platform;
import nekotune.minecraft.platform_api.common.core.AbstractRegistryProvider;
import net.minecraft.core.particles.ParticleType;
import net.minecraft.core.registries.BuiltInRegistries;

/**
 * Particles registry for {@link Slashed}
 */
public interface SlashedParticleTypes {

    public static final AbstractRegistryProvider<ParticleType<?>> PARTICLE_TYPES = Platform.get()
            .openRegistry(Slashed.MOD_ID, () -> BuiltInRegistries.PARTICLE_TYPE);

    /** Swing particle for LIGHT-type weapons */
    public static final Supplier<ParticleType<SlashParticleOptions>> SMALL_SLASH = PARTICLE_TYPES
            .define("swing/small_slash", SlashParticleOptions.Type::new);

    /** Swing particle for BLADE-type weapons */
    public static final Supplier<ParticleType<SlashParticleOptions>> SLASH = PARTICLE_TYPES
            .define("swing/slash", SlashParticleOptions.Type::new);

    /** Swing particle for POLEARM-type weapons */
    public static final Supplier<ParticleType<SlashParticleOptions>> SPEAR_STAB = PARTICLE_TYPES
            .define("swing/spear_stab", SlashParticleOptions.Type::new);
}
