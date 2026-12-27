package nekotune.minecraft.slashed.common.core.definition.item;

import nekotune.minecraft.slashed.common.core.content.registry.tags.SlashedBlockTags;
import net.minecraft.world.item.DiggerItem;
import net.minecraft.world.item.Tier;

public class ChainsawItem extends DiggerItem {

    public ChainsawItem(final Tier tier, final Properties properties) {
        super(tier, SlashedBlockTags.MINEABLE_WITH_CHAINSAW, properties);
    }
    
}
