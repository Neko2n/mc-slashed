package nekotune.minecraft.slashed.common.core.content.registry;

import nekotune.minecraft.slashed.common.Slashed;
import nekotune.minecraft.slashed.common.core.content.registry.custom.SlashedSwingParticleTypes;
import nekotune.minecraft.slashed.common.core.definition.particle.SwingParticleType;

import java.util.function.Supplier;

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

    public static final Supplier<SwingParticleType> SMALL_SLASH = PARTICLE_TYPES.define("swing/small_slash", SlashedSwingParticleTypes.SMALL_SLASH);

    public static final Supplier<SwingParticleType> SLASH = PARTICLE_TYPES.define("swing/slash", SlashedSwingParticleTypes.SLASH);

    public static final Supplier<SwingParticleType> SPEAR_STAB = PARTICLE_TYPES.define("swing/spear_stab", SlashedSwingParticleTypes.SPEAR_STAB);
}
