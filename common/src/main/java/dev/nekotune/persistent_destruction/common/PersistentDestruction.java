package dev.nekotune.persistent_destruction.common;

import java.util.Set;

import dev.nekotune.persistent_destruction.common.core.network.PDNetworkRegistry;
import dev.nekotune.platform.Platform;
import dev.nekotune.platform.Platform.ModDependency;

public final class PersistentDestruction {
    public static final String MOD_ID = "persistent_destruction";

    public static void init() {
        PDNetworkRegistry.registerPayloads();
    }

    private PersistentDestruction() {
    }

    public static final class Dependencies {

        public static final ModDependency MULTI_MINE = new ModDependency(
                "multimine", Set.of(Platform.Loader.NEOFORGE));

        private Dependencies() {
        }
    }
}
