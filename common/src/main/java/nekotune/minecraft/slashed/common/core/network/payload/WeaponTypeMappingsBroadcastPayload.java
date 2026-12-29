package nekotune.minecraft.slashed.common.core.network.payload;

import java.util.IdentityHashMap;

import nekotune.minecraft.slashed.client.network.WeaponTypeMappingsBroadcastPayloadHandler;
import nekotune.minecraft.slashed.common.Slashed;
import nekotune.minecraft.slashed.common.core.definition.WeaponType;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;

/**
 * The payload for replicating {@link WeaponType} mappings for items from the
 * server to the client.
 * 
 * @param mappings Map of items to their assigned {@link WeaponType} registry keys
 * @see WeaponTypeMappingsBroadcastPayloadHandler
 */
public record WeaponTypeMappingsBroadcastPayload(IdentityHashMap<Item, ResourceKey<WeaponType>> mappings)
        implements CustomPacketPayload {

    public static final Type<WeaponTypeMappingsBroadcastPayload> TYPE = new Type<>(
            ResourceLocation.fromNamespaceAndPath(Slashed.MOD_ID, "weapon_types"));

    public static final StreamCodec<RegistryFriendlyByteBuf, WeaponTypeMappingsBroadcastPayload> STREAM_CODEC = ByteBufCodecs
            .map(IdentityHashMap<Item, ResourceKey<WeaponType>>::new, ByteBufCodecs.registry(Registries.ITEM),
                    WeaponType.KEY_STREAM_CODEC)
            .map(WeaponTypeMappingsBroadcastPayload::new, WeaponTypeMappingsBroadcastPayload::mappings);

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
