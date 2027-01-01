package nekotune.minecraft.slashed.client.bridge;

import javax.annotation.Nullable;

import nekotune.minecraft.slashed.client.logic.effects.CrackParticlesLogic;
import nekotune.minecraft.slashed.common.core.bridge.ClientBridges;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.network.protocol.game.ServerboundPlayerActionPacket;

public final class ClientBridgeHandlers {

    public static void subscribeAll() {

        ClientBridges.ADD_CRACK_PARTICLES.subscribe(payload -> {
            for (int i = 0; i < payload.amount(); i++)
                CrackParticlesLogic.addCrackParticles(payload.blockPos(), payload.blockFace());
        });

        ClientBridges.NOTIFY_BLOCK_ATTACK.subscribe(payload -> {
            final @Nullable ClientPacketListener connection = Minecraft.getInstance().getConnection();
            if (connection == null)
                return;
            connection.send(new ServerboundPlayerActionPacket(
                    ServerboundPlayerActionPacket.Action.START_DESTROY_BLOCK,
                    payload.blockPos(), payload.blockFace()));
            connection.send(new ServerboundPlayerActionPacket(
                    ServerboundPlayerActionPacket.Action.ABORT_DESTROY_BLOCK,
                    payload.blockPos(), payload.blockFace()));
        });

        ClientBridges.PLAY_SWING_EFFECTS.subscribe(PlaySwingEffectsHandler::new);
        ClientBridges.PLAY_HIT_EFFECTS.subscribe(PlayHitEffectsHandler::new);
    }

    private ClientBridgeHandlers() {
    }
}
