package nekotune.minecraft.slashed.common.server.definition;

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
import nekotune.minecraft.slashed.common.core.WeaponTypeMappings;
import nekotune.minecraft.slashed.common.core.definition.WeaponType;
import nekotune.minecraft.slashed.common.server.logic.WeaponAssignmentLogic;
import nekotune.minecraft.platform_api.api.Platform;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.HolderLookup.RegistryLookup;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.Resource;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.server.packs.resources.SimplePreparableReloadListener;
import net.minecraft.util.profiling.ProfilerFiller;
import net.minecraft.world.item.Item;

/**
 * Loads weapon data mappings from JSON
 */
@ParametersAreNonnullByDefault
public final class WeaponTypeMappingsReloadListener extends SimplePreparableReloadListener<Map<Item, ResourceKey<WeaponType>>> {

    public static final ResourceLocation ID = ResourceLocation.fromNamespaceAndPath(Slashed.MOD_ID, "weapon_data");
    private static final ResourceLocation FILE = ResourceLocation
            .fromNamespaceAndPath(Slashed.MOD_ID, "weapon_overrides.json");

    private static Map<Item, ResourceKey<WeaponType>> defaultMappings() {
        if (!SlashedConfig.PROCEDURAL_WEAPON_TYPES.get())
            return Map.of();
        final HashMap<Item, ResourceKey<WeaponType>> mappings = new HashMap<>();
        for (final Item item : BuiltInRegistries.ITEM) {
            final @Nullable ResourceKey<WeaponType> type = WeaponAssignmentLogic.apply(item);
            if (type != null) {
                mappings.put(item, type);
            }
        }
        return Map.copyOf(mappings);
    }

    private final HolderLookup.Provider registries;
    private boolean hasErrors = false;

    public WeaponTypeMappingsReloadListener(final HolderLookup.Provider registries) {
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
    protected Map<Item, ResourceKey<WeaponType>> prepare(final ResourceManager manager,
            final ProfilerFiller profiler) {
        this.hasErrors = false;
        final Map<Item, ResourceKey<WeaponType>> result = new IdentityHashMap<>();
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
    protected void apply(final Map<Item, ResourceKey<WeaponType>> prepared, final ResourceManager manager,
            final ProfilerFiller profiler) {
        final HashMap<Item, ResourceKey<WeaponType>> mappings = new HashMap<>(defaultMappings());
        mappings.putAll(prepared);
        final RegistryLookup<WeaponType> lookup = registries.lookupOrThrow(WeaponType.DYNAMIC_REGISTRY_KEY);
        WeaponTypeMappings.setMappings(mappings, lookup);
    }

    /**
     * Data structure for the {@link WeaponTypeMappingsReloadListener#FILE WeaponCapability
     * overrides JSON file}
     */
    private static record WeaponTypesData(boolean replace, Map<Item, ResourceKey<WeaponType>> values) {

        private static final Codec<Map<Item, ResourceKey<WeaponType>>> VALUES_CODEC = Codec
                .unboundedMap(ResourceLocation.CODEC, WeaponType.KEY_CODEC)
                .xmap(WeaponTypesData::resolve, WeaponTypesData::unresolve);

        public static final Codec<WeaponTypesData> CODEC = RecordCodecBuilder.create(i -> i.group(
                Codec.BOOL.optionalFieldOf("replace", false).forGetter(WeaponTypesData::replace),
                VALUES_CODEC.fieldOf("values").forGetter(WeaponTypesData::values))
                .apply(i, WeaponTypesData::new));

        private static Map<Item, ResourceKey<WeaponType>> resolve(
                final Map<ResourceLocation, ResourceKey<WeaponType>> raw) {
            final Map<Item, ResourceKey<WeaponType>> resolved = new IdentityHashMap<>();
            raw.forEach((id, type) -> BuiltInRegistries.ITEM.getOptional(id).ifPresentOrElse(
                    item -> resolved.put(item, type),
                    () -> {
                        if (Platform.get().isModLoaded(id.getNamespace())) {
                            Slashed.LOG.warn("No item found with ID \"{}\"; skipping", id);
                        }
                    }));
            return resolved;
        }

        private static Map<ResourceLocation, ResourceKey<WeaponType>> unresolve(
                final Map<Item, ResourceKey<WeaponType>> values) {
            final Map<ResourceLocation, ResourceKey<WeaponType>> raw = new LinkedHashMap<>();
            values.forEach((item, type) -> raw.put(BuiltInRegistries.ITEM.getKey(item), type));
            return raw;
        }
    }
}
