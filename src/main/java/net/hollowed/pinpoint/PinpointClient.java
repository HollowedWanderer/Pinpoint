package net.hollowed.pinpoint;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.item.v1.ItemTooltipCallback;
import net.hollowed.pinpoint.index.PinpointItems;
import net.hollowed.pinpoint.item.property.CardinalCompassAngle;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.item.properties.numeric.RangeSelectItemModelProperties;
import net.minecraft.network.chat.Component;
import net.minecraft.world.level.Level;

public class PinpointClient implements ClientModInitializer {

    @Override
    public void onInitializeClient() {
        RangeSelectItemModelProperties.ID_MAPPER.put(Pinpoint.id("cardinal_compass"), CardinalCompassAngle.MAP_CODEC);

        ItemTooltipCallback.EVENT.register((stack, _, _, lines) -> {
            Level level = Minecraft.getInstance().level;
            if (level != null) {
                if (stack.is(PinpointItems.POCKET_WATCH)) {
                    long time = ((level.getOverworldClockTime() + 5000) % 12000) + 1000;
                    long hours = time / 1000;
                    long minutes = (time % 1000) * 60 / 1000;
                    lines.add(1, Component.literal( hours + ":" + (minutes < 10 ? "0" + minutes : minutes)));
                }
            }
        });
    }
}
