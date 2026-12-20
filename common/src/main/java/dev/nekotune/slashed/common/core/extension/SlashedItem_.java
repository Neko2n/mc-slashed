package dev.nekotune.slashed.common.core.extension;

import java.util.IdentityHashMap;
import java.util.Map;
import javax.annotation.Nullable;
import javax.annotation.ParametersAreNonnullByDefault;

import dev.nekotune.slashed.mixin.ClassExtensionMixin;
import dev.nekotune.slashed.mixin.minecraft.common.ItemMixin;
import dev.nekotune.platform_api.api.Platform;
import dev.nekotune.slashed.client.network.SlashedClientNetworkHandler;
import dev.nekotune.slashed.common.Slashed;
import dev.nekotune.slashed.common.core.content.AttackType;
import dev.nekotune.slashed.common.core.definition.WeaponCapability;
import dev.nekotune.slashed.common.server.SlashedServer;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.Item;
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
        return this.weaponCapability;
    }

    /**
     * @return True if the item is a weapon with the given attack type, false
     *         otherwise.
     */
    public boolean isAttackType(final AttackType attackType) {
        final @Nullable WeaponCapability weapon = this.asWeapon();
        return weapon != null && weapon.attackType() == attackType;
    }

    /**
     * @return True if the item is a weapon that can block, false otherwise.
     */
    public boolean canBlock() {
        final @Nullable WeaponCapability weapon = this.asWeapon();
        return weapon != null && weapon.canBlock();
    }

    /**
     * The payload for replicating WeaponCapability mappings between the client and
     * the
     * server.
     * 
     * @param mappings Map of item registry IDs to their assigned WeaponCapabilities
     * @see SlashedClientNetworkHandler
     */
    public static record MappingsBroadcastPayload(IdentityHashMap<Item, ResourceKey<WeaponCapability>> mappings)
            implements CustomPacketPayload {

        public static final Type<MappingsBroadcastPayload> TYPE = new Type<>(
                ResourceLocation.fromNamespaceAndPath(Slashed.MOD_ID, "weapon_types"));

        public static final StreamCodec<RegistryFriendlyByteBuf, MappingsBroadcastPayload> STREAM_CODEC = ByteBufCodecs
                .map(IdentityHashMap<Item, ResourceKey<WeaponCapability>>::new, ByteBufCodecs.registry(Registries.ITEM),
                        WeaponCapability.KEY_STREAM_CODEC)
                .map(MappingsBroadcastPayload::new, MappingsBroadcastPayload::mappings);

        @Override
        public Type<? extends CustomPacketPayload> type() {
            return TYPE;
        }
    }
}
