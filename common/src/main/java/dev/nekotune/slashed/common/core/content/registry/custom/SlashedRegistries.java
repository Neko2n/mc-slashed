package dev.nekotune.slashed.common.core.content.registry.custom;

import dev.nekotune.slashed.common.core.definition.HitEffect;
import dev.nekotune.slashed.common.core.definition.CritCondition;
import dev.nekotune.slashed.common.core.definition.SwingEffect;
import dev.nekotune.slashed.common.Slashed;
import dev.nekotune.platform_api.api.Platform;
import net.minecraft.core.Registry;

public final class SlashedRegistries {

    public static final Registry<SwingEffect> SWING_EFFECTS = Platform.get()
            .createRegistry(Slashed.MOD_ID, SwingEffect.REGISTRY_KEY);
            
    public static final Registry<HitEffect> HIT_EFFECTS = Platform.get()
            .createRegistry(Slashed.MOD_ID, HitEffect.REGISTRY_KEY);

    public static final Registry<CritCondition> CRIT_CONDITIONS = Platform.get()
            .createRegistry(Slashed.MOD_ID, CritCondition.REGISTRY_KEY);
    
    private SlashedRegistries() {
    }
}
