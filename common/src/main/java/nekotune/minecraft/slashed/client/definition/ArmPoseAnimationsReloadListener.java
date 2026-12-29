package nekotune.minecraft.slashed.client.definition;

import java.util.HashMap;
import java.util.Map;

import javax.annotation.Nullable;
import javax.annotation.ParametersAreNonnullByDefault;

import com.google.gson.Gson;
import com.google.gson.JsonElement;
import com.mojang.serialization.JsonOps;

import nekotune.minecraft.slashed.client.definition.model.animation.ArmPoseAnimation;
import nekotune.minecraft.slashed.common.Slashed;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.server.packs.resources.SimpleJsonResourceReloadListener;
import net.minecraft.util.profiling.ProfilerFiller;

@ParametersAreNonnullByDefault
public final class ArmPoseAnimationsReloadListener extends SimpleJsonResourceReloadListener {

    public static final ResourceLocation ID = ResourceLocation
            .fromNamespaceAndPath(Slashed.MOD_ID, "animations/arm");

    private static volatile Map<ResourceLocation, ArmPoseAnimation> animations = Map.of();

    /**
     * Gets the {@link ArmPoseAnimation} associated with the given resource
     * location.
     * 
     * @param id The resource location to look up
     * @return The {@link ArmPoseAnimation}, or null if no animation is associated
     *         with the given resource location
     */
    public static @Nullable ArmPoseAnimation get(final ResourceLocation id) {
        return animations.get(id);
    }

    public ArmPoseAnimationsReloadListener() {
        super(new Gson(), ID.getPath());
    }

    @Override
    protected void apply(final Map<ResourceLocation, JsonElement> files,
            final ResourceManager resourceManager, final ProfilerFiller profiler) {
        final Map<ResourceLocation, ArmPoseAnimation> loaded = new HashMap<>();
        files.forEach((id, json) -> ArmPoseAnimation.CODEC.parse(JsonOps.INSTANCE, json)
                .resultOrPartial(e -> Slashed.LOG.error("Failed to load arm pose animation {}: {}", id, e))
                .ifPresent(animation -> loaded.put(id, animation)));
        animations = Map.copyOf(loaded);
    }
}
