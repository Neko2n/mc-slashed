package nekotune.minecraft.slashed.mixin.minecraft.client;

import java.util.Objects;

import javax.annotation.Nullable;

import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;

import nekotune.minecraft.slashed.client.logic.SlashedClientTickLogic;
import nekotune.minecraft.slashed.client.logic.player.ClientAttackTargetLogic;
import nekotune.minecraft.slashed.client.logic.player.ClientChargeAttackLogic;
import nekotune.minecraft.slashed.client.logic.player.ClientSwingLogic;
import nekotune.minecraft.slashed.common.SlashedConfig;
import nekotune.minecraft.slashed.common.core.extension.SlashedItem_;
import nekotune.minecraft.slashed.common.core.extension.player.PlayerHand;
import nekotune.minecraft.slashed.common.core.extension.player.SlashedPlayer_;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.multiplayer.MultiPlayerGameMode;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.core.BlockPos;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;

@Mixin(value = Minecraft.class)
public abstract class MinecraftMixin {

    @Shadow
    protected abstract boolean startAttack();

    @Shadow
    protected int missTime;

    @Shadow
    @Nullable
    protected LocalPlayer player;

    @Shadow
    @Nullable
    protected HitResult hitResult;

    @Shadow
    @Nullable
    protected ClientLevel level;

    @Shadow
    @Nullable
    protected MultiPlayerGameMode gameMode;

    @Shadow
    @Final
    protected GameRenderer gameRenderer;

    @Unique
    private boolean slashed$releasingChargeAttack = false;

    @Unique
    private @Nullable PlayerHand.Swing slashed$trySwing() {
        final @Nullable HitResult hitResult = this.hitResult;
        if (hitResult == null)
            return null;
        final LocalPlayer player = Objects.requireNonNull(this.player);
        final @Nullable PlayerHand.Swing swing = SlashedPlayer_.get(player).trySwing(hitResult);
        if (swing != null) {
            ClientSwingLogic.accept(swing);
            return swing;
        }
        return null;
    }

    @Inject(method = "startAttack", at = @At("HEAD"), cancellable = true)
    private void slashed$attackRequiresCanSwing(final CallbackInfoReturnable<Boolean> cir) {
        final LocalPlayer player = Objects.requireNonNull(this.player);
        final SlashedPlayer_ slashedPlayer = SlashedPlayer_.get(player);
        final @Nullable HitResult hitResult = this.hitResult;
        if (hitResult == null) {
            // Should never be null
            cir.setReturnValue(false);
            return;
        }

        // Cannot start an attack when you cannot swing
        if (!(slashedPlayer.mainhand.canSwing(hitResult)
                || slashedPlayer.offhand.canSwing(hitResult))) {
            cir.setReturnValue(false);
            return;
        }
    }

