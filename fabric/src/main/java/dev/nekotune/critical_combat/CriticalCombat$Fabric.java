package dev.nekotune.slashed;

import dev.nekotune.slashed.common.SlashedConfig;
import dev.nekotune.slashed.common.Slashed;
import dev.nekotune.platform.Platform;
import dev.nekotune.platform.PlatformHelper$Fabric;
import fuzs.forgeconfigapiport.fabric.api.neoforge.v4.NeoForgeConfigRegistry;
import net.fabricmc.api.ModInitializer;
import net.neoforged.fml.config.ModConfig;

public class Slashed$Fabric implements ModInitializer {
    
    static {
        Platform.init(new PlatformHelper$Fabric());
    }

    @Override
    public void onInitialize() {
        NeoForgeConfigRegistry.INSTANCE.register(Slashed.MOD_ID, ModConfig.Type.COMMON, SlashedConfig.SPEC);
        Slashed.init();
    }
}
