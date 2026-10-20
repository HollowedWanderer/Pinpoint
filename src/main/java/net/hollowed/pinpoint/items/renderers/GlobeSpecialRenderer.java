package net.hollowed.pinpoint.items.renderers;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.mojang.serialization.MapCodec;

import java.util.function.Consumer;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.hollowed.pinpoint.Pinpoint;
import net.hollowed.pinpoint.blocks.models.GlobeModel;
import net.hollowed.pinpoint.index.PinpointComponents;
import net.hollowed.pinpoint.index.PinpointModelLayers;
import net.hollowed.pinpoint.items.components.GlobeComponent;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.special.SpecialModelRenderer;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix4f;
import org.joml.Vector3fc;
import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;

@Environment(EnvType.CLIENT)
public class GlobeSpecialRenderer implements SpecialModelRenderer<GlobeComponent> {

	private final Identifier GLOBE_TEXTURE = Pinpoint.id("textures/block/globe.png");
	private final Identifier ANTIQUE_GLOBE_TEXTURE = Pinpoint.id("textures/block/antique_globe.png");

	private final RenderType GLOBE_RENDER_TYPE = RenderTypes.entityCutout(GLOBE_TEXTURE);
	private final RenderType ANTIQUE_GLOBE_RENDER_TYPE = RenderTypes.entityCutout(ANTIQUE_GLOBE_TEXTURE);

	private final GlobeModel model;

	private float rotation = 0;
	private float prevRotation = 0;

	public GlobeSpecialRenderer(GlobeModel model) {
		this.model = model;
	}

	@Nullable
	public GlobeComponent extractArgument(final ItemStack stack) {
		return stack.get(PinpointComponents.GLOBE);
	}

	int lastUse = 0;

	public void submit(
		@Nullable final GlobeComponent data,
		final @NonNull PoseStack poseStack,
		final @NonNull SubmitNodeCollector submitNodeCollector,
		final int lightCoords,
		final int overlayCoords,
		final boolean hasFoil,
		final int outlineColor
	) {
		ModelPart base = this.model.getChildPart("base");
		ModelPart globe = this.model.getChildPart("globe");
		if (base != null && globe != null && data != null) {

			RenderType localRenderType = data.antique() ? ANTIQUE_GLOBE_RENDER_TYPE : GLOBE_RENDER_TYPE;
			Identifier localTexture = data.antique() ? ANTIQUE_GLOBE_TEXTURE : GLOBE_TEXTURE;

			float partialTicks = Minecraft.getInstance().getDeltaTracker().getGameTimeDeltaPartialTick(false);
			float delta = Minecraft.getInstance().getDeltaTracker().getRealtimeDeltaTicks();

			int face = (3 - data.face()) * 90;

			if (lastUse <= 0) {
				lastUse = 1;
				prevRotation = rotation;
			} else {
				lastUse--;
			}

			rotation = Mth.lerp(partialTicks, data.prevYaw() + face, data.yaw() + face);

			poseStack.pushPose();
			submitNodeCollector.submitModelPart(base, poseStack, localRenderType, lightCoords, overlayCoords, null, 0xFFFFFFFF, 0);
			if (hasFoil) submitNodeCollector.submitModelPart(base, poseStack, RenderTypes.armorCutoutNoCullGlint(localTexture), lightCoords, overlayCoords, null, 0xFFFFFFFF, 0);

			Vec3 pivot = new Vec3(0, 0.9, 0);
			poseStack.translate(pivot);
			poseStack.mulPose(Axis.ZP.rotationDegrees(23.5F).get(new Matrix4f()));
			poseStack.mulPose(Axis.YP.rotationDegrees(90 - Mth.lerp(delta, prevRotation, rotation) + 180).get(new Matrix4f()));
			poseStack.translate(pivot.multiply(-1, -1, -1));

			submitNodeCollector.submitModelPart(globe, poseStack, localRenderType, lightCoords, overlayCoords, null, 0xFFFFFFFF, 0);
			if (hasFoil) submitNodeCollector.submitModelPart(globe, poseStack, RenderTypes.armorCutoutNoCullGlint(localTexture), lightCoords, overlayCoords, null, 0xFFFFFFFF, 0);
			poseStack.popPose();
		}
	}

	@Override
	public void getExtents(final @NonNull Consumer<Vector3fc> output) {
		PoseStack poseStack = new PoseStack();
		this.model.root().getExtentsForGui(poseStack, output);
	}

	@Environment(EnvType.CLIENT)
	public record Unbaked() implements SpecialModelRenderer.Unbaked<GlobeComponent> {
		public static final MapCodec<GlobeSpecialRenderer.Unbaked> MAP_CODEC = MapCodec.unit(new GlobeSpecialRenderer.Unbaked());

		@Override
		public @NonNull MapCodec<GlobeSpecialRenderer.Unbaked> type() {
			return MAP_CODEC;
		}

		public GlobeSpecialRenderer bake(final SpecialModelRenderer.@NonNull BakingContext context) {
			return new GlobeSpecialRenderer(new GlobeModel(context.entityModelSet().bakeLayer(PinpointModelLayers.GLOBE)));
		}
	}
}
