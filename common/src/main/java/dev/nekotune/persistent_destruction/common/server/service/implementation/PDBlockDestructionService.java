package dev.nekotune.persistent_destruction.common.server.service.implementation;

import java.util.Collection;
import java.util.function.Consumer;

import dev.nekotune.persistent_destruction.common.PersistentDestruction;
import dev.nekotune.persistent_destruction.common.server.hook.PlayerChunkSenderHooks;
import dev.nekotune.persistent_destruction.common.server.hook.ServerPlayerGameModeHooks;
import dev.nekotune.persistent_destruction.common.server.service.IBlockDestructionService;
import dev.nekotune.platform.Platform;
import io.netty.buffer.ByteBuf;
import it.unimi.dsi.fastutil.longs.Long2ObjectMap;
import it.unimi.dsi.fastutil.longs.Long2ObjectOpenHashMap;
import net.minecraft.core.BlockPos;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.ChunkPos;

/**
 * The default implementation of {@link IBlockDestructionService}
 */
public final class PDBlockDestructionService implements IBlockDestructionService {

    private final Long2ObjectMap<BlockDestructionData> blockDamageData = new Long2ObjectOpenHashMap<>();

    public final ServerLevel level;

    public PDBlockDestructionService(final ServerLevel level) {
        this.level = level;
    }

    @Override
    public BlockDestructionData get(final BlockPos blockPos) {
        return this.blockDamageData.getOrDefault(blockPos.asLong(),
                new BlockDestructionData(blockPos, 0f));
    }

    @Override
    public Collection<BlockDestructionData> getDamaged() {
        return this.blockDamageData.values();
    }

    @Override
    public void forEach(final Consumer<BlockDestructionData> consumer) {
        this.blockDamageData.forEach(($, data) -> consumer.accept(data));
    }

    @Override
    public ServerLevel level() {
        return this.level;
    }

    /**
     * Sets the destruction amount for the given block.
     * 
     * @param blockPos The block to set the destruction amount of
     * @param damage   Destruction amount, clamped to the range of [0, 1].
     *                 0 = no destruction, 1 = broken.
     * @see ServerPlayerGameModeHooks#onIncrementDestroyProgress
     */
    public void put(final BlockPos blockPos, final float damage) {
        final int oldStage = this.get(blockPos).stage();
        final var data = new BlockDestructionData(blockPos, damage);
        if (data.isDamaged())
            this.blockDamageData.put(blockPos.asLong(), data);
        else
            this.blockDamageData.remove(blockPos.asLong());

        if (data.stage() != oldStage) {
            final var payload = new BlockDestructionBroadcastPayload(data.pos(), data.stage());
            for (final ServerPlayer player : this.level.getChunkSource().chunkMap
                    .getPlayers(new ChunkPos(blockPos), false))
                Platform.get().network().sendToClient(player, payload);
        }
    }

    /**
     * Syncs the destruction data for the given block to the given player.
     * 
     * @param player The player to sync the block's destruction data to
     * @param pos    The block to sync the destruction data of
     */
    public void sync(final ServerPlayer player, final BlockPos pos) {
        Platform.get().network().sendToClient(player,
                new BlockDestructionBroadcastPayload(pos, this.get(pos).stage()));
    }

    /**
     * Syncs the destruction data for all blocks in a given chunk to the given
     * player.
     * 
     * @param player   The player to sync the blocks' destruction data to
     * @param chunkPos The chunk to sync the block destruction data of
     * @see PlayerChunkSenderHooks#onSendChunk
     */
    public void syncChunk(final ServerPlayer player, final ChunkPos chunkPos) {
        this.forEach(data -> {
            if (new ChunkPos(data.pos()).equals(chunkPos))
                this.sync(player, data.pos());
        });
    }

    public static record BlockDestructionBroadcastPayload(BlockPos pos, int stage) implements CustomPacketPayload {

        public static final Type<BlockDestructionBroadcastPayload> TYPE = new Type<>(
                ResourceLocation.fromNamespaceAndPath(PersistentDestruction.MOD_ID, "block_destruction_broadcast"));

        public static final StreamCodec<ByteBuf, BlockDestructionBroadcastPayload> STREAM_CODEC = StreamCodec.composite(
                BlockPos.STREAM_CODEC, BlockDestructionBroadcastPayload::pos,
                ByteBufCodecs.VAR_INT, BlockDestructionBroadcastPayload::stage,
                BlockDestructionBroadcastPayload::new);

        @Override
        public Type<? extends CustomPacketPayload> type() {
            return TYPE;
        }
    }
}
