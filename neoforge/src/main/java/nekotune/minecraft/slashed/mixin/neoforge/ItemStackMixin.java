package nekotune.minecraft.slashed.mixin.neoforge;

import javax.annotation.ParametersAreNonnullByDefault;

import org.spongepowered.asm.mixin.Mixin;

import nekotune.minecraft.slashed.common.core.extension.SlashedItem_;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.common.ItemAbilities;
import net.neoforged.neoforge.common.ItemAbility;
import net.neoforged.neoforge.common.extensions.IItemStackExtension;

@ParametersAreNonnullByDefault
@Mixin(value = ItemStack.class)
public abstract class ItemStackMixin implements IItemStackExtension {

    @Override
    public boolean canPerformAction(final ItemAbility itemAbility) {
        final ItemStack stack = (ItemStack) (Object) this;
        if (stack.getItem().canPerformAction(stack, itemAbility))
            return true;
        if (itemAbility != ItemAbilities.SHIELD_BLOCK)
            return false;
        return SlashedItem_.get(stack.getItem()).canBlock();
    }
}
