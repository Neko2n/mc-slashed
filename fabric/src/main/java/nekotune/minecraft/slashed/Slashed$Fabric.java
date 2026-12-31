package nekotune.minecraft.slashed;

import nekotune.minecraft.slashed.common.SlashedConfig;
import nekotune.minecraft.slashed.common.core.bridge.ClientBridges;
import nekotune.minecraft.slashed.common.core.bridge.ClientBridges.NotifyBlockAttackBridgePayload;
import nekotune.minecraft.slashed.common.core.event.PlayerDestructionActionEvent;
import nekotune.minecraft.slashed.common.Slashed;
import fuzs.forgeconfigapiport.fabric.api.neoforge.v4.NeoForgeConfigRegistry;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.event.player.AttackBlockCallback;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.neoforged.fml.config.ModConfig;

public class Slashed$Fabric implements ModInitializer {

    @Override
    public void onInitialize() {
        NeoForgeConfigRegistry.INSTANCE.register(Slashed.MOD_ID, ModConfig.Type.COMMON, SlashedConfig.SPEC);

        PlayerDestructionActionEvent.subscribe((event) -> {
            final InteractionResult result = AttackBlockCallback.EVENT.invoker()
                    .interact(event.player, event.level, InteractionHand.MAIN_HAND, event.blockPos, event.blockFace);
            if (result == InteractionResult.PASS)
                return;
            event.setCanceled(true);
            if (event.level.isClientSide() && result.consumesAction())
                ClientBridges.NOTIFY_BLOCK_ATTACK.post(
                        new NotifyBlockAttackBridgePayload(event.blockPos, event.blockFace));
        });

        Slashed.init();
    }
}
