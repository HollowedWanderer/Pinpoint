package net.hollowed.pinpoint.mixin;

import net.hollowed.pinpoint.index.PinpointItems;
import net.hollowed.pinpoint.items.MagnifyingGlassItem;
import net.minecraft.client.player.AbstractClientPlayer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(AbstractClientPlayer.class)
public class MagnifyingGlassZoomMixin {

    @Inject(method = "getFieldOfViewModifier", at = @At("HEAD"), cancellable = true)
    private void getFOVModifier(boolean firstPerson, float effectScale, CallbackInfoReturnable<Float> cir) {
        AbstractClientPlayer player = (AbstractClientPlayer) (Object) this;
        if (player.isUsingItem() && firstPerson && player.getUseItem().is(PinpointItems.MAGNIFYING_GLASS)) {
            cir.setReturnValue(MagnifyingGlassItem.ZOOM_FOV_MODIFIER);
        }
    }
}
