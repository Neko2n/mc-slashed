package nekotune.minecraft.slashed;

import nekotune.minecraft.slashed.common.SlashedConfig;
import nekotune.minecraft.slashed.common.core.bridge.ClientBridges;
import nekotune.minecraft.slashed.common.core.bridge.ClientBridges.NotifyBlockAttackBridgePayload;
import nekotune.minecraft.slashed.common.core.event.PlayerDestructionActionEvent;
import nekotune.minecraft.slashed.common.Slashed;
import net.minecraft.network.protocol.game.ServerboundPlayerActionPacket;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.neoforge.common.CommonHooks;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;

@Mod(Slashed.MOD_ID)
public class Slashed$NeoForge {

    public Slashed$NeoForge(final IEventBus eventBus, final ModContainer container) {
        container.registerConfig(ModConfig.Type.COMMON, SlashedConfig.SPEC);

        PlayerDestructionActionEvent.subscribe((event) -> {
            final PlayerInteractEvent.LeftClickBlock neoforgeEvent = CommonHooks.onLeftClickBlock(
                    event.player, event.blockPos, event.blockFace,
                    ServerboundPlayerActionPacket.Action.START_DESTROY_BLOCK);
            if (!neoforgeEvent.isCanceled() && !neoforgeEvent.getUseItem().isFalse()) {
                event.setUseBlocks(!neoforgeEvent.getUseBlock().isFalse());
                return;
            }
            event.setCanceled(true);
            if (event.level.isClientSide())
                ClientBridges.NOTIFY_BLOCK_ATTACK.post(
                        new NotifyBlockAttackBridgePayload(event.blockPos, event.blockFace));
        });

        Slashed.init();
    }
}
