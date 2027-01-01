package nekotune.minecraft.slashed.common.core.content.registry.custom;

import nekotune.minecraft.slashed.common.core.definition.CritCondition;
import nekotune.minecraft.slashed.common.core.definition.particle.HitParticleType;
import nekotune.minecraft.slashed.common.core.definition.particle.SwingParticleType;
import nekotune.minecraft.slashed.common.Slashed;
import nekotune.minecraft.platform_api.api.Platform;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;

public final class SlashedRegistries {

    public static final SlashedRegistry<CritCondition> CRIT_CONDITIONS = new SlashedRegistry<>(
            "crit_condition");

    public static final SlashedRegistry<SwingParticleType> SWING_PARTICLE_TYPES = new SlashedRegistry<>(
            "particle_type/swing");

    public static final SlashedRegistry<HitParticleType> HIT_PARTICLE_TYPES = new SlashedRegistry<>(
            "particle_type/hit");

    private SlashedRegistries() {
    }

    public static final class SlashedRegistry<T> {

        public final ResourceKey<Registry<T>> key;
        public final Registry<T> registry;

        private SlashedRegistry(final String path) {
            final ResourceLocation location = ResourceLocation
                    .fromNamespaceAndPath(Slashed.MOD_ID, "crit_condition");
            this.key = ResourceKey.createRegistryKey(location);
            this.registry = Platform.get().createRegistry(Slashed.MOD_ID, this.key);
        }
    }
}
