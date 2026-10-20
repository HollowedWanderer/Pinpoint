package net.hollowed.pinpoint.blocks.renderers;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.hollowed.pinpoint.Pinpoint;
import net.hollowed.pinpoint.blocks.GlobeBlock;
import net.hollowed.pinpoint.blocks.entities.GlobeBlockEntity;
import net.hollowed.pinpoint.index.PinpointBlockTags;
import net.hollowed.pinpoint.index.PinpointBlocks;
import net.hollowed.pinpoint.index.PinpointModelLayers;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.geom.*;
import net.minecraft.client.model.geom.builders.*;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.NotNull;
import org.joml.Matrix4f;
import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;

@Environment(EnvType.CLIENT)
public class GlobeRenderer implements BlockEntityRenderer<@NotNull GlobeBlockEntity, @NotNull GlobeRenderState> {

    private final ModelPart base;
    private final ModelPart globe;

    private final Identifier GLOBE_TEXTURE = Pinpoint.id("textures/block/globe.png");
    private final Identifier ANTIQUE_GLOBE_TEXTURE = Pinpoint.id("textures/block/antique_globe.png");

    private final RenderType GLOBE_RENDER_TYPE = RenderTypes.entityCutout(GLOBE_TEXTURE);
    private final RenderType ANTIQUE_GLOBE_RENDER_TYPE = RenderTypes.entityCutout(ANTIQUE_GLOBE_TEXTURE);

    public GlobeRenderer(final BlockEntityRendererProvider.Context context) {
        this(context.entityModelSet());
    }

    public GlobeRenderer(final EntityModelSet entityModelSet) {
        ModelPart baseRoot = entityModelSet.bakeLayer(PinpointModelLayers.GLOBE);
        this.base = baseRoot.getChild("base");
        this.globe = baseRoot.getChild("globe");
    }

    @Override
    public @NotNull GlobeRenderState createRenderState() {
        return new GlobeRenderState();
    }

    @Override
    public void extractRenderState(@NotNull GlobeBlockEntity blockEntity, @NotNull GlobeRenderState state, float partialTicks, @NonNull Vec3 cameraPosition, ModelFeatureRenderer.@Nullable CrumblingOverlay breakProgress) {
        BlockEntityRenderer.super.extractRenderState(blockEntity, state, partialTicks, cameraPosition, breakProgress);
        state.yaw = blockEntity.getRotation(partialTicks);
        state.itemStack = blockEntity.getItem(0);
    }

    @Override
    public void submit(@NotNull GlobeRenderState state, @NonNull PoseStack poseStack, @NonNull SubmitNodeCollector submitNodeCollector, @NonNull CameraRenderState camera) {
        Level level = Minecraft.getInstance().level;
        if (level != null) {
            BlockState blockState = level.getBlockState(state.blockPos);
            if (!blockState.is(PinpointBlockTags.GLOBES)) return;

            RenderType localRenderType = blockState.is(PinpointBlocks.ANTIQUE_GLOBE) ? ANTIQUE_GLOBE_RENDER_TYPE : GLOBE_RENDER_TYPE;
            Identifier localTexture = blockState.is(PinpointBlocks.ANTIQUE_GLOBE) ? ANTIQUE_GLOBE_TEXTURE : GLOBE_TEXTURE;

            poseStack.pushPose();
            poseStack.translate(0.5, 1.5, 0.5);
            poseStack.mulPose(Axis.XP.rotationDegrees(180).get(new Matrix4f()));
            poseStack.mulPose(Axis.YP.rotationDegrees(180).get(new Matrix4f()));

            poseStack.mulPose(Axis.YP.rotationDegrees(blockState.getValue(GlobeBlock.FACING).toYRot()).get(new Matrix4f()));

            poseStack.pushPose();
            poseStack.translate(0, 0.84625, 0);
            poseStack.mulPose(Axis.ZP.rotationDegrees(23.5F).get(new Matrix4f()));
            poseStack.mulPose(Axis.YP.rotationDegrees(90 - state.yaw + 180).get(new Matrix4f()));
            poseStack.translate(0, -0.85, 0);
            submitNodeCollector.submitModelPart(this.globe, poseStack, localRenderType, state.lightCoords, OverlayTexture.NO_OVERLAY, null, 0xFFFFFFFF, 0);
            if (state.itemStack.hasFoil()) submitNodeCollector.submitModelPart(this.globe, poseStack, RenderTypes.armorCutoutNoCullGlint(localTexture), state.lightCoords, OverlayTexture.NO_OVERLAY, null, 0xFFFFFFFF, 0);
            poseStack.popPose();

            submitNodeCollector.submitModelPart(this.base, poseStack, localRenderType, state.lightCoords, OverlayTexture.NO_OVERLAY, null, 0xFFFFFFFF, 0);
            if (state.itemStack.hasFoil()) submitNodeCollector.submitModelPart(this.base, poseStack, RenderTypes.armorCutoutNoCullGlint(localTexture), state.lightCoords, OverlayTexture.NO_OVERLAY, null, 0xFFFFFFFF, 0);
            poseStack.popPose();
        }
    }
}