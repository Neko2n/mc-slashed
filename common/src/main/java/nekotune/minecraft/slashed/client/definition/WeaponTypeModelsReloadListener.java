package nekotune.minecraft.slashed.client.definition;

import java.util.HashMap;
import java.util.Map;

import javax.annotation.ParametersAreNonnullByDefault;

import com.google.gson.Gson;
import com.google.gson.JsonElement;
import com.mojang.serialization.JsonOps;

import nekotune.minecraft.slashed.client.definition.model.WeaponTypeModel;
import nekotune.minecraft.slashed.common.Slashed;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.server.packs.resources.SimpleJsonResourceReloadListener;
import net.minecraft.util.profiling.ProfilerFiller;

@ParametersAreNonnullByDefault
public final class WeaponTypeModelsReloadListener extends SimpleJsonResourceReloadListener {

    public static final ResourceLocation ID = ResourceLocation
            .fromNamespaceAndPath(Slashed.MOD_ID, "models/weapon_type");

    public WeaponTypeModelsReloadListener() {
        super(new Gson(), ID.getPath());
    }

    @Override
    protected void apply(final Map<ResourceLocation, JsonElement> files,
            final ResourceManager resourceManager, final ProfilerFiller profiler) {
        final Map<ResourceLocation, WeaponTypeModel> loaded = new HashMap<>();
        files.forEach((id, json) -> WeaponTypeModel.CODEC.parse(JsonOps.INSTANCE, json)
                .resultOrPartial(e -> Slashed.LOG.error("Failed to load weapon pose animations {}: {}", id, e))
                .ifPresent(poses -> loaded.put(id, poses)));
        WeaponTypeModel.setMappings(loaded);
    }
}
