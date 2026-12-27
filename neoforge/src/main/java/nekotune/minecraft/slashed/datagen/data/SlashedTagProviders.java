package nekotune.minecraft.slashed.datagen.data;

import java.util.List;
import java.util.concurrent.CompletableFuture;

import javax.annotation.ParametersAreNonnullByDefault;

import nekotune.minecraft.slashed.common.Slashed;
import nekotune.minecraft.slashed.datagen.DataGenerator;
import nekotune.minecraft.slashed.common.core.content.registry.SlashedItems;
import nekotune.minecraft.slashed.common.core.content.registry.tags.SlashedBlockTags;
import nekotune.minecraft.slashed.common.core.content.registry.tags.SlashedItemTags;
import net.minecraft.core.HolderLookup.Provider;
import net.minecraft.data.tags.ItemTagsProvider;
import net.minecraft.data.tags.TagsProvider;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;
import net.neoforged.neoforge.common.data.BlockTagsProvider;

@ParametersAreNonnullByDefault
public final class SlashedTagProviders {

    public static List<TagsProvider<?>> generate(final DataGenerator generator) {
        final var subProvider$Block = new SlashedTagsProvider$Block(generator);
        final var subProvider$Item = new SlashedTagsProvider$Item(generator, subProvider$Block.contentsGetter());
        return List.of(subProvider$Block, subProvider$Item);
    }

    protected static final class SlashedTagsProvider$Block extends BlockTagsProvider {

        public SlashedTagsProvider$Block(final DataGenerator generator) {
            super(generator.packOutput(), generator.lookupProvider(), Slashed.MOD_ID,
                    generator.existingFileHelper());
        }

        @Override
        protected void addTags(final Provider provider) {

            tag(SlashedBlockTags.MINEABLE_WITH_CHAINSAW)
                    .addTag(BlockTags.MINEABLE_WITH_AXE);
                    
            tag(SlashedBlockTags.MINEABLE_WITH_DRILL)
                    .addTag(BlockTags.MINEABLE_WITH_PICKAXE)
                    .addTag(BlockTags.MINEABLE_WITH_SHOVEL);
        }
    }

    protected static final class SlashedTagsProvider$Item extends ItemTagsProvider {

        public SlashedTagsProvider$Item(final DataGenerator generator, final CompletableFuture<TagLookup<Block>> blockTags) {
            super(generator.packOutput(), generator.lookupProvider(), blockTags, Slashed.MOD_ID,
                    generator.existingFileHelper());
        }

        @Override
        protected void addTags(final Provider provider) {

            tag(SlashedItemTags.PIERCES_ARMOR)
                    .addTag(ItemTags.PICKAXES);

            tag(SlashedItemTags.TWO_HANDED)
                    .add(Items.MACE);

            tag(SlashedItemTags.UPWARDS_KNOCKBACK)
                    .addTag(ItemTags.SHOVELS);

            tag(ItemTags.SHARP_WEAPON_ENCHANTABLE)
                    .add(SlashedItems.DAGGER.get());
        }
    }

    private SlashedTagProviders() {
    }
}
