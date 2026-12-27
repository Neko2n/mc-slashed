package nekotune.minecraft.slashed.client;

import com.terraformersmc.modmenu.api.ConfigScreenFactory;
import com.terraformersmc.modmenu.api.ModMenuApi;

import nekotune.minecraft.slashed.common.Slashed;
import net.minecraft.client.gui.screens.Screen;
import net.neoforged.neoforge.client.gui.ConfigurationScreen;

public final class ModMenuApiImpl implements ModMenuApi {

    @Override
    public ConfigScreenFactory<?> getModConfigScreenFactory() {
        return (final Screen modMenu) -> new ConfigurationScreen(Slashed.MOD_ID, modMenu);
    }
}
