package dev.nekotune.persistent_destruction.mixin.plugin;

import dev.nekotune.persistent_destruction.common.PersistentDestruction;
import net.neoforged.fml.loading.LoadingModList;

public final class MultiMineMixinPlugin extends AbstractConditionalMixinPlugin {

    @Override
    public boolean condition() {
        return LoadingModList.get().getModFileById(PersistentDestruction.Dependencies.MULTI_MINE.modId()) != null;
    }
}
