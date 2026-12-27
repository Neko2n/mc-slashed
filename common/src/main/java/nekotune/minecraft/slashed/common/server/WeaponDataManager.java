package nekotune.minecraft.slashed.common.server;

import java.io.BufferedReader;
import java.io.IOException;
import java.util.HashMap;
import java.util.IdentityHashMap;
import java.util.LinkedHashMap;
import java.util.Map;
import javax.annotation.Nullable;
import javax.annotation.ParametersAreNonnullByDefault;

import com.google.gson.JsonElement;
import com.google.gson.JsonParseException;
import com.google.gson.JsonParser;
import com.mojang.serialization.Codec;
import com.mojang.serialization.JsonOps;
import com.mojang.serialization.codecs.RecordCodecBuilder;

import nekotune.minecraft.slashed.common.SlashedConfig;
import nekotune.minecraft.slashed.common.Slashed;
import nekotune.minecraft.slashed.common.core.definition.WeaponCapability;
import nekotune.minecraft.slashed.common.core.extension.SlashedItem_;
import nekotune.minecraft.slashed.common.server.logic.WeaponAssignmentLogic;
import nekotune.minecraft.platform_api.api.Platform;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.Resource;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.server.packs.resources.SimplePreparableReloadListener;
import net.minecraft.util.profiling.ProfilerFiller;
import net.minecraft.world.item.Item;

/**
 * Manages loading weapon data mappings for {@link Slashed}
 */
@ParametersAreNonnullByDefault
public final class WeaponDataManager extends SimplePreparableReloadListener<Map<Item, ResourceKey<WeaponCapability>>> {

    public static final ResourceLocation ID = ResourceLocation.fromNamespaceAndPath(Slashed.MOD_ID, "weapon_data");
    private static final ResourceLocation FILE = ResourceLocation
            .fromNamespaceAndPath(Slashed.MOD_ID, "weapon_overrides.json");

    private static Map<Item, ResourceKey<WeaponCapability>> defaultMappings() {
        if (!SlashedConfig.PROCEDURAL_WEAPON_TYPES.get())
            return Map.of();
        final HashMap<Item, ResourceKey<WeaponCapability>> mappings = new HashMap<>();
        for (final Item item : BuiltInRegistries.ITEM) {
            final @Nullable ResourceKey<WeaponCapability> type = WeaponAssignmentLogic.apply(item);
            if (type != null) {
                mappings.put(item, type);
            }
        }
        return Map.copyOf(mappings);
    }

    private final HolderLookup.Provider registries;
    private boolean hasErrors = false;

    public WeaponDataManager(final HolderLookup.Provider registries) {
        this.registries = registries;
    }

    /**
     * @return True if there were errors loading WeaponCapability mappings from JSON
     *         data
     */
    public boolean hadErrorsLoading() {
        return this.hasErrors;
    }

    @Override
    protected Map<Item, ResourceKey<WeaponCapability>> prepare(final ResourceManager manager,
            final ProfilerFiller profiler) {
        this.hasErrors = false;
        final Map<Item, ResourceKey<WeaponCapability>> result = new IdentityHashMap<>();
        for (final Resource resource : manager.getResourceStack(FILE)) {
            try (BufferedReader reader = resource.openAsReader()) {
                final JsonElement json = JsonParser.parseReader(reader);
                final WeaponTypesData data = WeaponTypesData.CODEC.parse(JsonOps.INSTANCE, json)
                        .getOrThrow(JsonParseException::new);
                if (data.replace())
                    result.clear();
                result.putAll(data.values());
            } catch (IOException | RuntimeException e) {
                Slashed.LOG.error("Failed to load {} from pack {}", FILE, resource.sourcePackId(), e);
                this.hasErrors = true;
            }
        }
        return result;
    }

    @Override
    protected void apply(final Map<Item, ResourceKey<WeaponCapability>> prepared, final ResourceManager manager,
            final ProfilerFiller profiler) {
        final HashMap<Item, ResourceKey<WeaponCapability>> mappings = new HashMap<>(defaultMappings());
        mappings.putAll(prepared);
        SlashedItem_.setMappings(mappings, this.registries);
    }

    /**
     * Data structure for the {@link WeaponDataManager#FILE WeaponCapability
     * overrides JSON file}
     */
    private static record WeaponTypesData(boolean replace, Map<Item, ResourceKey<WeaponCapability>> values) {

        private static final Codec<Map<Item, ResourceKey<WeaponCapability>>> VALUES_CODEC = Codec
                .unboundedMap(ResourceLocation.CODEC, WeaponCapability.KEY_CODEC)
                .xmap(WeaponTypesData::resolve, WeaponTypesData::unresolve);

        public static final Codec<WeaponTypesData> CODEC = RecordCodecBuilder.create(i -> i.group(
                Codec.BOOL.optionalFieldOf("replace", false).forGetter(WeaponTypesData::replace),
                VALUES_CODEC.fieldOf("values").forGetter(WeaponTypesData::values))
                .apply(i, WeaponTypesData::new));

        private static Map<Item, ResourceKey<WeaponCapability>> resolve(
                final Map<ResourceLocation, ResourceKey<WeaponCapability>> raw) {
            final Map<Item, ResourceKey<WeaponCapability>> resolved = new IdentityHashMap<>();
            raw.forEach((id, type) -> BuiltInRegistries.ITEM.getOptional(id).ifPresentOrElse(
                    item -> resolved.put(item, type),
                    () -> {
                        if (Platform.get().isModLoaded(id.getNamespace())) {
                            Slashed.LOG.warn("No item found with ID \"{}\"; skipping", id);
                        }
                    }));
            return resolved;
        }

        private static Map<ResourceLocation, ResourceKey<WeaponCapability>> unresolve(
                final Map<Item, ResourceKey<WeaponCapability>> values) {
            final Map<ResourceLocation, ResourceKey<WeaponCapability>> raw = new LinkedHashMap<>();
            values.forEach((item, type) -> raw.put(BuiltInRegistries.ITEM.getKey(item), type));
            return raw;
        }
    }
}
