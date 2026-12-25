package dev.nekotune.slashed.common;

import java.util.Set;

import dev.nekotune.platform_api.api.ModDependency;
import dev.nekotune.platform_api.common.core.Enums.Loader;

public final class SlashedDependencies {

    public static final ModDependency FARMERS_DELIGHT = new ModDependency(
            "farmersdelight", Set.of(Loader.FABRIC, Loader.NEOFORGE));

    public static final ModDependency SPEAR_FISHING = new ModDependency(
            "spearfishing", Set.of(Loader.FABRIC, Loader.NEOFORGE));

    private SlashedDependencies() {
    }
}
