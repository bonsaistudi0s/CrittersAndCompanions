package io.github.bonsaistudi0s.crittersandcompanions.client.model;

import io.github.bonsaistudi0s.crittersandcompanions.client.renderer.GrapplingHookRenderer.GrapplingHookRenderState;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.*;

public class GrapplingHookModel extends EntityModel<GrapplingHookRenderState> {

    private final ModelPart hook;

    public GrapplingHookModel(ModelPart root) {
        super(root);
        this.hook = root.getChild("hook");
    }

    public static LayerDefinition createLayer() {
        MeshDefinition meshdefinition = new MeshDefinition();
        PartDefinition partdefinition = meshdefinition.getRoot();

        PartDefinition hook = partdefinition.addOrReplaceChild("hook", CubeListBuilder.create().texOffs(0, 0).addBox(-2.0F, -2.0F, -2.0F, 4.0F, 4.0F, 4.0F, new CubeDeformation(0.0F)), PartPose.offset(0.0F, 22.0F, 0.0F));

        return LayerDefinition.create(meshdefinition, 16, 16);
    }

    @Override
    public void setupAnim(GrapplingHookRenderState renderState) {
    }
}
