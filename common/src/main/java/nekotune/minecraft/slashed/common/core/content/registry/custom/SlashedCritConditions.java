package nekotune.minecraft.slashed.common.core.content.registry.custom;

import java.util.function.Supplier;

import javax.annotation.Nullable;

import nekotune.minecraft.platform_api.api.Platform;
import nekotune.minecraft.platform_api.common.core.AbstractRegistryProvider;
import nekotune.minecraft.slashed.common.Slashed;
import nekotune.minecraft.slashed.common.core.definition.CritCondition;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.Attributes;

public final class SlashedCritConditions {

    public static final AbstractRegistryProvider<CritCondition> CRIT_CONDITIONS = Platform.get()
            .openRegistry(Slashed.MOD_ID, () -> SlashedRegistries.CRIT_CONDITIONS.registry);

    public static final Supplier<CritCondition> FALLING = CRIT_CONDITIONS
            .define("falling", () -> new CritCondition.Builder()
                    .standard()
                    .condition((player, target, hand) -> player.fallDistance > 0.0f
                            && !player.onGround()
                            && !player.onClimbable()
                            && !player.isInWater()
                            && !player.isPassenger())
                    .build());

    public static final Supplier<CritCondition> PROXIMITY = CRIT_CONDITIONS
            .define("proximity", () -> new CritCondition.Builder()
                    .standard()
                    .condition((player, target, hand) -> {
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
                    .condition((player, target, hand) -> player.isSprinting()
                            && !player.onClimbable()
                            && !player.isInWater()
                            && !player.isPassenger())
                    .build());

    public static final Supplier<CritCondition> NEVER = CRIT_CONDITIONS
            .define("never", () -> new CritCondition.Builder()
                    .condition((player, target, hand) -> false)
                    .build());

    private SlashedCritConditions() {
    }
}
