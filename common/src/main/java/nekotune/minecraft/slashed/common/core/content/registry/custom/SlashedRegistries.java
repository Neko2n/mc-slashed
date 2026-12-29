package nekotune.minecraft.slashed.common.core.content.registry.custom;

import nekotune.minecraft.slashed.common.core.definition.CritCondition;
import nekotune.minecraft.slashed.common.core.definition.effect.HitEffect;
import nekotune.minecraft.slashed.common.core.definition.effect.SwingEffect;
import nekotune.minecraft.slashed.common.Slashed;
import nekotune.minecraft.platform_api.api.Platform;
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
