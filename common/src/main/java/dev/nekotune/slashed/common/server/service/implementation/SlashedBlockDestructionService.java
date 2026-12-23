package dev.nekotune.slashed.common.server.service.implementation;

import javax.annotation.Nullable;

import dev.nekotune.persistent_destruction.common.core.BlockDestructionData;
import dev.nekotune.persistent_destruction.common.server.service.implementation.IntegratedBlockDestructionService;
import dev.nekotune.slashed.common.core.content.AttackType;
import it.unimi.dsi.fastutil.longs.Long2ObjectMap;
import it.unimi.dsi.fastutil.longs.Long2ObjectOpenHashMap;
import net.minecraft.SharedConstants;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;

public final class SlashedBlockDestructionService extends IntegratedBlockDestructionService {

    private final Long2ObjectMap<AttackType> destructionAttackSources = new Long2ObjectOpenHashMap<>();

    public SlashedBlockDestructionService(final ServerLevel level) {
        super(level);
    }

    @Override
    protected int regenDelayTicks(final BlockDestructionData target) {
        final AttackType attackSourceType = this.destructionAttackSources
                .getOrDefault(target.pos().asLong(), AttackType.COOLDOWN);
        return switch (attackSourceType) {
            case CHARGE -> 200;
            case COOLDOWN -> 100;
            default -> 40;
        };
    }

    @Override
    protected float regenPerTick(final BlockDestructionData target) {
        final AttackType attackSourceType = this.destructionAttackSources
                .getOrDefault(target.pos().asLong(), AttackType.COOLDOWN);
        return switch (attackSourceType) {
            case CHARGE -> 0.02f / SharedConstants.TICKS_PER_SECOND;
            case COOLDOWN -> 0.1f / SharedConstants.TICKS_PER_SECOND;
            default -> 0.1f / SharedConstants.TICKS_PER_SECOND;
        };
    }

    @Override
    protected void onChanged(final @Nullable Entity breaker,
            final BlockDestructionData oldDestructionData,
            final BlockDestructionData newDestructionData) {
        super.onChanged(breaker, oldDestructionData, newDestructionData);
        if (!newDestructionData.isDamaged() || newDestructionData.isBroken()) {
            this.destructionAttackSources.remove(newDestructionData.pos().asLong());
        }
    }
}
