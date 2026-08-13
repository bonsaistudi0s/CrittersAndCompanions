package io.github.bonsaistudi0s.crittersandcompanions.client.renderer.geo.entity;

import io.github.bonsaistudi0s.crittersandcompanions.CrittersAndCompanions;
import io.github.bonsaistudi0s.crittersandcompanions.client.model.geo.AgingVariantGeoModel;
import io.github.bonsaistudi0s.crittersandcompanions.common.entity.SeaBunnyEntity;
import io.github.bonsaistudi0s.crittersandcompanions.common.entity.brain.behaviour.ClimbingBehaviour;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import org.jspecify.annotations.NullMarked;
import software.bernie.geckolib.constant.dataticket.DataTicket;
import software.bernie.geckolib.renderer.GeoEntityRenderer;
import software.bernie.geckolib.renderer.base.BoneSnapshots;
import software.bernie.geckolib.renderer.base.GeoRenderState;
import software.bernie.geckolib.renderer.base.RenderPassInfo;

@NullMarked
public class SeaBunnyRenderer<R extends LivingEntityRenderState & GeoRenderState> extends GeoEntityRenderer<SeaBunnyEntity, R> {

    public static final DataTicket<Boolean> IS_CLIMBING = DataTicket.create("sea_bunny_is_climbing", Boolean.class);

    public SeaBunnyRenderer(EntityRendererProvider.Context renderManager) {
        super(renderManager, new AgingVariantGeoModel<>(CrittersAndCompanions.createId("sea_bunny")));
    }

    @SuppressWarnings("OverrideOnly")
    @Override
    public void extractRenderState(SeaBunnyEntity entity, R entityRenderState, float partialTick) {
        super.extractRenderState(entity, entityRenderState, partialTick);
        entityRenderState.addGeckolibData(IS_CLIMBING, entity.behaviour(ClimbingBehaviour.class).isClimbing());
    }

    @Override
    public void adjustModelBonesForRender(RenderPassInfo<R> renderPassInfo, BoneSnapshots snapshots) {
        super.adjustModelBonesForRender(renderPassInfo, snapshots);

        boolean isClimbing = renderPassInfo.renderState().getOrDefaultGeckolibData(IS_CLIMBING, false);

        snapshots.get("main").ifPresent(snapshot -> {
            snapshot.setRotY(renderPassInfo.renderState().yRot * ((float) Math.PI / 180.0F));
            if (isClimbing) {
                snapshot.setRotX(90.0F * ((float) Math.PI / 180.0F));
            } else {
                snapshot.setRotX(0F);
            }
        });
    }
}
