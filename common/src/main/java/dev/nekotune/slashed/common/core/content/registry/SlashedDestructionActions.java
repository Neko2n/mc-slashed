package dev.nekotune.slashed.common.core.content.registry;

import java.util.function.Supplier;

import dev.nekotune.persistent_destruction.api.PersistentDestructionAPI;
import dev.nekotune.persistent_destruction.common.core.content.IDestructionAction;
import dev.nekotune.platform_api.api.Platform;
import dev.nekotune.platform_api.common.core.AbstractRegistryProvider;
import dev.nekotune.slashed.common.Slashed;
import dev.nekotune.slashed.common.core.content.destruction.SingleBlockDestructionAction;
import dev.nekotune.slashed.common.core.content.destruction.CraterDestructionAction;
import dev.nekotune.slashed.common.core.content.destruction.VanillaDestructionAction;

public final class SlashedDestructionActions {

    public static final AbstractRegistryProvider<IDestructionAction> DESTRUCTION_ACTIONS = Platform.get()
            .openRegistry(Slashed.MOD_ID, () -> PersistentDestructionAPI.Registries.DESTRUCTION_ACTIONS);

    public static final Supplier<VanillaDestructionAction> VANILLA = DESTRUCTION_ACTIONS
            .define("vanilla", () -> VanillaDestructionAction.INSTANCE);

    public static final Supplier<SingleBlockDestructionAction> SINGLE_BLOCK = DESTRUCTION_ACTIONS
            .define("single_block", () -> new SingleBlockDestructionAction());

    public static final Supplier<CraterDestructionAction> CRATER_SMALL = DESTRUCTION_ACTIONS
            .define("crater_small", () -> new CraterDestructionAction(1));

    public static final Supplier<CraterDestructionAction> CRATER_LARGE = DESTRUCTION_ACTIONS
            .define("crater_large", () -> new CraterDestructionAction(3));

    private SlashedDestructionActions() {
    }
}
