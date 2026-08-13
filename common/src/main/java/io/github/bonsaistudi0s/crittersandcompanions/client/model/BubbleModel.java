package io.github.bonsaistudi0s.crittersandcompanions.client.model;

import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.*;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.util.Mth;
import org.jspecify.annotations.NonNull;

public class BubbleModel extends EntityModel<AvatarRenderState> {
    public final ModelPart bubble;

    public BubbleModel(ModelPart root) {
        super(root);
        this.bubble = root.getChild("bubble");
    }

    public static LayerDefinition createLayer() {
        MeshDefinition meshdefinition = new MeshDefinition();
        PartDefinition partdefinition = meshdefinition.getRoot();

        partdefinition.addOrReplaceChild("bubble", CubeListBuilder.create().texOffs(0, 0).addBox(-5.5F, -9.0F, -5.5F, 11.0F, 11.0F, 11.0F, new CubeDeformation(0.0F)), PartPose.offset(0.0F, 0.0F, 0.0F));

        return LayerDefinition.create(meshdefinition, 64, 64);
    }

    public void setupAnim(@NonNull AvatarRenderState renderState) {
        super.setupAnim(renderState);
        float ageInTicks = renderState.ageInTicks;
        float wobbleH = Mth.cos(ageInTicks / 4.0F) * 0.2F;
        float wobbleV = Mth.sin(ageInTicks / 4.0F) * 0.1F;
        this.bubble.xScale += wobbleH;
        this.bubble.yScale += wobbleV;
        this.bubble.zScale += wobbleV;
    }
}