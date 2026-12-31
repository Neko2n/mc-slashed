package nekotune.minecraft.slashed.mixin.minecraft.common;

import javax.annotation.Nullable;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import nekotune.minecraft.slashed.common.core.extension.SlashedItemStack_;
import nekotune.minecraft.slashed.common.core.extension.player.SlashedPlayer_;
import nekotune.minecraft.slashed.common.core.extension.player.PlayerHand;
import nekotune.minecraft.slashed.mixin.ClassExtensionMixin;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

@Mixin(value = ItemStack.class)
public abstract class ItemStackMixin implements ClassExtensionMixin<SlashedItemStack_> {

    @Unique
    private final SlashedItemStack_ slashed$itemStackExtension = new SlashedItemStack_((ItemStack) (Object) this);

    @Override
    public SlashedItemStack_ slashed$getExtension() {
        return this.slashed$itemStackExtension;
    }

    @Unique
    private @Nullable Player slashed$postHurtAttacker = null;

    @Inject(method = "postHurtEnemy", at = @At("HEAD"))
    private void slashed$markAttackerForCombatWearCooldown(final LivingEntity target,
            final Player attacker, final CallbackInfo ci) {
        slashed$postHurtAttacker = attacker;
    }

    @Inject(method = "postHurtEnemy", at = @At("TAIL"))
    private void slashed$setCombatWearCooldown(final LivingEntity target,
            final Player attacker, final CallbackInfo ci) {
        slashed$postHurtAttacker = null;
    }

    @Inject(method = "hurtAndBreak(ILnet/minecraft/world/entity/LivingEntity;Lnet/minecraft/world/entity/EquipmentSlot;)V", at = @At("HEAD"), cancellable = true)
    private void slashed$hookHurtAndBreak(final int damage, final LivingEntity entity,
            final EquipmentSlot slot, final CallbackInfo ci) {
        this.slashed$itemStackExtension.hurtAndBreak(damage, entity, slot,
                this.slashed$postHurtAttacker, ci);
    }

    // It's typical to hardcode EquipmentSlot.MAINHAND in calls to hurtAndBreak
    @ModifyVariable(method = "hurtAndBreak(ILnet/minecraft/world/entity/LivingEntity;Lnet/minecraft/world/entity/EquipmentSlot;)V", at = @At("HEAD"), argsOnly = true)
    private EquipmentSlot slashed$useSwingingHandSlot(final EquipmentSlot slot) {
        final @Nullable Player attacker = this.slashed$postHurtAttacker;
        if (attacker == null)
            return slot;
        final @Nullable PlayerHand hand = SlashedPlayer_.get(attacker).getLastSwingHand();
        return hand == null ? slot : LivingEntity.getSlotForHand(hand.interactionHand);
    }
}
