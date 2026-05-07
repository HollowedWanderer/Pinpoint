package net.hollowed.pinpoint.mixin;

import net.hollowed.pinpoint.index.PinpointItems;
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.state.level.LevelRenderState;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(LevelRenderer.class)
public class MagnifyingGlassOutlineMixin {

    @Inject(method = "extractBlockOutline", at = @At("HEAD"), cancellable = true)
    private void hideOutlineWhileZooming(Camera camera, LevelRenderState levelRenderState, CallbackInfo ci) {
        Player player = Minecraft.getInstance().player;
        if (player != null && Minecraft.getInstance().options.getCameraType().isFirstPerson() && player.isUsingItem() && player.getUseItem().is(PinpointItems.MAGNIFYING_GLASS)) {
            ci.cancel();
        }
    }
}
