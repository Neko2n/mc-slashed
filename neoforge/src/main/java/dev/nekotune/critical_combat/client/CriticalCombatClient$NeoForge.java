package dev.nekotune.slashed.client;

import dev.nekotune.slashed.common.Slashed;
import dev.nekotune.platform.client.ClientPlatform;
import dev.nekotune.platform.client.ClientPlatformHelper$NeoForge;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.client.gui.ConfigurationScreen;
import net.neoforged.neoforge.client.gui.IConfigScreenFactory;

@Mod(value = Slashed.MOD_ID, dist = Dist.CLIENT)
public class SlashedClient$NeoForge {

    public SlashedClient$NeoForge(final IEventBus eventBus, final ModContainer container) {
        container.registerExtensionPoint(IConfigScreenFactory.class, ConfigurationScreen::new);
        ClientPlatform.init(new ClientPlatformHelper$NeoForge());
        SlashedClient.init();
    }
}