    @WrapOperation(method = "startAttack", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/multiplayer/MultiPlayerGameMode;attack(Lnet/minecraft/world/entity/player/Player;Lnet/minecraft/world/entity/Entity;)V"))
    private void slashed$swingBeforeAttack(final MultiPlayerGameMode gameMode,
            final Player player, final Entity target, final Operation<Void> original) {
        if (this.slashed$trySwing() != null) {
            original.call(gameMode, player, target);
        }
    }

    @ModifyExpressionValue(method = "startAttack", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/multiplayer/MultiPlayerGameMode;startDestroyBlock(Lnet/minecraft/core/BlockPos;Lnet/minecraft/core/Direction;)Z"))
    private boolean slashed$swingAtBlock(final boolean original) {
        this.slashed$trySwing();
        return original;
    }

    @Inject(method = "startAttack", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/player/LocalPlayer;resetAttackStrengthTicker()V", shift = At.Shift.AFTER))
    private void slashed$swingAtAir(final CallbackInfoReturnable<Boolean> cir) {
        this.slashed$trySwing();
    }

    @ModifyExpressionValue(method = "continueAttack", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/multiplayer/MultiPlayerGameMode;continueDestroyBlock(Lnet/minecraft/core/BlockPos;Lnet/minecraft/core/Direction;)Z"))
    private boolean slashed$swingWhileMining(final boolean original) {
        if (original)
            this.slashed$trySwing();
        return original;
    }

    @Inject(method = "continueAttack", at = @At("TAIL"))
    private void slashed$hookContinueAttack(final boolean isHeld, final CallbackInfo ci) {
        if (Objects.requireNonNull(this.gameMode).isDestroying())
            return;
        final LocalPlayer player = Objects.requireNonNull(this.player);
        final @Nullable HitResult hitResult = this.hitResult;
        if (this.missTime <= 0
                && !player.isUsingItem()
                && isHeld
                && hitResult != null
                && hitResult.getType() == HitResult.Type.BLOCK
                && hitResult instanceof final BlockHitResult blockHitResult) {
            final BlockPos blockPos = blockHitResult.getBlockPos();
            final ClientLevel level = Objects.requireNonNull(this.level);
            if (!level.getBlockState(blockPos).isAir()
                    && SlashedPlayer_.get(player).mainhand.getSwingRecovery(0f) >= 1f) {
                this.slashed$trySwing();
            }
        }
    }

    /**
     * Handle charging & releasing heavy attacks
     */
    @Inject(method = "continueAttack", at = @At("HEAD"), cancellable = true)
    private void slashed$chargeHeavyAttack(final boolean isHeld, final CallbackInfo ci) {
        ClientChargeAttackLogic.accept(isHeld, ci, this::startAttack, () -> {
            this.slashed$releasingChargeAttack = true;
            final boolean success = this.startAttack();
            this.slashed$releasingChargeAttack = false;
            return success;
        });
    }

    /**
     * Cancel charge attacks when opening GUI screens
     */
    @Inject(method = "setScreen", at = @At("HEAD"))
    private void slashed$cancelChargeOnScreen(final @Nullable Screen screen, final CallbackInfo ci) {
        final @Nullable LocalPlayer player = this.player;
        if (screen != null && player != null)
            SlashedPlayer_.get(player).attackCharge.interrupt();
    }

    /**
     * Hook up client-sided ticking logic
     */
    @Inject(method = "tick", at = @At("TAIL"))
    private void slashed$tickClient(final CallbackInfo ci) {
        SlashedClientTickLogic.run();
    }

    /**
     * Delays using the mainhand until after the offhand has been tried
     */
    @Unique
    private boolean slashed$delayedMainhandUse = false;

    @Inject(method = "startUseItem", at = @At("HEAD"))
    private void slashed$resetDelayedMainhandUse(final CallbackInfo ci) {
        this.slashed$delayedMainhandUse = false;
    }

    /**
     * Prioritize using the offhand over blocking with weapons
     */
    @WrapOperation(method = "startUseItem", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/multiplayer/MultiPlayerGameMode;useItem(Lnet/minecraft/world/entity/player/Player;Lnet/minecraft/world/InteractionHand;)Lnet/minecraft/world/InteractionResult;"))
    private InteractionResult slashed$delayBladeUse(final MultiPlayerGameMode gameMode,
            final Player player, final InteractionHand hand,
            final Operation<InteractionResult> original) {
        if (hand == InteractionHand.MAIN_HAND
                && SlashedConfig.WEAPON_BLOCK_PRIORITIZE_OFFHAND.get()
                && SlashedItem_.get(player.getMainHandItem().getItem()).canBlock()
                && !player.getOffhandItem().isEmpty()
                && !SlashedItem_.get(player.getOffhandItem().getItem()).canBlock()) {
            this.slashed$delayedMainhandUse = true;
            return InteractionResult.PASS;
        }
        return original.call(gameMode, player, hand);
    }

    @Unique
    private void slashed$useDelayedMainhand() {
        if (!this.slashed$delayedMainhandUse)
            return;
        final LocalPlayer player = Objects.requireNonNull(this.player);
        final InteractionResult result = Objects.requireNonNull(this.gameMode)
                .useItem(player, InteractionHand.MAIN_HAND);
        if (result.consumesAction()) {
            if (result.shouldSwing())
                player.swing(InteractionHand.MAIN_HAND);
            this.gameRenderer.itemInHandRenderer.itemUsed(InteractionHand.MAIN_HAND);
        }
    }

    /**
     * Failed offhand actions don't block the mainhand
     */
    @WrapOperation(method = "startUseItem", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/multiplayer/MultiPlayerGameMode;useItemOn(Lnet/minecraft/client/player/LocalPlayer;Lnet/minecraft/world/InteractionHand;Lnet/minecraft/world/phys/BlockHitResult;)Lnet/minecraft/world/InteractionResult;"))
    private InteractionResult slashed$ignoreFailedOffhandPlacement(final MultiPlayerGameMode gameMode,
            final LocalPlayer player, final InteractionHand hand, final BlockHitResult hitResult,
            final Operation<InteractionResult> original) {
        final InteractionResult result = original.call(gameMode, player, hand, hitResult);
        if (hand == InteractionHand.OFF_HAND
                && this.slashed$delayedMainhandUse
                && result == InteractionResult.FAIL)
            this.slashed$useDelayedMainhand();
        return result;
    }

    /**
     * Use the delayed mainhand if nothing was used in the offhand
     */
    @Inject(method = "startUseItem", at = @At("TAIL"))
    private void slashed$hookUseDelayedMainhand(final CallbackInfo ci) {
        this.slashed$useDelayedMainhand();
    }

    @WrapMethod(method = "startAttack")
    private boolean slashed$useAttackHitbox(final Operation<Boolean> original) {
        final @Nullable HitResult previous = this.hitResult;
        this.hitResult = ClientAttackTargetLogic.get();
        try {
            return original.call();
        } finally {
            this.hitResult = previous;
        }
    }
}
