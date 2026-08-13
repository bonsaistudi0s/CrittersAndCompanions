package io.github.bonsaistudi0s.crittersandcompanions.client.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
import io.github.bonsaistudi0s.crittersandcompanions.CrittersAndCompanions;
import io.github.bonsaistudi0s.crittersandcompanions.client.model.BubbleModel;
import io.github.bonsaistudi0s.crittersandcompanions.common.extension.IBubbleState;
import net.minecraft.client.model.geom.EntityModelSet;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.player.PlayerModel;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.resources.Identifier;
import org.jspecify.annotations.NonNull;

public class BubbleLayer extends RenderLayer<AvatarRenderState, PlayerModel> {

    public static final ModelLayerLocation LAYER_LOCATION = new ModelLayerLocation(CrittersAndCompanions.createId("bubble"), "main");
    private static final Identifier TEXTURE = CrittersAndCompanions.createId("textures/entity/bubble.png");
    private final BubbleModel bubbleModel;

    public BubbleLayer(RenderLayerParent<AvatarRenderState, PlayerModel> parent, EntityModelSet modelSet) {
        super(parent);
        this.bubbleModel = new BubbleModel(modelSet.bakeLayer(LAYER_LOCATION));
    }

    @Override
    public void submit(@NonNull PoseStack poseStack, @NonNull SubmitNodeCollector nodeCollector, int packedLight, @NonNull AvatarRenderState renderState, float yRot, float xRot) {
        if (!((IBubbleState) renderState).isBubbleActive()) return;

        poseStack.pushPose();

        var entityModel = this.getParentModel();
        entityModel.root().translateAndRotate(poseStack);
        entityModel.translateToHead(poseStack);

        this.bubbleModel.setupAnim(renderState);

        this.bubbleModel.bubble.x = 0;
        this.bubbleModel.bubble.y = 0;
        this.bubbleModel.bubble.z = 0;
        this.bubbleModel.bubble.xRot = 0;
        this.bubbleModel.bubble.yRot = 0;
        this.bubbleModel.bubble.zRot = 0;

        renderColoredCutoutModel(this.bubbleModel, TEXTURE, poseStack, nodeCollector, packedLight, renderState, 0xFFFFFFFF, 0);

        poseStack.popPose();
    }
}
