package dev.nekotune.slashed;

import dev.nekotune.slashed.common.SlashedConfig;
import dev.nekotune.slashed.common.Slashed;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.config.ModConfig;

@Mod(Slashed.MOD_ID)
public class Slashed$NeoForge {

    public Slashed$NeoForge(final IEventBus eventBus, final ModContainer container) {
        container.registerConfig(ModConfig.Type.COMMON, SlashedConfig.SPEC);
        Slashed.init();
    }
}
