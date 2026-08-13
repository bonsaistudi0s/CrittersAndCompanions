package io.github.bonsaistudi0s.crittersandcompanions.client.renderer.geo.entity;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import io.github.bonsaistudi0s.crittersandcompanions.CrittersAndCompanions;
import io.github.bonsaistudi0s.crittersandcompanions.client.model.geo.AgingGeoModel;
import io.github.bonsaistudi0s.crittersandcompanions.common.entity.OtterEntity;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import org.jspecify.annotations.NullMarked;
import org.jspecify.annotations.Nullable;
import software.bernie.geckolib.cache.model.GeoBone;
import software.bernie.geckolib.constant.DataTickets;
import software.bernie.geckolib.constant.dataticket.DataTicket;
import software.bernie.geckolib.renderer.GeoEntityRenderer;
import software.bernie.geckolib.renderer.base.BoneSnapshots;
import software.bernie.geckolib.renderer.base.GeoRenderState;
import software.bernie.geckolib.renderer.base.PerBoneRender;
import software.bernie.geckolib.renderer.base.RenderPassInfo;
import software.bernie.geckolib.renderer.layer.GeoRenderLayer;

import java.util.EnumMap;
import java.util.function.BiConsumer;

@NullMarked
public class OtterRenderer<R extends LivingEntityRenderState & GeoRenderState> extends GeoEntityRenderer<OtterEntity, R> {

    public static final DataTicket<Boolean> IS_FLOATING = DataTicket.create("otter_is_floating", Boolean.class);
    public static final DataTicket<Boolean> IS_EATING = DataTicket.create("otter_is_eating", Boolean.class);

    public OtterRenderer(EntityRendererProvider.Context context) {
        super(context, new AgingGeoModel<>(CrittersAndCompanions.createId("otter")));
        withRenderLayer(new GeoRenderLayer<>(this) {
            @SuppressWarnings("unchecked")
            @Override
            public void addRenderData(OtterEntity animatable, @Nullable Void relatedObject, R renderState, float partialTick) {
                EnumMap<EquipmentSlot, ItemStack> equipment = renderState.getGeckolibData(DataTickets.EQUIPMENT_BY_SLOT);
                if (equipment == null) {
                    equipment = new EnumMap<>(EquipmentSlot.class);
                }
                equipment.put(EquipmentSlot.MAINHAND, animatable.getMainHandItem());
                renderState.addGeckolibData(DataTickets.EQUIPMENT_BY_SLOT, equipment);
            }

            @SuppressWarnings("unchecked")
            @Override
            public void addPerBoneRender(RenderPassInfo<R> renderPassInfo, BiConsumer<GeoBone, PerBoneRender<R>> consumer) {
                renderPassInfo.model().getBone("held_item").ifPresent(heldItemBone -> {
                    EnumMap<EquipmentSlot, ItemStack> equipment = renderPassInfo.renderState().getGeckolibData(
                            DataTickets.EQUIPMENT_BY_SLOT);
                    var stack = equipment != null ? equipment.get(EquipmentSlot.MAINHAND) : null;
                    if (stack != null && !stack.isEmpty()) {
                        consumer.accept(
                                heldItemBone, (passInfo, targetBone, renderTasks) -> {
                                    var poseStack = passInfo.poseStack();
                                    poseStack.pushPose();
                                    targetBone.translateAwayFromPivotPoint(poseStack);
                                    poseStack.scale(0.5f, 0.5f, 0.5f);
                                    poseStack.translate(0.05D, 0.2D, -0.9D);
                                    poseStack.mulPose(Axis.XP.rotationDegrees(-90.0F));
                                    poseStack.mulPose(Axis.YP.rotationDegrees(180.0F));

                                    if (passInfo.renderState().isBaby) {
                                        poseStack.translate(0.0D, -0.6D, 0.0D);
                                    } else {
                                        poseStack.translate(0.0D, -0.125D, 0.0D);
                                    }

                                    var stackRenderState = new ItemStackRenderState();
                                    Minecraft.getInstance().getItemModelResolver().updateForTopItem(
                                            stackRenderState,
                                            stack,
                                            ItemDisplayContext.THIRD_PERSON_RIGHT_HAND,
                                            Minecraft.getInstance().level,
                                            null,
                                            (int) (long) passInfo.renderState().getOrDefaultGeckolibData(
                                                    DataTickets.ANIMATABLE_INSTANCE_ID, 0L)
                                    );
                                    stackRenderState.submit(
                                            poseStack,
                                            renderTasks,
                                            passInfo.packedLight(),
                                            OverlayTexture.NO_OVERLAY,
                                            0
                                    );

                                    poseStack.popPose();
                                }
                        );
                    }
                });
            }
        });
    }

    @SuppressWarnings("OverrideOnly")
    @Override
    public void extractRenderState(OtterEntity entity, R entityRenderState, float partialTick) {
        super.extractRenderState(entity, entityRenderState, partialTick);
        entityRenderState.addGeckolibData(IS_FLOATING, entity.isFloating());
        entityRenderState.addGeckolibData(IS_EATING, entity.isEating());
    }

    @Override
    public void adjustModelBonesForRender(RenderPassInfo<R> renderPassInfo, BoneSnapshots snapshots) {
        super.adjustModelBonesForRender(renderPassInfo, snapshots);

        var isInWater = renderPassInfo.renderState().isInWater;
        boolean isFloating = renderPassInfo.renderState().getOrDefaultGeckolibData(IS_FLOATING, false);
        boolean isEating = renderPassInfo.renderState().getOrDefaultGeckolibData(IS_EATING, false);
        var isMoving = renderPassInfo.renderState().walkAnimationSpeed > 0.05F;

        // This bone rotation predicate should be done separately as it could be overlapped with the net head azimuth
        snapshots.get("main").ifPresent(root -> {
            if (!isInWater && !isFloating) {
                // Hard bypasses all rotations of the core bone on land so the whole body stays in the default rotation,
                // thus preventing random pitch spikes (that basically happen when the otter is moving its head). Another
                // option is to cage the rots based on the otter state (more robust), but this impl requires less code
                root.setRotX(0);
                root.setRotY(0);
                root.setRotZ(0); // Prevents wobble on +Z coordinates (probably residual?)
            }
        });

        // Enables the yaw by default everywhere everytime, while the pitch is only computed inside water
        snapshots.get(isInWater ? "main" : "head").ifPresent(headOrMain -> {
            if (!isEating && !isFloating) {
                // Yaw is clamped within a minimal side rotation to avoid jittery which could lead to the head bone
                // to tweak a bit
                var yaw = Mth.clamp(-renderPassInfo.renderState().yRot, -35.0F, 35.0F);
                // Pitch is only computed inside water as it's the only condition where the otter should rotate
                var pitch = isInWater ? Mth.clamp(-renderPassInfo.renderState().xRot, -90.0F, 90.0F) : 0.0F;

                // Damping
                if (!isInWater && isMoving) {
                    yaw *= 0.6F;
                }

                headOrMain.setRotY(yaw * Mth.DEG_TO_RAD);
                headOrMain.setRotX(pitch * Mth.DEG_TO_RAD);
            }
        });
    }
}