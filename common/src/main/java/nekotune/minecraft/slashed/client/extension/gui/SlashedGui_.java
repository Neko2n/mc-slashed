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

    public final Minecraft minecraft;
    public final Gui gui;

    /**
     * Custom crosshair
     */
    public final SlashedCrosshair crosshair;

    /**
     * @see GuiMixin#slashed$initGuiExtension
     */
    public SlashedGui_(final Minecraft minecraft, final Gui gui) {
        this.minecraft = minecraft;
        this.gui = gui;
        this.crosshair = new SlashedCrosshair(minecraft, gui);
    }
}
