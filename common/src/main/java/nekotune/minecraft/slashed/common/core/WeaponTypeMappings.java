package nekotune.minecraft.slashed.common.core;

import java.util.IdentityHashMap;
import java.util.Map;

import nekotune.minecraft.slashed.common.core.definition.WeaponType;
import nekotune.minecraft.slashed.common.core.extension.SlashedItem_;
import net.minecraft.core.HolderLookup.RegistryLookup;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.Item;

public final class WeaponTypeMappings {
    
    private static volatile IdentityHashMap<Item, ResourceKey<WeaponType>> loadedMappings = new IdentityHashMap<>();

    /**
     * @return The currently loaded weapon data mappings
     */
    public static IdentityHashMap<Item, ResourceKey<WeaponType>> getLoadedMappings() {
        return new IdentityHashMap<>(loadedMappings);
    }

    public static void setMappings(final Map<Item, ResourceKey<WeaponType>> mappings,
            final RegistryLookup<WeaponType> lookup) {
        loadedMappings = new IdentityHashMap<>(mappings);
        SlashedItem_.setMappings(mappings, lookup);
        WeaponType.setKeys(mappings.values().stream().distinct().toList(), lookup);
    }

    private WeaponTypeMappings() {
    }
}
