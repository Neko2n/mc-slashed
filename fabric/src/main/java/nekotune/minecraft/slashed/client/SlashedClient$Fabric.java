package nekotune.minecraft.slashed.client;

import net.fabricmc.api.ClientModInitializer;

public class SlashedClient$Fabric implements ClientModInitializer {

    @Override
    public void onInitializeClient() {
        SlashedClient.init();
    }
}
