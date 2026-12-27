package dev.nekotune.slashed.common.core.content.registry.custom;

import java.util.function.Supplier;

import javax.annotation.Nullable;

import dev.nekotune.platform_api.api.Platform;
import dev.nekotune.platform_api.common.core.AbstractRegistryProvider;
import dev.nekotune.slashed.common.Slashed;
import dev.nekotune.slashed.common.core.definition.CritCondition;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.Attributes;

public final class SlashedCritConditions {

    public static final AbstractRegistryProvider<CritCondition> CRIT_CONDITIONS = Platform.get()
            .openRegistry(Slashed.MOD_ID, () -> SlashedRegistries.CRIT_CONDITIONS);

    public static final Supplier<CritCondition> FALLING = CRIT_CONDITIONS
            .define("falling", () -> new CritCondition.Builder()
                    .standard()
                    .condition((player, target) -> player.fallDistance > 0.0f
                            && !player.onGround()
                            && !player.onClimbable()
                            && !player.isInWater()
                            && !player.isPassenger())
                    .build());

    public static final Supplier<CritCondition> PROXIMITY = CRIT_CONDITIONS
            .define("proximity", () -> new CritCondition.Builder()
                    .standard()
                    .condition((player, target) -> {
                        final @Nullable AttributeInstance interactRange = player
                                .getAttribute(Attributes.ENTITY_INTERACTION_RANGE);
                        if (interactRange == null)
                            return false;
                        final double range = interactRange.getValue() / 2.0;
                        final double dist = target.getBoundingBox().distanceToSqr(player.getEyePosition());
                        return !player.isPassenger()
                                && dist <= range * range;
                    })
                    .build());

    public static final Supplier<CritCondition> SPRINTING = CRIT_CONDITIONS
            .define("sprinting", () -> new CritCondition.Builder()
                    .standard()
                    .condition((player, target) -> player.isSprinting()
                            && !player.onClimbable()
                            && !player.isInWater()
                            && !player.isPassenger())
                    .build());

    public static final Supplier<CritCondition> NEVER = CRIT_CONDITIONS
            .define("never", () -> new CritCondition.Builder()
                    .condition((player, target) -> false)
                    .build());

    private SlashedCritConditions() {
    }
}
