package nekotune.minecraft.slashed.mixin.minecraft.client;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import nekotune.minecraft.slashed.client.extension.gui.SlashedGui_;
import nekotune.minecraft.slashed.mixin.ClassExtensionMixin;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.GuiGraphics;

@Mixin(value = Gui.class)
public abstract class GuiMixin implements ClassExtensionMixin<SlashedGui_> {

    @Unique
    private SlashedGui_ slashed$guiExtension;

    @Override
    public SlashedGui_ slashed$getExtension() {
        return this.slashed$guiExtension;
    }

    @Inject(method = "<init>", at = @At("TAIL"))
    private void slashed$initGuiExtension(final Minecraft minecraft, final CallbackInfo ci) {
        this.slashed$guiExtension = new SlashedGui_(minecraft, (Gui) (Object) this);
    }

    /**
     * Replace the game's crosshair with a custom one.
     */
    @Inject(method = "renderCrosshair", at = @At("HEAD"), cancellable = true)
    private void slashed$replaceCrosshair(final GuiGraphics guiGraphics,
            final DeltaTracker deltaTracker, final CallbackInfo ci) {
        this.slashed$getExtension().crosshair.render(guiGraphics, deltaTracker);
        ci.cancel();
    }

    // @Inject(method = "renderSlot", at = @At("HEAD"), cancellable = true)
    // private void slashed$hookRenderSlotPre(final GuiGraphics guiGraphics, final int x, final int y,
    //         final DeltaTracker deltaTracker, final Player player, final ItemStack stack, final int seed,
    //         final CallbackInfo ci) {
    //     this.slashed$getExtension().renderSlotPre(guiGraphics, x, y,
    //             deltaTracker, player, stack, seed, ci);
    // }

    // @Inject(method = "renderSlot", at = @At("RETURN"))
    // private void slashed$hookRenderSlotPost(final GuiGraphics guiGraphics, final int x, final int y,
    //         final DeltaTracker deltaTracker, final Player player, final ItemStack stack, final int seed,
    //         final CallbackInfo ci) {
    //     this.slashed$getExtension().renderSlotPost(guiGraphics, x, y,
    //             deltaTracker, player, stack, seed);
    // }
}
