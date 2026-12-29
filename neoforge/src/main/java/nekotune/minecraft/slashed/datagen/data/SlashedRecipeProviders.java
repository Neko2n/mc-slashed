package nekotune.minecraft.slashed.datagen.data;

import java.util.List;
import javax.annotation.ParametersAreNonnullByDefault;

import nekotune.minecraft.slashed.datagen.IDataGenerator;
import nekotune.minecraft.slashed.common.core.content.registry.SlashedItems;
import net.minecraft.data.recipes.RecipeCategory;
import net.minecraft.data.recipes.RecipeOutput;
import net.minecraft.data.recipes.RecipeProvider;
import net.minecraft.data.recipes.ShapedRecipeBuilder;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.ItemLike;
import net.neoforged.neoforge.common.conditions.IConditionBuilder;

@ParametersAreNonnullByDefault
public final class SlashedRecipeProviders {

    public static List<RecipeProvider> generate(final IDataGenerator generator) {
        final var subProvider$crafting = new SlashedRecipeProviders$Crafting(generator);
        return List.of(subProvider$crafting);
    }

    public static final class SlashedRecipeProviders$Crafting extends RecipeProvider implements IConditionBuilder {

        public SlashedRecipeProviders$Crafting(final IDataGenerator generator) {
            super(generator.packOutput(), generator.lookupProvider());
        }

        @Override
        protected void buildRecipes(final RecipeOutput output) {
            final ItemLike blackShard = SlashedItems.BLACK_SHARD.get();
            ShapedRecipeBuilder.shaped(RecipeCategory.COMBAT, SlashedItems.DAGGER.get())
                    .define('#', blackShard)
                    .define('I', Items.BLAZE_ROD)
                    .pattern("#")
                    .pattern("I")
                    .unlockedBy(getHasName(blackShard), has(blackShard))
                    .save(output);
        }
    }

    private SlashedRecipeProviders() {
    }
}
