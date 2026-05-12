package net.hollowed.pinpoint.items;

import net.hollowed.pinpoint.index.PinpointItems;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;

public class PocketWatchItem extends Item {

    public PocketWatchItem(Properties properties) {
        super(properties);
    }

    @Override
    public void inventoryTick(@NonNull ItemStack itemStack, @NonNull ServerLevel level, @NonNull Entity owner, @Nullable EquipmentSlot slot) {
        super.inventoryTick(itemStack, level, owner, slot);
        long time = ((level.getOverworldClockTime() + 5000) % 12000) + 1000;
        long hours = time / 1000;
        long minutes = (time % 1000) * 60 / 1000;

        if (owner instanceof Player player && player.isHolding(PinpointItems.POCKET_WATCH)) {
            player.sendOverlayMessage(Component.literal( hours + ":" + (minutes < 10 ? "0" + minutes : minutes)));
        }
    }
}
