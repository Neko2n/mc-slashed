package nekotune.minecraft.slashed.client.logic;

import nekotune.minecraft.slashed.client.extension.debug.SlashedDebugRenderer_;
import nekotune.minecraft.slashed.client.logic.player.ClientPlayerTickLogic;
import nekotune.minecraft.slashed.mixin.minecraft.client.MinecraftMixin;
import net.minecraft.client.Minecraft;

/**
 * @see MinecraftMixin#slashed$tickClient
 */
public final class SlashedClientTickLogic {

    public static void run() {
        final Minecraft mc = Minecraft.getInstance();
        if (mc.player != null) {
            ClientPlayerTickLogic.run();
        }
        SlashedDebugRenderer_.get(mc.debugRenderer).tick();
    }

    private SlashedClientTickLogic() {
    }
}
