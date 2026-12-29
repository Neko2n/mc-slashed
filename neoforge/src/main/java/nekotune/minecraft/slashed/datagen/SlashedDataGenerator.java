package nekotune.minecraft.slashed.datagen;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CompletableFuture;

import javax.annotation.Nullable;

import nekotune.minecraft.slashed.datagen.assets.SlashedItemModelProvider;
import nekotune.minecraft.slashed.datagen.assets.lang.SlashedLanguageProvider$en_us;
import nekotune.minecraft.slashed.datagen.assets.model.SlashedWeaponTypeModelProvider;
import nekotune.minecraft.slashed.datagen.assets.model.animation.SlashedArmPoseAnimationProvider;
import nekotune.minecraft.slashed.datagen.data.SlashedRecipeProviders;
import nekotune.minecraft.slashed.datagen.data.SlashedTagProviders;
import nekotune.minecraft.slashed.datagen.data.SlashedWeaponTypeProvider;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.DataProvider;
import net.minecraft.data.PackOutput;
import net.neoforged.neoforge.common.data.ExistingFileHelper;

public record SlashedDataGenerator(PackOutput packOutput,
        CompletableFuture<HolderLookup.Provider> lookupProvider,
        @Nullable ExistingFileHelper existingFileHelper) implements IDataGenerator {

    public List<DataProvider> generateServerData() {
        final List<DataProvider> providers = new ArrayList<>();
        providers.addAll(SlashedTagProviders.generate(this));
        providers.addAll(SlashedRecipeProviders.generate(this));
        providers.add(new SlashedWeaponTypeProvider(this));
        return providers;
    }

    public List<DataProvider> generateClientResources() {
        final List<DataProvider> providers = new ArrayList<>();
        providers.add(new SlashedItemModelProvider(this));
        providers.add(new SlashedArmPoseAnimationProvider(this));
        providers.add(new SlashedWeaponTypeModelProvider(this));
        providers.add(new SlashedLanguageProvider$en_us(this));
        return providers;
    }
}