package dev.nekotune.slashed.common.core.network.payload;

import java.util.IdentityHashMap;

import dev.nekotune.slashed.client.network.MappingsBroadcastPayloadHandler;
import dev.nekotune.slashed.common.Slashed;
import dev.nekotune.slashed.common.core.definition.WeaponCapability;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;

/**
 * The payload for replicating WeaponCapability mappings between the client and
 * the
 * server.
 * 
 * @param mappings Map of item registry IDs to their assigned WeaponCapabilities
 * @see MappingsBroadcastPayloadHandler
 */
public record MappingsBroadcastPayload(IdentityHashMap<Item, ResourceKey<WeaponCapability>> mappings)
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
