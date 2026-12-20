package dev.nekotune.persistent_destruction.common.server.service.implementation;

import java.util.Collection;
import java.util.List;

import javax.annotation.Nullable;

import dev.nekotune.persistent_destruction.common.PersistentDestruction;
import dev.nekotune.persistent_destruction.common.server.hook.PlayerChunkSenderHooks;
import dev.nekotune.persistent_destruction.common.server.hook.ServerPlayerGameModeHooks;
import dev.nekotune.persistent_destruction.common.server.service.IBlockDestructionService;
import dev.nekotune.platform.Platform;
import io.netty.buffer.ByteBuf;
import it.unimi.dsi.fastutil.longs.Long2LongMap;
import it.unimi.dsi.fastutil.longs.Long2LongOpenHashMap;
import it.unimi.dsi.fastutil.longs.Long2ObjectMap;
import it.unimi.dsi.fastutil.longs.Long2ObjectOpenHashMap;
import net.minecraft.SharedConstants;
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

    public static final int REGEN_DELAY_TICKS = 100;
    public static final float REGEN_PER_TICK = 0.1f / SharedConstants.TICKS_PER_SECOND;

    private final Long2ObjectMap<BlockDestructionData> destructionData = new Long2ObjectOpenHashMap<>();
    private final Long2LongMap blockLastDamagedTicks = new Long2LongOpenHashMap();

    public final ServerLevel level;

    public PDBlockDestructionService(final ServerLevel level) {
        this.level = level;
    }

    @Override
    public BlockDestructionData get(final BlockPos blockPos) {
        return this.destructionData.getOrDefault(blockPos.asLong(),
                new BlockDestructionData(blockPos, 0f));
    }

    @Override
    public Collection<BlockDestructionData> getDamaged() {
        return this.destructionData.values();
    }

    @Override
    public ServerLevel level() {
        return this.level;
    }

    // Handles block regen
    public void tick() {
        final long now = this.level().getGameTime();
        List.copyOf(this.destructionData.values()).forEach(blockDestruction -> {
            final long key = blockDestruction.pos().asLong();
            final long lastDamagedTick = this.blockLastDamagedTicks
                    .getOrDefault(key, 0L);
            if (now - lastDamagedTick >= REGEN_DELAY_TICKS) {
                final BlockDestructionData healed = new BlockDestructionData(blockDestruction.pos(),
                        blockDestruction.damage() - REGEN_PER_TICK);
                this.put(null, healed);
                if (!healed.isDamaged())
                    this.blockLastDamagedTicks.remove(key);
            }
        });
    }

    /**
     * Adds persistent destruction to the given block.
     * 
     * @param breaker  The player responsible for the destruction, or null if the
     *                 destruction was not caused by a player.
     * @param blockPos The block to add destruction to
     * @param damage   Amount of destruction to add. Values <= 0 are ignored.
     * @see ServerPlayerGameModeHooks#onIncrementDestroyProgress
     */
    public void add(final @Nullable ServerPlayer breaker, final BlockPos blockPos,
            final float damage) {
        if (damage <= 0f)
            return;
        this.put(breaker, new BlockDestructionData(blockPos, this.get(blockPos).damage() + damage));
    }

    /**
     * Clears persistent destruction from the given block.
     * 
     * @param blockPos The block to clear destruction from
     */
    public void clear(final BlockPos blockPos) {
        this.put(null, new BlockDestructionData(blockPos, 0f));
    }

    private void put(final @Nullable ServerPlayer breaker, final BlockDestructionData data) {
        final BlockDestructionData old = this.get(data.pos());
        if (data.isDamaged())
            this.destructionData.put(data.pos().asLong(), data);
        else
            this.destructionData.remove(data.pos().asLong());
        final float delta = data.damage() - old.damage();
        if (delta > 0f)
            this.blockLastDamagedTicks.put(data.pos().asLong(), this.level().getGameTime());
        if (data.stage() != old.stage()) {
            final var payload = new BlockDestructionBroadcastPayload(data.pos(), data.stage());
            for (final ServerPlayer player : this.level.getChunkSource().chunkMap
                    .getPlayers(new ChunkPos(data.pos()), false)) {
                if (player == breaker)
                    continue;
                Platform.get().network().sendToClient(player, payload);
            }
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
        this.destructionData.values().forEach(data -> {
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
