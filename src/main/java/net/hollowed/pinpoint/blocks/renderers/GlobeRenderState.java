package net.hollowed.pinpoint.blocks.renderers;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;
import net.minecraft.world.item.ItemStack;

@Environment(EnvType.CLIENT)
public class GlobeRenderState extends BlockEntityRenderState {
    public float yaw;
    public ItemStack itemStack;
}
