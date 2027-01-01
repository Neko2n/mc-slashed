package nekotune.minecraft.slashed.common.core.content.data;

import java.util.HashSet;
import java.util.Set;

import nekotune.minecraft.slashed.common.Slashed;
import nekotune.minecraft.slashed.common.core.definition.WeaponType;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;

public final class SlashedWeaponTypes {
    
    private static final HashSet<ResourceKey<WeaponType>> SET = new HashSet<>();

    public static Set<ResourceKey<WeaponType>> collect() {
        return Set.copyOf(SET);
    }

    public static final ResourceKey<WeaponType> BASIC = key("basic");
    public static final ResourceKey<WeaponType> SWORD = key("sword");
    public static final ResourceKey<WeaponType> KNIFE = key("knife");
    public static final ResourceKey<WeaponType> DAGGER = key("dagger");
    public static final ResourceKey<WeaponType> HEAVY = key("heavy");
    public static final ResourceKey<WeaponType> HEAVY_SWORD = key("heavy_sword");
    public static final ResourceKey<WeaponType> SPEAR = key("spear");
    public static final ResourceKey<WeaponType> TRIDENT = key("trident");
    public static final ResourceKey<WeaponType> DRILL = key("drill");
    public static final ResourceKey<WeaponType> SHOVEL = key("shovel");
    public static final ResourceKey<WeaponType> AXE = key("axe");

    private static ResourceKey<WeaponType> key(final String name) {
        final ResourceKey<WeaponType> key = ResourceKey.create(WeaponType.DYNAMIC_REGISTRY_KEY,
                ResourceLocation.fromNamespaceAndPath(Slashed.MOD_ID, name));
        SET.add(key);
        return key;
    }

    private SlashedWeaponTypes() {
    }
}
