package nekotune.minecraft.slashed.common.server.service.implementation;

import javax.annotation.Nullable;

import nekotune.minecraft.persistent_destruction.common.core.BlockDestructionData;
import nekotune.minecraft.persistent_destruction.common.server.service.implementation.IntegratedBlockDestructionService;
import it.unimi.dsi.fastutil.longs.Long2BooleanMap;
import it.unimi.dsi.fastutil.longs.Long2BooleanOpenHashMap;
import net.minecraft.SharedConstants;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;

public final class SlashedBlockDestructionService extends IntegratedBlockDestructionService {

    private final Long2BooleanMap craterDestruction = new Long2BooleanOpenHashMap();

    public SlashedBlockDestructionService(final ServerLevel level) {
        super(level);
    }

    @Override
    protected int regenDelayTicks(final BlockDestructionData target) {
        final boolean isCraterDestruction = this.craterDestruction
                .getOrDefault(target.pos().asLong(), false);
        return isCraterDestruction ? 200 : 100;
    }

    @Override
    protected float regenPerTick(final BlockDestructionData target) {
        final boolean isCraterDestruction = this.craterDestruction
                .getOrDefault(target.pos().asLong(), false);
        return (isCraterDestruction ? 0.02f : 0.1f) / SharedConstants.TICKS_PER_SECOND;
    }

    @Override
    protected void onChanged(final @Nullable Entity breaker,
            final BlockDestructionData oldDestructionData,
            final BlockDestructionData newDestructionData) {
        super.onChanged(breaker, oldDestructionData, newDestructionData);
        if (!newDestructionData.isDamaged() || newDestructionData.isBroken()) {
            this.craterDestruction.remove(newDestructionData.pos().asLong());
        }
    }
}
