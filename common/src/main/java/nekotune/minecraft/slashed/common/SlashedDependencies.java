package nekotune.minecraft.slashed.common;

import java.util.Set;

import nekotune.minecraft.platform_api.api.ModDependency;
import nekotune.minecraft.platform_api.common.core.Enums.Loader;

public final class SlashedDependencies {

    public static final ModDependency FARMERS_DELIGHT = new ModDependency(
            "farmersdelight", Set.of(Loader.FABRIC, Loader.NEOFORGE));

    public static final ModDependency SPEAR_FISHING = new ModDependency(
            "spearfishing", Set.of(Loader.FABRIC, Loader.NEOFORGE));

    public static final ModDependency RELIABLE_GLIDERS = new ModDependency(
            "reliable_gliders", Set.of(Loader.FABRIC, Loader.NEOFORGE));

    private SlashedDependencies() {
    }
}
