package nekotune.minecraft.slashed.common.core.content.registry.tags;

import nekotune.minecraft.slashed.common.Slashed;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.block.Block;

public final class SlashedBlockTags {

    public static final TagKey<Block> MINEABLE_WITH_DRILL = define("mineable_with_drill");

    public static final TagKey<Block> MINEABLE_WITH_CHAINSAW = define("mineable_with_chainsaw");

    private static TagKey<Block> define(final String name) {
        return TagKey.create(Registries.BLOCK, ResourceLocation.fromNamespaceAndPath(Slashed.MOD_ID, name));
    }

    private SlashedBlockTags() {
    }
}
