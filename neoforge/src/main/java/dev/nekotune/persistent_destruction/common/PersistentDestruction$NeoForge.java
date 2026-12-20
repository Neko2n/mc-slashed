package dev.nekotune.persistent_destruction.common;

import dev.nekotune.persistent_destruction.common.server.extension.PDServerLevel_;
import dev.nekotune.persistent_destruction.common.server.service.implementation.MultiMineBlockDestructionService;

public final class PersistentDestruction$NeoForge {

    public static void init() {
        if (PersistentDestruction.Dependencies.MULTI_MINE.isLoaded()) {
            PDServerLevel_.blockDestructionServiceFactory = MultiMineBlockDestructionService::new;
        }
    }

    private PersistentDestruction$NeoForge() {
    }
}
