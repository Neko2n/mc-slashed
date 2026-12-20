package dev.nekotune.slashed.common.core.content.registry.custom;

import java.util.function.Supplier;

import dev.nekotune.slashed.common.core.definition.HitEffect;
import dev.nekotune.slashed.common.util.Effect;
import dev.nekotune.slashed.common.Slashed;
import dev.nekotune.platform_api.api.Platform;
import dev.nekotune.platform_api.common.core.AbstractRegistryProvider;
import dev.nekotune.slashed.common.core.content.SlashedRegistries;
import dev.nekotune.slashed.common.core.content.registry.SlashedSoundEvents;

public final class SlashedHitEffects {

    public static final AbstractRegistryProvider<HitEffect> HIT_EFFECTS = Platform.get()
            .openRegistry(Slashed.MOD_ID, () -> SlashedRegistries.HIT_EFFECTS);

    public static final Supplier<HitEffect> CUT = HIT_EFFECTS.define("cut", () -> new HitEffect(
            new Effect<>(
                    null,
                    new Effect.Sound(SlashedSoundEvents.CUT, 0.25f, 1f, 0.1f))));

    public static final Supplier<HitEffect> SMALL_CUT = HIT_EFFECTS.define("small_cut", () -> new HitEffect(
            new Effect<>(
                    null,
                    new Effect.Sound(SlashedSoundEvents.SMALL_CUT, 0.25f, 1.4f, 0.2f))));

    public static final Supplier<HitEffect> SPEAR_STAB = HIT_EFFECTS.define("spear_stab", () -> new HitEffect(
            new Effect<>(
                    null,
                    new Effect.Sound(SlashedSoundEvents.SPEAR_STAB, 1f, 1f, 0.1f))));

    private SlashedHitEffects() {
    }
}
