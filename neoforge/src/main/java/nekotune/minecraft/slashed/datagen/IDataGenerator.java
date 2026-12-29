package nekotune.minecraft.slashed.datagen;

import java.util.List;
import java.util.concurrent.CompletableFuture;

import javax.annotation.Nullable;

import net.minecraft.core.HolderLookup;
import net.minecraft.data.DataProvider;
import net.minecraft.data.PackOutput;
import net.neoforged.neoforge.common.data.ExistingFileHelper;

public interface IDataGenerator {
    
    public PackOutput packOutput();

    public CompletableFuture<HolderLookup.Provider> lookupProvider();

    public @Nullable ExistingFileHelper existingFileHelper();

    public List<DataProvider> generateServerData();

    public List<DataProvider> generateClientResources();
}
