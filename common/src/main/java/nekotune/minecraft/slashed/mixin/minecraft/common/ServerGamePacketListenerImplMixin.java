package nekotune.minecraft.slashed.mixin.minecraft.common;

import javax.annotation.ParametersAreNonnullByDefault;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;

import nekotune.minecraft.slashed.common.core.extension.player.SlashedPlayer_;
import net.minecraft.network.protocol.game.ServerboundInteractPacket;
import net.minecraft.network.protocol.game.ServerboundPlayerActionPacket;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.network.ServerGamePacketListenerImpl;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

@ParametersAreNonnullByDefault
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

    @WrapOperation(method = "handleInteract", at = @At(value = "INVOKE", target = "Lnet/minecraft/server/level/ServerPlayer;canInteractWithEntity(Lnet/minecraft/world/phys/AABB;D)Z"))
    private boolean slashed$extendAttackReach(final ServerPlayer player, final AABB box,
            final double distance, final Operation<Boolean> original,
            final ServerboundInteractPacket packet) {
        final var reader = new InteractPacketReader();
        packet.dispatch(reader);
        final double maxDistance = reader.isAttack()
                ? distance + Math.max(0D,
                        SlashedPlayer_.get(player).getMaxAttackReach(0D) - player.entityInteractionRange())
                : distance;
        return original.call(player, box, maxDistance);
    }

    private static final class InteractPacketReader implements ServerboundInteractPacket.Handler {

        private boolean isAttack = false;

        public boolean isAttack() {
            return this.isAttack;
        }

        @Override
        public void onInteraction(final InteractionHand hand) {
        }

        @Override
        public void onInteraction(final InteractionHand hand, final Vec3 location) {
            this.onInteraction(hand);
        }

        @Override
        public void onAttack() {
            this.isAttack = true;
        }
    }
}