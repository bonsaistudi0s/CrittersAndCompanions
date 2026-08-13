package io.github.bonsaistudi0s.crittersandcompanions.client.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;

import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.core.BlockPos;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.Leashable;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.LightLayer;
import net.minecraft.world.phys.Vec3;

import java.util.*;

import io.github.bonsaistudi0s.crittersandcompanions.common.extension.ISilkLeashState;


public class SilkLeashRenderer {

    public static final Map<LivingEntityRenderState, List<SilkLeashData>> SILK_LEASHES = new WeakHashMap<>();

    public static class SilkLeashData {
        public double d1, d2, yOffset;
        public float f, f1, f2;
        public int i, k, l;
    }

    public static void extractRenderState(Entity entity, LivingEntityRenderState state, float partialTicks) {
        if (entity instanceof LivingEntity livingEntity && entity instanceof ISilkLeashState leashState) {
            Set<LivingEntity> leashedByEntities = leashState.getLeashedByEntities();
            if (!leashedByEntities.isEmpty()) {
                List<SilkLeashData> list = new ArrayList<>();
                for (LivingEntity leashedBy : leashedByEntities) {
                    SilkLeashData data = new SilkLeashData();
                    Vec3 vec3 = leashedBy.getRopeHoldPosition(partialTicks);
                    double d0 = (double) (Mth.lerp(partialTicks, livingEntity.yBodyRotO, livingEntity.yBodyRot) * ((float) Math.PI / 180F)) + (Math.PI / 2D);
                    Vec3 vec31;
                    if (entity instanceof Leashable leashable) {
                        vec31 = leashable.getLeashOffset(partialTicks);
                    } else {
                        vec31 = new Vec3(0.0D, entity.getEyeHeight(), entity.getBbWidth() * 0.4F);
                    }
                    double d1 = Math.cos(d0) * vec31.z + Math.sin(d0) * vec31.x;
                    double d2 = Math.sin(d0) * vec31.z - Math.cos(d0) * vec31.x;
                    double d3 = Mth.lerp(partialTicks, entity.xo, entity.getX()) + d1;
                    double d4 = Mth.lerp(partialTicks, entity.yo, entity.getY()) + vec31.y;
                    double d5 = Mth.lerp(partialTicks, entity.zo, entity.getZ()) + d2;
                    data.d1 = d1;
                    data.d2 = d2;
                    data.yOffset = vec31.y;
                    data.f = (float) (vec3.x - d3);
                    data.f1 = (float) (vec3.y - d4);
                    data.f2 = (float) (vec3.z - d5);
                    BlockPos blockpos = BlockPos.containing(entity.getEyePosition(partialTicks));
                    BlockPos blockpos1 = BlockPos.containing(leashedBy.getEyePosition(partialTicks));
                    data.i = entity.level().getBrightness(LightLayer.BLOCK, blockpos);
                    data.k = entity.level().getBrightness(LightLayer.SKY, blockpos);
                    data.l = entity.level().getBrightness(LightLayer.SKY, blockpos1);
                    list.add(data);
                }
                SILK_LEASHES.put(state, list);
            }
        }
    }

    private static void addVertexPair(VertexConsumer vertexConsumer, PoseStack.Pose pose, float p_174310_, float p_174311_, float p_174312_, int p_174313_, int p_174315_, int p_174316_, float p_174318_, float p_174319_, float p_174320_, int p_174321_, boolean p_174322_, float gradient) {
        float f = (float) p_174321_ / 24.0F;
        int i = (int) Mth.lerp(f, (float) p_174313_, (float) 1);
        int j = (int) Mth.lerp(f, (float) p_174315_, (float) p_174316_);
        int k = LightTexture.pack(i, j);
        float f1 = p_174321_ % 2 == (p_174322_ ? 1 : 0) ? 0.7F : 1.0F;
        float r = 0.75F * f1 * gradient;
        float g = 0.72F * f1 * gradient;
        float b = 0.8F * f1 * gradient;
        float f5 = p_174310_ * f;
        float f6 = p_174311_ > 0.0F ? p_174311_ * f * f : p_174311_ - p_174311_ * (1.0F - f) * (1.0F - f);
        float f7 = p_174312_ * f;
        vertexConsumer.addVertex(pose, f5 - p_174319_, f6 + p_174318_, f7 + p_174320_).setColor(r, g, b, 1.0F).setLight(k);
        vertexConsumer.addVertex(pose, f5 + p_174319_, f6 + (float) 0.025 - p_174318_, f7 - p_174320_).setColor(r, g, b, 1.0F).setLight(k);
    }

    public static void submit(LivingEntityRenderState state, PoseStack poseStack, SubmitNodeCollector nodeCollector) {
        List<SilkLeashData> list = SILK_LEASHES.get(state);
        if (list != null && !list.isEmpty()) {
            for (SilkLeashData data : list) {
                poseStack.pushPose();
                poseStack.translate(data.d1, data.yOffset, data.d2);
                float f4 = (float) (1.0 / Math.sqrt(data.f * data.f + data.f2 * data.f2) * 0.025F / 2.0F);
                float f5 = data.f2 * f4;
                float f6 = data.f * f4;
                nodeCollector.submitCustomGeometry(poseStack, RenderTypes.leash(), (pose, vertexConsumer) -> {
                    for (int i1 = 0; i1 <= 24; ++i1) {
                        addVertexPair(vertexConsumer, pose, data.f, data.f1, data.f2, data.i, data.k, data.l, 0.025F, f5, f6, i1, false, 0.25F + 0.75F * (i1 / 24.0F));
                    }
                    for (int j1 = 24; j1 >= 0; --j1) {
                        addVertexPair(vertexConsumer, pose, data.f, data.f1, data.f2, data.i, data.k, data.l, 0.0F, f5, f6, j1, true, 0.25F + 0.75F * (j1 / 24.0F));
                    }
                });
                poseStack.popPose();
            }
        }
    }
}
