package dev.nekotune.persistent_destruction.common.server.service;

import java.util.Collection;
import java.util.function.Consumer;

import io.netty.buffer.ByteBuf;
import net.minecraft.core.BlockPos;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.level.Level;

public interface IBlockDestructionService {

    public BlockDestructionData get(final BlockPos blockPos);

    public Collection<BlockDestructionData> getDamaged();

    public Level level();

    public default void forEach(final Consumer<BlockDestructionData> consumer) {
        this.getDamaged().forEach(consumer);
    }

    public static record BlockDestructionData(BlockPos pos, float damage) {

        public static final StreamCodec<ByteBuf, BlockDestructionData> STREAM_CODEC = StreamCodec.composite(
                BlockPos.STREAM_CODEC, BlockDestructionData::pos,
                ByteBufCodecs.FLOAT, BlockDestructionData::damage,
                BlockDestructionData::new);

        public BlockDestructionData {
            pos = pos.immutable();
            damage = Math.clamp(damage, 0f, 1f);
        }

        public boolean isBroken() {
            return this.damage() == 1f;
        }

        public boolean isDamaged() {
            return this.damage() > 0f;
        }

        public int stage() {
            if (!this.isDamaged())
                return -1;
            if (this.isBroken())
                return 10;
            return (int) (this.damage() * 10f);
        }
    }
}
