package nekotune.minecraft.slashed.common.core.content.registry;

import java.util.function.Supplier;

import nekotune.minecraft.cracked_api.api.CrackedAPI;
import nekotune.minecraft.cracked_api.common.core.content.IDestructionAction;
import nekotune.minecraft.platform_api.api.Platform;
import nekotune.minecraft.platform_api.common.core.AbstractRegistryProvider;
import nekotune.minecraft.slashed.common.Slashed;
import nekotune.minecraft.slashed.common.core.definition.destruction.SingleBlockDestructionAction;
import nekotune.minecraft.slashed.common.core.definition.destruction.CraterDestructionAction;
import nekotune.minecraft.slashed.common.core.definition.destruction.VanillaDestructionAction;

public final class SlashedDestructionActions {

    public static final AbstractRegistryProvider<IDestructionAction> DESTRUCTION_ACTIONS = Platform.get()
            .openRegistry(Slashed.MOD_ID, () -> CrackedAPI.Registries.DESTRUCTION_ACTIONS);

    public static final Supplier<VanillaDestructionAction> VANILLA = DESTRUCTION_ACTIONS
            .define("vanilla", () -> VanillaDestructionAction.INSTANCE);

    public static final Supplier<SingleBlockDestructionAction> BLOCK = DESTRUCTION_ACTIONS
            .define("block", () -> new SingleBlockDestructionAction(1f));

    public static final Supplier<SingleBlockDestructionAction> BLOCK_HEAVY = DESTRUCTION_ACTIONS
            .define("block_heavy", () -> new SingleBlockDestructionAction(2f));

    public static final Supplier<CraterDestructionAction> CRATER = DESTRUCTION_ACTIONS
            .define("crater", () -> new CraterDestructionAction(1f, 2));

    public static final Supplier<CraterDestructionAction> CRATER_HEAVY = DESTRUCTION_ACTIONS
            .define("crater_heavy", () -> new CraterDestructionAction(1.5f, 3));

    private SlashedDestructionActions() {
    }
}
