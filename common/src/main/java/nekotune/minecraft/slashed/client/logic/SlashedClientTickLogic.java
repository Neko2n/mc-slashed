package nekotune.minecraft.slashed.client.logic;

import nekotune.minecraft.slashed.client.logic.player.ClientPlayerTickLogic;
import net.minecraft.client.Minecraft;

public final class SlashedClientTickLogic {

    public static void run() {
        final Minecraft mc = Minecraft.getInstance();
        if (mc.player != null) {
            ClientPlayerTickLogic.run();
        }
    }

    private SlashedClientTickLogic() {
    }
}
