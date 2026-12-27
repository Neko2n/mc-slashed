package nekotune.minecraft.slashed.common.core.extension;

import java.util.IdentityHashMap;
import java.util.Map;
import javax.annotation.Nullable;
import javax.annotation.ParametersAreNonnullByDefault;

import nekotune.minecraft.slashed.mixin.ClassExtensionMixin;
import nekotune.minecraft.slashed.mixin.minecraft.common.ItemMixin;
import nekotune.minecraft.platform_api.api.Platform;
import nekotune.minecraft.slashed.common.Slashed;
import nekotune.minecraft.slashed.common.core.definition.WeaponCapability;
import nekotune.minecraft.slashed.common.core.network.payload.MappingsBroadcastPayload;
import nekotune.minecraft.slashed.common.server.SlashedServer;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ItemLike;

/**
 * Extended logic appended to Items.
 *
 * @see ItemMixin
 */
@ParametersAreNonnullByDefault
public final class SlashedItem_ {

    private static IdentityHashMap<Item, ResourceKey<WeaponCapability>> weaponCapabilityMappings = new IdentityHashMap<>();

    /**
     * Returns the extension associated with the given item.
     *
     * @param item The item to get the extension for
     * @return SlashedItem extension for the given item
     */
    @SuppressWarnings("unchecked")
    public static SlashedItem_ get(final ItemLike item) {
        return ((ClassExtensionMixin<SlashedItem_>) item).slashed$getExtension();
    }

    public static SlashedItem_ get(final ItemStack item) {
        return get(item.getItem());
    }

    public static @Nullable WeaponCapability asWeapon(final ItemLike item) {
        return get(item).asWeapon();
    }

    public static @Nullable WeaponCapability asWeapon(final ItemStack item) {
        return asWeapon(item.getItem());
    }

    /**
     * Adds mappings of items to their weapon capabilities.
     * 
     * @param mappings Map of items to WeaponCapability objects
     */
    public static void setMappings(final Map<Item, ResourceKey<WeaponCapability>> mappings,
            final HolderLookup.Provider registries) {
        final var lookup = registries.lookupOrThrow(WeaponCapability.DYNAMIC_REGISTRY_KEY);
        for (final Item item : BuiltInRegistries.ITEM) {
            final @Nullable ResourceKey<WeaponCapability> key = mappings.get(item);
            final @Nullable WeaponCapability capability = key == null ? null
                    : lookup.get(key).map(Holder::value).orElse(null);
            if (key != null && capability == null)
                Slashed.LOG.warn("Unknown weapon type \"{}\" for item {}", key.location(), item);
            SlashedItem_.get(item).weaponCapability = capability;
        }
        weaponCapabilityMappings = new IdentityHashMap<>(mappings);
    }

    /**
     * Syncs weapon type mappings data to the client.
     * 
     * @param player The ServerPlayer to sync data to
     * @see SlashedServer#init()
     */
    public static void syncToClient(final ServerPlayer player) {
        final MappingsBroadcastPayload payload = new MappingsBroadcastPayload(weaponCapabilityMappings);
        Platform.get().network().sendToClient(player, payload);
    }

    public final Item item;
    private @Nullable WeaponCapability weaponCapability = null;

    public SlashedItem_(final Item item) {
        this.item = item;
    }

    /**
     * @return The item's weapon capability, or null if it is not a weapon.
     */
    public @Nullable WeaponCapability asWeapon() {
        return this.weaponCapability == null
                ? null // TODO defaultWeaponType config option
                : this.weaponCapability;
    }

    /**
     * @return True if the item is a weapon that can block, false otherwise.
     */
    public boolean canBlock() {
        final @Nullable WeaponCapability weapon = this.asWeapon();
        return weapon != null && weapon.hasBlockingCapability();
    }
}
