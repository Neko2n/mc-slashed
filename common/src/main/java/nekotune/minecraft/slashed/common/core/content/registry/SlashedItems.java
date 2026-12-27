package nekotune.minecraft.slashed.common.core.content.registry;

import java.util.function.Supplier;

import nekotune.minecraft.slashed.common.Slashed;
import nekotune.minecraft.slashed.common.core.definition.item.ChainsawItem;
import nekotune.minecraft.slashed.common.core.definition.item.DaggerItem;
import nekotune.minecraft.slashed.common.core.definition.item.DrillItem;
import nekotune.minecraft.platform_api.api.Platform;
import nekotune.minecraft.platform_api.common.core.AbstractRegistryProvider;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.Tiers;

/**
 * Items registry for {@link Slashed}
 */
public final class SlashedItems {

    public static final AbstractRegistryProvider<Item> ITEMS = Platform.get()
            .openRegistry(Slashed.MOD_ID, () -> BuiltInRegistries.ITEM);

    public static final Supplier<Item> BLACK_SHARD;
    public static final Supplier<DaggerItem> DAGGER;
    public static final Supplier<DrillItem> DRILL;
    public static final Supplier<ChainsawItem> CHAINSAW;

    static {
        final Item.Properties blackShardProperties = new Item.Properties()
                .fireResistant()
                .rarity(Rarity.UNCOMMON);
        BLACK_SHARD = ITEMS.define("black_shard",
                () -> new Item(blackShardProperties));
        DAGGER = ITEMS.define("dagger",
                () -> new DaggerItem(Tiers.DIAMOND, blackShardProperties
                        .attributes(DaggerItem.createAttributes(2.5f, -1.8f))));
        DRILL = ITEMS.define("drill",
                () -> new DrillItem(Tiers.DIAMOND, new Item.Properties()));
        CHAINSAW = ITEMS.define("chainsaw",
                () -> new ChainsawItem(Tiers.DIAMOND, new Item.Properties()));
    }

    private SlashedItems() {
    }
}
