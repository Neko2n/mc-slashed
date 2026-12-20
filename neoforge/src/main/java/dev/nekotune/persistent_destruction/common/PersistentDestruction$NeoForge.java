package dev.nekotune.persistent_destruction.common;

import dev.nekotune.persistent_destruction.common.api.PersistentDestructionAPI;
import dev.nekotune.persistent_destruction.common.server.service.implementation.MultiMineBlockDestructionService;

public final class PersistentDestruction$NeoForge {

    public static void init() {
        if (PersistentDestruction.Dependencies.MULTI_MINE.isLoaded()) {
            PersistentDestructionAPI.useDestructionService(MultiMineBlockDestructionService::new);
        }
    }

    private PersistentDestruction$NeoForge() {
    }
}
