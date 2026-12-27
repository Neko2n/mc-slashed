package nekotune.minecraft.slashed.common.integration.spearfishing;

import dev.nekotune.spearfishing.shared.definition.item.tool.SpearItem;
import net.minecraft.world.item.Item;

public final class SlashedSpearFishingIntegration {

    public static boolean isSpear(final Item item) {
        return item instanceof SpearItem;
    }

    private SlashedSpearFishingIntegration() {
    }
}
