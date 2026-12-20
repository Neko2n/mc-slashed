package dev.nekotune.platform;

import java.util.LinkedList;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.BiConsumer;
import java.util.function.Consumer;
import java.util.function.Supplier;

import javax.annotation.Nullable;

import com.google.common.base.Suppliers;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload.Type;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.network.registration.PayloadRegistrar;

@EventBusSubscriber
public class PlatformNetwork$NeoForge implements PlatformNetwork {

    private static final Supplier<PlatformNetwork$NeoForge> INSTANCE = Suppliers.memoize(PlatformNetwork$NeoForge::new);

    public static PlatformNetwork$NeoForge get() {
        return INSTANCE.get();
    }

    private static final LinkedList<Runnable> deferred = new LinkedList<>();
    private static volatile @Nullable PayloadRegistrar registrar = null;
    private static final Map<ResourceLocation, Consumer<?>> clientHandlers = new ConcurrentHashMap<>();
    private static final Map<ResourceLocation, BiConsumer<?, ServerPlayer>> serverHandlers = new ConcurrentHashMap<>();

    @Override
    public void sendToClient(final ServerPlayer player, final CustomPacketPayload payload) {
        PacketDistributor.sendToPlayer(player, payload);
    }

    @Override
    public void sendToServer(final CustomPacketPayload payload) {
        PacketDistributor.sendToServer(payload);
    }

    @Override
    public void sendToClientsTrackingEntity(final Entity entity, final CustomPacketPayload payload) {
        PacketDistributor.sendToPlayersTrackingEntity(entity, payload);
    }

    @Override
    public <T extends CustomPacketPayload> void register$S2C(final Type<T> type,
            final StreamCodec<? super RegistryFriendlyByteBuf, T> codec) {
        if (registrar == null) {
            deferred.push(() -> this.register$S2C(type, codec));
            return;
        }
        registrar.playToClient(type, codec,
                (payload, context) -> handleClientbound(type, payload));
    }

    @Override
    public <T extends CustomPacketPayload> void handle$S2C(final Type<T> type,
            final Consumer<T> handler) {
        clientHandlers.put(type.id(), handler);
    }

    @Override
    public <T extends CustomPacketPayload> void register$C2S(final Type<T> type,
            final StreamCodec<? super RegistryFriendlyByteBuf, T> codec) {
        if (registrar == null) {
            deferred.push(() -> this.register$C2S(type, codec));
            return;
        }
        registrar.playToServer(type, codec,
                (payload, context) -> handleServerbound(type, payload,
                        (ServerPlayer) context.player()));
    }

    @Override
    public <T extends CustomPacketPayload> void handle$C2S(final Type<T> type,
            final BiConsumer<T, ServerPlayer> handler) {
        serverHandlers.put(type.id(), handler);
    }

    @SuppressWarnings("unchecked")
    private static <T extends CustomPacketPayload> void handleClientbound(final Type<T> type, final T payload) {
        final @Nullable Consumer<T> handler = (Consumer<T>) clientHandlers.get(type.id());
        if (handler != null)
            handler.accept(payload);
    }

    @SuppressWarnings("unchecked")
    private static <T extends CustomPacketPayload> void handleServerbound(final Type<T> type, final T payload, final ServerPlayer sender) {
        final @Nullable BiConsumer<T, ServerPlayer> handler = (BiConsumer<T, ServerPlayer>) serverHandlers.get(type.id());
        if (handler != null)
            handler.accept(payload, sender);
    }

    @SubscribeEvent
    public static void registerPayloads(final RegisterPayloadHandlersEvent event) {
        registrar = event.registrar("1");
        deferred.forEach(Runnable::run);
    }
}
