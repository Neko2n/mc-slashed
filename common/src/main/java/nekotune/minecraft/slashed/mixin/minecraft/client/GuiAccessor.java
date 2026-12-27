package nekotune.minecraft.slashed.mixin.minecraft.client;

import javax.annotation.Nullable;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;

import net.minecraft.client.gui.Gui;
import net.minecraft.world.phys.HitResult;

@Mixin(value = Gui.class)
public interface GuiAccessor {
    
    @Invoker(value = "canRenderCrosshairForSpectator")
    public boolean slashed$invokeCanRenderCrosshairForSpectator(@Nullable final HitResult rayTrace);
}
