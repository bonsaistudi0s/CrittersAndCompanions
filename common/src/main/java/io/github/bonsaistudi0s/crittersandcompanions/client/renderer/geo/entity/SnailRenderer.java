package io.github.bonsaistudi0s.crittersandcompanions.client.renderer.geo.entity;

import io.github.bonsaistudi0s.crittersandcompanions.CrittersAndCompanions;
import io.github.bonsaistudi0s.crittersandcompanions.client.model.geo.AgedVariantGeoModel;
import io.github.bonsaistudi0s.crittersandcompanions.client.model.geo.AgingGeoModel;
import io.github.bonsaistudi0s.crittersandcompanions.common.entity.SnailEntity;
import io.github.bonsaistudi0s.crittersandcompanions.common.entity.brain.behaviour.ClimbingBehaviour;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;
import org.jspecify.annotations.NullMarked;
import software.bernie.geckolib.constant.DataTickets;
import software.bernie.geckolib.constant.dataticket.DataTicket;
import software.bernie.geckolib.renderer.GeoEntityRenderer;
import software.bernie.geckolib.renderer.base.BoneSnapshots;
import software.bernie.geckolib.renderer.base.GeoRenderState;
import software.bernie.geckolib.renderer.base.RenderPassInfo;

@NullMarked
public class SnailRenderer<R extends LivingEntityRenderState & GeoRenderState> extends GeoEntityRenderer<SnailEntity, R> {

    public static final DataTicket<Boolean> SNAIL_IS_CLIMBING = DataTicket.create("snail_is_climbing", Boolean.class);
    public static final DataTicket<Boolean> SNAIL_IS_GARY = DataTicket.create("snail_is_gary", Boolean.class);

    public SnailRenderer(EntityRendererProvider.Context context) {
        super(context, new AgedVariantGeoModel<>(CrittersAndCompanions.createId("snail")));
    }

    @Override
    public Identifier getTextureLocation(R renderState) {
        if (renderState.getOrDefaultGeckolibData(SnailRenderer.SNAIL_IS_GARY, false)) {
            if (renderState.getOrDefaultGeckolibData(AgingGeoModel.IS_BABY, false)) {
                return CrittersAndCompanions.createId("textures/entity/baby_snail_gary.png");
            } else {
                return CrittersAndCompanions.createId("textures/entity/snail_gary.png");
            }
        }

        return super.getTextureLocation(renderState);
    }

    @Override
    public void adjustModelBonesForRender(RenderPassInfo<R> renderPassInfo, BoneSnapshots snapshots) {
        super.adjustModelBonesForRender(renderPassInfo, snapshots);

        if (renderPassInfo.renderState().getOrDefaultGeckolibData(SNAIL_IS_CLIMBING, false)) {
            snapshots.get("main").ifPresent(mainBone -> {
                mainBone.setRotX(90.0F * Mth.DEG_TO_RAD);
                var isBaby = renderPassInfo.renderState().getOrDefaultGeckolibData(AgingGeoModel.IS_BABY, false);
                mainBone.setTranslateY(isBaby ? 4.0F : 6.0F);
            });
        }
    }

    @SuppressWarnings("OverrideOnly")
    @Override
    public void extractRenderState(SnailEntity entity, R entityRenderState, float partialTick) {
        super.extractRenderState(entity, entityRenderState, partialTick);
        if (entity.behaviour(ClimbingBehaviour.class).isClimbing()) {
            var wallFace = entity.getClimbingWallFace();
            if (wallFace != null) {
                entityRenderState.addGeckolibData(DataTickets.ENTITY_BODY_YAW, wallFace.toYRot());
            }
        }
        entityRenderState.addGeckolibData(SNAIL_IS_CLIMBING, entity.onClimbable() && !entity.onGround());
        entityRenderState.addGeckolibData(SNAIL_IS_GARY, entity.isGaryVariant());
    }

    @Override
    public float getMotionAnimThreshold(SnailEntity animatable) {
        return 0.005f;
    }
}
