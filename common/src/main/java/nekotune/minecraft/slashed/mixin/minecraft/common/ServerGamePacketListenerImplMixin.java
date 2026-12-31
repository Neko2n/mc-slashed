package nekotune.minecraft.slashed.mixin.minecraft.common;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;

import nekotune.minecraft.slashed.common.core.extension.player.SlashedPlayer_;
import net.minecraft.network.protocol.game.ServerboundPlayerActionPacket;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.network.ServerGamePacketListenerImpl;

@Mixin(ServerGamePacketListenerImpl.class)
public abstract class ServerGamePacketListenerImplMixin {
    
    @Shadow
    public ServerPlayer player;

    @WrapMethod(method = "handlePlayerAction")
    private void slashed$swapRealOffhand(final ServerboundPlayerActionPacket packet,
            final Operation<Void> original) {
        if (packet.getAction() == ServerboundPlayerActionPacket.Action.SWAP_ITEM_WITH_OFFHAND
                && this.player.server.isSameThread()) {
            SlashedPlayer_.get(this.player).withRealOffhand(() -> original.call(packet));
        } else {
            original.call(packet);
        }
    }
}