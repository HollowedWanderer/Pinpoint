package net.hollowed.pinpoint;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.item.v1.ItemTooltipCallback;
import net.fabricmc.fabric.api.client.rendering.v1.ModelLayerRegistry;
import net.hollowed.pinpoint.blocks.models.GlobeModel;
import net.hollowed.pinpoint.blocks.renderers.GlobeRenderer;
import net.hollowed.pinpoint.index.PinpointBlockEntities;
import net.hollowed.pinpoint.index.PinpointComponents;
import net.hollowed.pinpoint.index.PinpointModelLayers;
import net.hollowed.pinpoint.items.property.CardinalCompassAngle;
import net.hollowed.pinpoint.items.renderers.GlobeSpecialRenderer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderers;
import net.minecraft.client.renderer.item.properties.numeric.RangeSelectItemModelProperties;
import net.minecraft.client.renderer.special.SpecialModelRenderers;
import net.minecraft.network.chat.Component;
import net.minecraft.world.level.Level;

public class PinpointClient implements ClientModInitializer {

    @Override
    public void onInitializeClient() {
        RangeSelectItemModelProperties.ID_MAPPER.put(Pinpoint.id("cardinal_compass"), CardinalCompassAngle.MAP_CODEC);

        BlockEntityRenderers.register(PinpointBlockEntities.GLOBE_BLOCK_ENTITY, GlobeRenderer::new);
        ModelLayerRegistry.registerModelLayer(PinpointModelLayers.GLOBE, GlobeModel::createBaseLayer);

        SpecialModelRenderers.ID_MAPPER.put(Pinpoint.id("globe"), GlobeSpecialRenderer.Unbaked.MAP_CODEC);

        ItemTooltipCallback.EVENT.register((stack, _, _, lines) -> {
            Level level = Minecraft.getInstance().level;
            if (level != null) {
                if (stack.has(PinpointComponents.DISPLAY_TIME)) {
                    long time = ((level.getOverworldClockTime() + 5000) % 12000) + 1000;
                    long hours = time / 1000;
                    long minutes = (time % 1000) * 60 / 1000;
                    lines.add(1, Component.literal( hours + ":" + (minutes < 10 ? "0" + minutes : minutes)));
                }
            }
        });
    }
}
