package dev.nekotune.slashed.common.server.logic;

import dev.nekotune.slashed.common.SlashedDependencies;
import dev.nekotune.slashed.common.core.content.data.SlashedWeaponCapabilities;
import dev.nekotune.slashed.common.core.definition.WeaponCapability;
import dev.nekotune.slashed.common.core.definition.item.ChainsawItem;
import dev.nekotune.slashed.common.core.definition.item.DaggerItem;
import dev.nekotune.slashed.common.core.definition.item.DrillItem;
import dev.nekotune.slashed.common.integration.farmersdelight.SlashedFarmersDelightIntegration;
import dev.nekotune.slashed.common.integration.spearfishing.SlashedSpearFishingIntegration;
import net.minecraft.core.component.DataComponents;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.entity.EquipmentSlotGroup;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.DiggerItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.MaceItem;
import net.minecraft.world.item.ProjectileItem;
import net.minecraft.world.item.SwordItem;
import net.minecraft.world.item.TieredItem;
import net.minecraft.world.item.TridentItem;
import net.minecraft.world.item.component.ItemAttributeModifiers;

public final class WeaponAssignmentLogic {

    public static ResourceKey<WeaponCapability> apply(final Item item) {
        
        final boolean isFDKnife = SlashedDependencies.FARMERS_DELIGHT.isLoaded()
                && SlashedFarmersDelightIntegration.isKnife(item);
        if (isFDKnife)
            return SlashedWeaponCapabilities.KNIFE;

        final boolean isSFSpear = SlashedDependencies.SPEAR_FISHING.isLoaded()
                && SlashedSpearFishingIntegration.isSpear(item);
        if (isSFSpear)
            return SlashedWeaponCapabilities.SPEAR;

        if (item instanceof SwordItem)
            return SlashedWeaponCapabilities.SWORD;
        if (item instanceof TridentItem)
            return SlashedWeaponCapabilities.TRIDENT;
        if (item instanceof MaceItem /* || item instanceof HammerItem */)
            return SlashedWeaponCapabilities.HEAVY;
        if (item instanceof DaggerItem)
            return SlashedWeaponCapabilities.DAGGER;
        if (item instanceof DrillItem
                || item instanceof ChainsawItem)
            return SlashedWeaponCapabilities.DRILL;
        if (item instanceof DiggerItem)
            return SlashedWeaponCapabilities.BASIC;

        // Attribute-based mappings
        boolean isWeapon = false;
        final AttributeInstance attackSpeed = new AttributeInstance(Attributes.ATTACK_SPEED, $ -> {
        });
        final ItemAttributeModifiers modifiers = item.components()
                .getOrDefault(DataComponents.ATTRIBUTE_MODIFIERS, ItemAttributeModifiers.EMPTY);
        for (final ItemAttributeModifiers.Entry entry : modifiers.modifiers()) {
            if (entry.slot() != EquipmentSlotGroup.MAINHAND)
                continue;
            if (entry.attribute().value() == Attributes.ATTACK_DAMAGE.value()) {
                isWeapon = true;
            } else if (entry.attribute().value() == attackSpeed.getAttribute().value()) {
                attackSpeed.addOrUpdateTransientModifier(entry.modifier());
            }
        }
        if (isWeapon) {
            if (attackSpeed.getValue() >= 2.0f)
                return SlashedWeaponCapabilities.KNIFE;
            if (attackSpeed.getValue() <= 0.6f)
                return SlashedWeaponCapabilities.HEAVY;
            if (attackSpeed.getValue() <= 1f && item instanceof ProjectileItem)
                return SlashedWeaponCapabilities.SPEAR;
            return SlashedWeaponCapabilities.BASIC;
        }

        // Final fallback mappings
        if (item instanceof TieredItem)
            return SlashedWeaponCapabilities.BASIC;

        return null;
    }

    private WeaponAssignmentLogic() {
    }
}
