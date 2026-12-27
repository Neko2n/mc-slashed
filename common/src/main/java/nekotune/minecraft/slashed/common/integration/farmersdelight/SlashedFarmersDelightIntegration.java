package nekotune.minecraft.slashed.common.integration.farmersdelight;

import net.minecraft.world.item.Item;

import vectorwing.farmersdelight.common.item.KnifeItem;

public final class SlashedFarmersDelightIntegration {

    public static boolean isKnife(final Item item) {
        return item instanceof KnifeItem;
    }

    private SlashedFarmersDelightIntegration() {
    }
}
