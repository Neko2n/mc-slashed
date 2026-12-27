package nekotune.minecraft.slashed.client.extension.gui;

import nekotune.minecraft.slashed.mixin.ClassExtensionMixin;
import nekotune.minecraft.slashed.mixin.minecraft.client.GuiMixin;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Gui;

/**
 * Extends the functionality of the Gui
 * 
 * @see GuiMixin
 */
public final class SlashedGui_ {

    /**
     * Returns the extension associated with the given GUI.
     * 
     * @param gui The GUI to get the extension for
     * @return SlashedGui extension for the given GUI
     */
    @SuppressWarnings("unchecked")
    public static SlashedGui_ get(final Gui gui) {
        return ((ClassExtensionMixin<SlashedGui_>) gui).slashed$getExtension();
    }

    // private static final float DISABLED_SLOT_BRIGHTNESS = 0.5f;
    // private static final float DISABLED_SLOT_ALPHA = 0.5f;

    public final Minecraft minecraft;
    public final Gui gui;

    /**
     * Custom crosshair
     */
    public final SlashedCrosshair crosshair;
    
    // private boolean cleanUpRenderState = false;

    /**
     * @see GuiMixin#slashed$initGuiExtension
     */
    public SlashedGui_(final Minecraft minecraft, final Gui gui) {
        this.minecraft = minecraft;
        this.gui = gui;
        this.crosshair = new SlashedCrosshair(minecraft, gui);
    }

    // /** @see GuiMixin#slashed$hookRenderSlotPre */
    // public void renderSlotPre(final GuiGraphics guiGraphics, final int x, final int y,
    //         final DeltaTracker deltaTracker, final Player player, final ItemStack stack,
    //         final int seed, final CallbackInfo ci) {

    //     // Dim the offhand slot while it's disabled
    //     if (stack == player.getOffhandItem()
    //             && !SlashedPlayer_.get(player).isOffhandEnabled()) {
    //         guiGraphics.flush();
    //         RenderSystem.enableBlend();
    //         RenderSystem.defaultBlendFunc();
    //         RenderSystem.setShaderColor(DISABLED_SLOT_BRIGHTNESS, DISABLED_SLOT_BRIGHTNESS,
    //                 DISABLED_SLOT_BRIGHTNESS, DISABLED_SLOT_ALPHA);
    //         this.cleanUpRenderState = true;
    //     }
    // }

    // /** @see GuiMixin#slashed$hookRenderSlotPost */
    // public void renderSlotPost(final GuiGraphics guiGraphics, final int x, final int y,
    //         final DeltaTracker deltaTracker, final Player player, final ItemStack stack,
    //         final int seed) {

    //     // Clean up offhand slot dimming render state
    //     if (this.cleanUpRenderState) {
    //         guiGraphics.flush();
    //         RenderSystem.setShaderColor(1f, 1f, 1f, 1f);
    //         RenderSystem.disableBlend();
    //         this.cleanUpRenderState = false;
    //     }
    // }
}
