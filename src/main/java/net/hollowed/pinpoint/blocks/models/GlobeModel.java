package net.hollowed.pinpoint.blocks.models;

import net.minecraft.client.model.Model;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.*;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.util.Unit;

public class GlobeModel extends Model<Unit> {

    public GlobeModel(ModelPart root) {
        super(root, RenderTypes::entityCutout);
    }

    public static LayerDefinition createBaseLayer() {
        MeshDefinition meshdefinition = new MeshDefinition();
        PartDefinition partdefinition = meshdefinition.getRoot();

        PartDefinition base = partdefinition.addOrReplaceChild("base", CubeListBuilder.create().texOffs(0, 16).addBox(-4.0F, -1.0F, -4.0F, 8.0F, 1.0F, 8.0F, new CubeDeformation(0.0F))
                .texOffs(18, 25).addBox(-3.0F, -2.0F, -3.0F, 6.0F, 1.0F, 6.0F, new CubeDeformation(0.0F))
                .texOffs(18, 32).addBox(-1.0F, -5.0F, -1.0F, 2.0F, 3.0F, 2.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.0F, 24.0F, 0.0F, 0.0F, -1.5708F, 0.0F));

        base.addOrReplaceChild("cube_r1", CubeListBuilder.create().texOffs(0, 25).addBox(0.0F, -6.0F, -8.0F, 0.0F, 12.0F, 9.0F, new CubeDeformation(0.0F))
                .texOffs(32, 10).addBox(-0.5F, -5.0F, -7.0F, 1.0F, 1.0F, 9.0F, new CubeDeformation(0.0F))
                .texOffs(26, 32).addBox(-0.5F, -4.0F, -7.0F, 1.0F, 8.0F, 1.0F, new CubeDeformation(0.0F))
                .texOffs(32, 0).addBox(-0.5F, 4.0F, -7.0F, 1.0F, 1.0F, 9.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.0F, -9.75F, 0.0F, 0.4102F, 0.0F, 0.0F));

        partdefinition.addOrReplaceChild("globe", CubeListBuilder.create().texOffs(0, 0).addBox(-4.0F, -4.0F, -4.0F, 8.0F, 8.0F, 8.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.0F, 14.25F, 0.0F, 0.0F, -1.5708F, 0.0F));

        return LayerDefinition.create(meshdefinition, 64, 64);
    }
}
