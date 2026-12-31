package nekotune.minecraft.slashed.client.bridge;

import javax.annotation.Nullable;

import nekotune.minecraft.slashed.client.logic.effects.CrackParticlesLogic;
import nekotune.minecraft.slashed.common.core.bridge.ClientBridges;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.network.protocol.game.ServerboundPlayerActionPacket;

public final class ClientBridgeHandlers {

    public static void subscribeAll() {

        ClientBridges.ADD_CRACK_PARTICLES.subscribe(particles -> {
            for (int i = 0; i < particles.amount(); i++)
                CrackParticlesLogic.addCrackParticles(particles.blockPos(), particles.blockFace());
        });

        ClientBridges.NOTIFY_BLOCK_ATTACK.subscribe(attack -> {
            final @Nullable ClientPacketListener connection = Minecraft.getInstance().getConnection();
            if (connection == null)
                return;
            connection.send(new ServerboundPlayerActionPacket(
                    ServerboundPlayerActionPacket.Action.START_DESTROY_BLOCK,
                    attack.blockPos(), attack.blockFace()));
            connection.send(new ServerboundPlayerActionPacket(
                    ServerboundPlayerActionPacket.Action.ABORT_DESTROY_BLOCK,
                    attack.blockPos(), attack.blockFace()));
        });
    }

    private ClientBridgeHandlers() {
    }
}
