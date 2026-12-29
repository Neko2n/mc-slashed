package nekotune.minecraft.slashed.common.core.definition.effect;

import javax.annotation.Nullable;

import nekotune.minecraft.slashed.common.SlashedConfig;
import nekotune.minecraft.slashed.common.Slashed;
import nekotune.minecraft.slashed.common.core.definition.SlashParticleOptions;
import nekotune.minecraft.slashed.common.core.network.payload.HitFXBroadcastPayload;
import nekotune.minecraft.platform_api.api.Platform;
import net.minecraft.core.Registry;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

public final class HitEffect {

    public static final ResourceKey<Registry<HitEffect>> REGISTRY_KEY = ResourceKey.createRegistryKey(
            ResourceLocation.fromNamespaceAndPath(Slashed.MOD_ID, "hit_effect"));

    public static final StreamCodec<RegistryFriendlyByteBuf, HitEffect> STREAM_CODEC = ByteBufCodecs
            .registry(REGISTRY_KEY);

    private final Effect<SlashParticleOptions> effect;

    public HitEffect(final Effect<SlashParticleOptions> effect) {
        this.effect = effect;
    }

    public void play(@Nullable final Player player, final Entity target) {
        final Level level = target.level();

        // On the server, just replicate to clients
        if (level instanceof ServerLevel) {
            final var broadcast = new HitFXBroadcastPayload(target.getId(), this);
            Platform.get().network().sendToClientsTrackingEntity(target, broadcast);
            return;
        }

        final Vec3 position = target.position();

        final @Nullable Effect.Particle<SlashParticleOptions> particle = this.effect.getParticle();
        if (particle != null && SlashedConfig.HIT_PARTICLES.get()) {
            final var particleOptions = new SlashParticleOptions(particle.particleType().get(),
                    target.getId(), false, 0f, 0f, 0f, 2f, Vec3.ZERO);
            particle.spawn(level, particleOptions, position, Vec3.ZERO);
        }

        final @Nullable Effect.Sound sound = this.effect.getSound();
        if (sound != null && SlashedConfig.HIT_SOUNDS.get()) {
            sound.play(level, player, position, target.getSoundSource());
        }
    }
}
