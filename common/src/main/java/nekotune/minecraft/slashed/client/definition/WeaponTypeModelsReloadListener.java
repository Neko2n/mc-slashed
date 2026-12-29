package nekotune.minecraft.slashed.client.definition;

import java.util.HashMap;
import java.util.Map;

import javax.annotation.Nullable;
import javax.annotation.ParametersAreNonnullByDefault;

import com.google.gson.Gson;
import com.google.gson.JsonElement;
import com.mojang.serialization.JsonOps;

import nekotune.minecraft.slashed.client.definition.model.WeaponTypeModel;
import nekotune.minecraft.slashed.common.Slashed;
import nekotune.minecraft.slashed.common.core.definition.WeaponType;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.server.packs.resources.SimpleJsonResourceReloadListener;
import net.minecraft.util.profiling.ProfilerFiller;

@ParametersAreNonnullByDefault
public final class WeaponTypeModelsReloadListener extends SimpleJsonResourceReloadListener {

    public static final ResourceLocation ID = ResourceLocation
            .fromNamespaceAndPath(Slashed.MOD_ID, "models/weapon_type");

    private static volatile Map<ResourceLocation, WeaponTypeModel> animations = Map.of();

    /**
     * Gets the {@link WeaponTypeModel} associated with the given weapon type.
     * 
     * @param id The ID of the weapon type to look up
     * @return The {@link WeaponTypeModel}, or null if no animations are
     *         associated with the given weapon type
     */
    public static @Nullable WeaponTypeModel get(final ResourceLocation id) {
        return animations.get(id);
    }

    /**
     * Gets the {@link WeaponTypeModel} associated with the given weapon type.
     * 
     * @param weaponType The weapon type to look up the ID of
     * @return The {@link WeaponTypeModel}, or null if no animations are
     *         associated with the given weapon type
     */
    public static @Nullable WeaponTypeModel get(final WeaponType weaponType) {
        final @Nullable ResourceLocation id = weaponType.location();
        return id == null ? null : get(id);
    }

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
        animations = Map.copyOf(loaded);
    }
}
