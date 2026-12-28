package nekotune.minecraft.slashed.common.core.content.data;

import nekotune.minecraft.slashed.common.Slashed;
import nekotune.minecraft.slashed.common.core.definition.WeaponType;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;

public final class SlashedWeaponTypes {

    public static final ResourceKey<WeaponType> BASIC = key("basic");
    public static final ResourceKey<WeaponType> SWORD = key("sword");
    public static final ResourceKey<WeaponType> KNIFE = key("knife");
    public static final ResourceKey<WeaponType> DAGGER = key("dagger");
    public static final ResourceKey<WeaponType> HEAVY = key("heavy");
    public static final ResourceKey<WeaponType> HEAVY_SWORD = key("heavy_sword");
    public static final ResourceKey<WeaponType> SPEAR = key("spear");
    public static final ResourceKey<WeaponType> TRIDENT = key("trident");
    public static final ResourceKey<WeaponType> DRILL = key("drill");

    private static ResourceKey<WeaponType> key(final String name) {
        return ResourceKey.create(WeaponType.DYNAMIC_REGISTRY_KEY,
                ResourceLocation.fromNamespaceAndPath(Slashed.MOD_ID, name));
    }

    private SlashedWeaponTypes() {
    }
}
