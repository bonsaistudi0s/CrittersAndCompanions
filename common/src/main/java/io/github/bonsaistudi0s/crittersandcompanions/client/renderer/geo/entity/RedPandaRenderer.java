package io.github.bonsaistudi0s.crittersandcompanions.client.renderer.geo.entity;

import io.github.bonsaistudi0s.crittersandcompanions.CrittersAndCompanions;
import io.github.bonsaistudi0s.crittersandcompanions.client.model.geo.AgingGeoModel;
import io.github.bonsaistudi0s.crittersandcompanions.client.util.AnimationUtils;
import io.github.bonsaistudi0s.crittersandcompanions.common.entity.RedPandaEntity;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;
import org.jspecify.annotations.NullMarked;
import software.bernie.geckolib.constant.dataticket.DataTicket;
import software.bernie.geckolib.renderer.GeoEntityRenderer;
import software.bernie.geckolib.renderer.base.BoneSnapshots;
import software.bernie.geckolib.renderer.base.GeoRenderState;
import software.bernie.geckolib.renderer.base.RenderPassInfo;

@NullMarked
public class RedPandaRenderer<R extends LivingEntityRenderState & GeoRenderState> extends GeoEntityRenderer<RedPandaEntity, R> {

    public static final DataTicket<Boolean> IS_SLEEPING = DataTicket.create("red_panda_is_sleeping", Boolean.class);

    private final Identifier sleepingTexture;

    public RedPandaRenderer(EntityRendererProvider.Context renderManager) {
        super(renderManager, new AgingGeoModel<>(CrittersAndCompanions.createId("red_panda")));
        this.sleepingTexture = CrittersAndCompanions.createId("textures/entity/red_panda_sleeping.png");
    }

    @Override
    public Identifier getTextureLocation(R renderState) {
        boolean isBaby = renderState.isBaby;
        boolean isSleeping = renderState.getOrDefaultGeckolibData(IS_SLEEPING, false);
        if (!isBaby && isSleeping) {
            return this.sleepingTexture;
        }
        return super.getTextureLocation(renderState);
    }

    @SuppressWarnings("OverrideOnly")
    @Override
    public void extractRenderState(RedPandaEntity entity, R entityRenderState, float partialTick) {
        super.extractRenderState(entity, entityRenderState, partialTick);
        entityRenderState.addGeckolibData(IS_SLEEPING, entity.isSleeping());
    }

    @Override
    public void adjustModelBonesForRender(RenderPassInfo<R> renderPassInfo, BoneSnapshots snapshots) {
        super.adjustModelBonesForRender(renderPassInfo, snapshots);

        boolean isSleeping = renderPassInfo.renderState().getOrDefaultGeckolibData(IS_SLEEPING, false);
        
        if (!isSleeping) {
            snapshots.get("head").ifPresent(head -> {
                snapshots.get("head_rotation").ifPresent(headRotation -> {
                    snapshots.get("head_axis_align").ifPresent(headAxisAlign -> {
                        // rotation values for head_axis_align to make head_rotation have a world-space rotation of 0, 0, 0
                        var axisAlign = AnimationUtils.calculateInverseWorldRotation(headAxisAlign.getBone());
                        headAxisAlign.setRotX(axisAlign.x);
                        headAxisAlign.setRotY(axisAlign.y);
                        headAxisAlign.setRotZ(axisAlign.z);

                        // counteract animation compensation on head for parent bone rotations
                        head.setRotX(head.getRotX() - axisAlign.x);
                        head.setRotY(head.getRotY() - axisAlign.y);
                        head.setRotZ(head.getRotZ() - axisAlign.z);

                        headRotation.setRotX(-renderPassInfo.renderState().xRot * Mth.DEG_TO_RAD);
                        headRotation.setRotY(-renderPassInfo.renderState().yRot * Mth.DEG_TO_RAD);
                    });
                });
            });
        }
    }
}
