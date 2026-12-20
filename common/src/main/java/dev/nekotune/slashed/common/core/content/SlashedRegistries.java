package dev.nekotune.slashed.common.core.content;

import dev.nekotune.slashed.common.core.definition.HitEffect;
import dev.nekotune.slashed.common.core.definition.SwingEffect;
import dev.nekotune.platform.Platform;
import net.minecraft.core.Registry;

public final class SlashedRegistries {

    public static final Registry<SwingEffect> SWING_EFFECTS = Platform.get()
            .createRegistry(SwingEffect.REGISTRY_KEY);
            
    public static final Registry<HitEffect> HIT_EFFECTS = Platform.get()
            .createRegistry(HitEffect.REGISTRY_KEY);
    
    private SlashedRegistries() {
    }
}
