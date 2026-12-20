package dev.nekotune.slashed.common.core.definition.item;

import dev.nekotune.slashed.common.core.content.registry.tags.SlashedBlockTags;
import net.minecraft.world.item.DiggerItem;
import net.minecraft.world.item.Tier;

public class ChainsawItem extends DiggerItem {

    public ChainsawItem(final Tier tier, final Properties properties) {
        super(tier, SlashedBlockTags.MINEABLE_WITH_CHAINSAW, properties);
    }
    
}
