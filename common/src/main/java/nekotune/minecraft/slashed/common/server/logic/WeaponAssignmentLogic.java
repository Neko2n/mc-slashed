package nekotune.minecraft.slashed.common.server.logic;

import nekotune.minecraft.slashed.common.SlashedDependencies;
import nekotune.minecraft.slashed.common.core.content.data.SlashedWeaponTypes;
import nekotune.minecraft.slashed.common.core.definition.WeaponType;
import nekotune.minecraft.slashed.common.core.definition.item.ChainsawItem;
import nekotune.minecraft.slashed.common.core.definition.item.DaggerItem;
import nekotune.minecraft.slashed.common.core.definition.item.DrillItem;
import nekotune.minecraft.slashed.common.integration.farmersdelight.SlashedFarmersDelightIntegration;
import nekotune.minecraft.slashed.common.integration.spearfishing.SlashedSpearFishingIntegration;
import net.minecraft.core.component.DataComponents;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.entity.EquipmentSlotGroup;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.AxeItem;
import net.minecraft.world.item.DiggerItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.MaceItem;
import net.minecraft.world.item.ProjectileItem;
import net.minecraft.world.item.ShovelItem;
import net.minecraft.world.item.SwordItem;
import net.minecraft.world.item.TieredItem;
import net.minecraft.world.item.TridentItem;
import net.minecraft.world.item.component.ItemAttributeModifiers;

public final class WeaponAssignmentLogic {

    public static ResourceKey<WeaponType> apply(final Item item) {
        
        final boolean isFDKnife = SlashedDependencies.FARMERS_DELIGHT.isLoaded()
                && SlashedFarmersDelightIntegration.isKnife(item);
        if (isFDKnife)
            return SlashedWeaponTypes.KNIFE;

        final boolean isSFSpear = SlashedDependencies.SPEAR_FISHING.isLoaded()
                && SlashedSpearFishingIntegration.isSpear(item);
        if (isSFSpear)
            return SlashedWeaponTypes.SPEAR;

        if (item instanceof SwordItem)
            return SlashedWeaponTypes.SWORD;
        if (item instanceof TridentItem)
            return SlashedWeaponTypes.TRIDENT;
        if (item instanceof MaceItem /* || item instanceof HammerItem */)
            return SlashedWeaponTypes.HEAVY;
        if (item instanceof DaggerItem)
            return SlashedWeaponTypes.DAGGER;
        if (item instanceof DrillItem
                || item instanceof ChainsawItem)
            return SlashedWeaponTypes.DRILL;
        if (item instanceof AxeItem)
            return SlashedWeaponTypes.AXE;
        if (item instanceof ShovelItem)
            return SlashedWeaponTypes.SHOVEL;
        if (item instanceof DiggerItem)
            return SlashedWeaponTypes.BASIC;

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
                return SlashedWeaponTypes.KNIFE;
            if (attackSpeed.getValue() <= 0.6f)
                return SlashedWeaponTypes.HEAVY;
            if (attackSpeed.getValue() <= 1f && item instanceof ProjectileItem)
                return SlashedWeaponTypes.SPEAR;
            return SlashedWeaponTypes.BASIC;
        }

        // Final fallback mappings
        if (item instanceof TieredItem)
            return SlashedWeaponTypes.BASIC;

        return null;
    }

    private WeaponAssignmentLogic() {
    }
}
