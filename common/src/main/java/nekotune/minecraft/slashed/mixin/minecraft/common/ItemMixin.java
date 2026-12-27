package nekotune.minecraft.slashed.mixin.minecraft.common;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import nekotune.minecraft.slashed.common.core.extension.SlashedItem_;
import nekotune.minecraft.slashed.mixin.ClassExtensionMixin;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.UseAnim;
import net.minecraft.world.level.Level;

@Mixin(value = Item.class)
public class ItemMixin implements ClassExtensionMixin<SlashedItem_> {

    @Unique
    private final SlashedItem_ slashed$itemExtension = new SlashedItem_((Item) (Object) this);

    @Override
    public SlashedItem_ slashed$getExtension() {
        return this.slashed$itemExtension;
    }

    /**
     * Set the UseAnim for blocking with BLADE-type weapons
     * 
     * @implNote No registries are available here, so this relies on the capability
     *           having been looked up by getUseDuration or use, which always run
     *           first.
     */
    @Inject(method = "getUseAnimation", at = @At("RETURN"), cancellable = true)
    private void slashed$bladeBlockUseAnimation(final CallbackInfoReturnable<UseAnim> cir) {
        if (cir.getReturnValue() == UseAnim.NONE
                && this.slashed$itemExtension.canBlock()) {
            cir.setReturnValue(UseAnim.BLOCK);
        }
    }

    /**
     * Set the use duration in ticks for blocking with BLADE-type weapons
     */
    @Inject(method = "getUseDuration", at = @At("RETURN"), cancellable = true)
    private void slashed$bladeBlockUseDuration(final ItemStack stack, final LivingEntity entity,
            final CallbackInfoReturnable<Integer> cir) {
        if (cir.getReturnValue() == 0
                && this.slashed$itemExtension.canBlock()) {
            cir.setReturnValue(72000);
        }
    }

    /**
     * Set the interaction result for blocking with BLADE-type weapons
     */
    @Inject(method = "use", at = @At("RETURN"), cancellable = true)
    private void slashed$bladeBlockUse(final Level level, final Player player,
            final InteractionHand usedHand, final CallbackInfoReturnable<InteractionResultHolder<ItemStack>> cir) {
        final InteractionResultHolder<ItemStack> r = cir.getReturnValue();
        if (r.getResult() == InteractionResult.PASS
                && this.slashed$itemExtension.canBlock()) {
            final ItemStack itemStack = player.getItemInHand(usedHand);
            player.startUsingItem(usedHand);
            cir.setReturnValue(InteractionResultHolder.consume(itemStack));
        }
    }
}
