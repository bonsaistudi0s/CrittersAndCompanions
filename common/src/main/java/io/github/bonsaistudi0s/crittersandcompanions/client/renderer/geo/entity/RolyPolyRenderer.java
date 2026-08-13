package io.github.bonsaistudi0s.crittersandcompanions.client.renderer.geo.entity;

import io.github.bonsaistudi0s.crittersandcompanions.CrittersAndCompanions;
import io.github.bonsaistudi0s.crittersandcompanions.client.model.geo.AgedVariantGeoModel;
import io.github.bonsaistudi0s.crittersandcompanions.client.util.AnimationUtils;
import io.github.bonsaistudi0s.crittersandcompanions.common.entity.RolyPolyEntity;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import org.jspecify.annotations.NullMarked;
import software.bernie.geckolib.constant.DataTickets;
import software.bernie.geckolib.constant.dataticket.DataTicket;
import software.bernie.geckolib.renderer.GeoEntityRenderer;
import software.bernie.geckolib.renderer.base.BoneSnapshots;
import software.bernie.geckolib.renderer.base.GeoRenderState;
import software.bernie.geckolib.renderer.base.RenderPassInfo;

@NullMarked
public class RolyPolyRenderer<R extends LivingEntityRenderState & GeoRenderState> extends GeoEntityRenderer<RolyPolyEntity, R> {

    public static final DataTicket<Boolean> USE_ANIMATED_LEGS = DataTicket.create("use_animated_legs", Boolean.class);

    public RolyPolyRenderer(EntityRendererProvider.Context context) {
        super(context, new AgedVariantGeoModel<>(CrittersAndCompanions.createId("roly_poly")));
        withRenderLayer(new RolyPolyChestLayer<>(this));
    }

    @SuppressWarnings("OverrideOnly")
    @Override
    public void extractRenderState(RolyPolyEntity entity, R entityRenderState, float partialTick) {
        super.extractRenderState(entity, entityRenderState, partialTick);
        long instanceId = entityRenderState.getOrDefaultGeckolibData(DataTickets.ANIMATABLE_INSTANCE_ID, 0L);
        var animName = AnimationUtils.getCurrentAnimationName(entity, instanceId);

        var useAnimatedLegs = "walk".equals(animName) || "dance_2".equals(animName) || "flipped".equals(animName);
        entityRenderState.addGeckolibData(USE_ANIMATED_LEGS, useAnimatedLegs);
    }

    @Override
    public void adjustModelBonesForRender(RenderPassInfo<R> renderPassInfo, BoneSnapshots snapshots) {
        super.adjustModelBonesForRender(renderPassInfo, snapshots);

        boolean useAnimatedLegs = renderPassInfo.renderState().getOrDefaultGeckolibData(USE_ANIMATED_LEGS, false);

        snapshots.get("left_legs").ifPresent(snapshot -> snapshot.skipRender(useAnimatedLegs));
        snapshots.get("left_legs_walk").ifPresent(snapshot -> snapshot.skipRender(!useAnimatedLegs));
        snapshots.get("right_legs").ifPresent(snapshot -> snapshot.skipRender(useAnimatedLegs));
        snapshots.get("right_legs_walk").ifPresent(snapshot -> snapshot.skipRender(!useAnimatedLegs));
    }
}
