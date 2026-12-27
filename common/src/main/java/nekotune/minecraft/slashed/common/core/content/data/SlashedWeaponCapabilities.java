package nekotune.minecraft.slashed.common.core.content.data;

import nekotune.minecraft.slashed.common.Slashed;
import nekotune.minecraft.slashed.common.core.definition.WeaponCapability;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;

public final class SlashedWeaponCapabilities {

    public static final ResourceKey<WeaponCapability> BASIC = key("basic");
    public static final ResourceKey<WeaponCapability> SWORD = key("sword");
    public static final ResourceKey<WeaponCapability> KNIFE = key("knife");
    public static final ResourceKey<WeaponCapability> DAGGER = key("dagger");
    public static final ResourceKey<WeaponCapability> HEAVY = key("heavy");
    public static final ResourceKey<WeaponCapability> SPEAR = key("spear");
    public static final ResourceKey<WeaponCapability> TRIDENT = key("trident");
    public static final ResourceKey<WeaponCapability> DRILL = key("drill");

    private static ResourceKey<WeaponCapability> key(final String name) {
        return ResourceKey.create(WeaponCapability.DYNAMIC_REGISTRY_KEY,
                ResourceLocation.fromNamespaceAndPath(Slashed.MOD_ID, name));
    }

    private SlashedWeaponCapabilities() {
    }
}
