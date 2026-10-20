package net.hollowed.pinpoint.mixin;

import net.hollowed.pinpoint.index.PinpointComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Item.class)
public class ClockItemMixin {

    @Inject(method = "inventoryTick", at = @At("TAIL"))
    private void clockInventoryTick(ItemStack itemStack, ServerLevel level, Entity owner, EquipmentSlot slot, CallbackInfo ci) {
        if (itemStack.is(Items.CLOCK) && !itemStack.has(PinpointComponents.DISPLAY_TIME)) itemStack.set(PinpointComponents.DISPLAY_TIME, true);
        if (itemStack.has(PinpointComponents.DISPLAY_TIME)) {
            long time = ((level.getOverworldClockTime() + 5000) % 12000) + 1000;
            long hours = time / 1000;
            long minutes = (time % 1000) * 60 / 1000;

            if (owner instanceof Player player && player.isHolding(Items.CLOCK)) {
                player.sendOverlayMessage(Component.literal( hours + ":" + (minutes < 10 ? "0" + minutes : minutes)));
            }
        }
    }
}
