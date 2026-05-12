package net.hollowed.pinpoint.mixin;

import net.hollowed.pinpoint.index.PinpointItems;
import net.hollowed.pinpoint.items.MagnifyingGlassItem;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Gui.class)
public class MagnifyingGlassTooltipMixin {

    @Inject(method = "extractRenderState", at = @At("HEAD"))
    private void renderOverlays(GuiGraphicsExtractor graphics, DeltaTracker deltaTracker, CallbackInfo ci) {
        Minecraft client = Minecraft.getInstance();
        Player player = client.player;
        if (client.level != null && client.player != null && Minecraft.getInstance().options.getCameraType().isFirstPerson() && player.isUsingItem() && player.getUseItem().is(PinpointItems.MAGNIFYING_GLASS)) {
            int screenWidth = client.getWindow().getGuiScaledWidth();
            int screenHeight = client.getWindow().getGuiScaledHeight();
            MagnifyingGlassItem.renderTooltip(graphics, screenWidth, screenHeight);
        }
    }
}