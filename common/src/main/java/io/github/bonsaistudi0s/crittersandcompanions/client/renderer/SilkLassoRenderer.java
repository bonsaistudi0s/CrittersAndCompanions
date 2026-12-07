package io.github.bonsaistudi0s.crittersandcompanions.client.renderer;

import static com.mojang.math.Constants.DEG_TO_RAD;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;

import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.state.CameraRenderState;
import net.minecraft.core.BlockPos;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.LightLayer;
import net.minecraft.world.phys.Vec3;

import org.joml.Quaternionf;
import org.joml.Vector3f;
import org.jspecify.annotations.NullMarked;
import org.jspecify.annotations.Nullable;

import io.github.bonsaistudi0s.crittersandcompanions.common.entity.SilkLassoEntity;
import io.github.bonsaistudi0s.crittersandcompanions.common.item.SilkLassoItem;

@NullMarked
public class SilkLassoRenderer extends EntityRenderer<SilkLassoEntity, SilkLassoRenderer.SilkLassoRenderState> {

    public static final float SILK_R = 0.94F;
    public static final float SILK_G = 0.92F;
    public static final float SILK_B = 1.0F;
    public static final float SILK_STRIPE_DARK = 0.80F;
    public static final float SILK_STRIPE_LIGHT = 0.95F;

    private static final float ROPE_THICKNESS = 0.05F;
    private static final float HALF_ROPE = ROPE_THICKNESS / 2.0F;

    public SilkLassoRenderer(EntityRendererProvider.Context context) {
        super(context);
    }

    public static class SilkLassoRenderState extends EntityRenderState {
        public @Nullable Vec3 handOffset;
        public int handLight;
        public float flightTicks;
    }

    @Override
    public SilkLassoRenderState createRenderState() {
        return new SilkLassoRenderState();
    }

    @Override
    protected boolean affectedByCulling(SilkLassoEntity entity) {
        return false;
    }

    public static void applyFirstPersonAnimation(
            PoseStack poseStack,
            AbstractClientPlayer player,
            float partialTick,
            InteractionHand hand,
            ItemStack stack
    ) {
        if (!player.isUsingItem() || player.getUsedItemHand() != hand) {
            return;
        }

        var ticksUsed = (float) (stack.getUseDuration(player) - player.getUseItemRemainingTicks()) + partialTick;
        if (ticksUsed <= 0.0F) {
            return;
        }

        var charge = Mth.clamp(ticksUsed / SilkLassoItem.FULL_CHARGE_TICKS, 0.0F, 1.0F);
        var isRightArm = (player.getMainArm() == HumanoidArm.RIGHT) == (hand == InteractionHand.MAIN_HAND);
        var armDir = isRightArm ? 1.0F : -1.0F;

        var spinAngle = ticksUsed * 0.85F;
        var radius = 0.022F + charge * 0.018F;
        var cos = Mth.cos(spinAngle);
        var sin = Mth.sin(spinAngle);

        poseStack.translate(armDir * cos * radius, sin * (radius * 0.65F), (sin * 0.5F + cos * 0.5F) * (radius * 0.5F));
        poseStack.mulPose(Axis.XP.rotationDegrees(sin * 7.0F));
        poseStack.mulPose(Axis.YP.rotationDegrees(armDir * cos * 8.0F));
        poseStack.mulPose(Axis.ZP.rotationDegrees(armDir * (sin * 5.0F + charge * 8.0F)));

        if (ticksUsed >= SilkLassoItem.FULL_CHARGE_TICKS) {
            var tremor = Mth.sin(ticksUsed * 3.5F) * 0.0025F;
            poseStack.translate(tremor, tremor * 0.5F, -tremor);
        }
    }

    @Override
    public void extractRenderState(SilkLassoEntity entity, SilkLassoRenderState renderState, float partialTicks) {
        super.extractRenderState(entity, renderState, partialTicks);
        renderState.flightTicks = (float) entity.tickCount + partialTicks;

        var player = entity.getPlayerOwner();
        if (player != null) {
            var handPos = player.getRopeHoldPosition(partialTicks);
            renderState.handOffset = handPos.subtract(entity.getPosition(partialTicks));
            var handBlockPos = BlockPos.containing(handPos);
            renderState.handLight = LightTexture.pack(
                    entity.level().getBrightness(LightLayer.BLOCK, handBlockPos),
                    entity.level().getBrightness(LightLayer.SKY, handBlockPos)
            );
        } else {
            renderState.handOffset = null;
        }
    }

    @Override
    public void submit(SilkLassoRenderState renderState, PoseStack poseStack, SubmitNodeCollector submitNodeCollector, CameraRenderState cameraRenderState) {
        var halfSize = 0.45F + 0.27F * Math.min(renderState.flightTicks / 8.0F, 1.0F);

        var wobbleTime = renderState.flightTicks * 0.35F;
        var loopRotation = new Quaternionf()
                .rotateX(Mth.sin(wobbleTime) * 3.5F * DEG_TO_RAD)
                .rotateZ(Mth.cos(wobbleTime * 1.15F) * 3.5F * DEG_TO_RAD)
                .rotateY(((renderState.flightTicks * 30.0F) % 360.0F) * DEG_TO_RAD);

        if (renderState.handOffset != null) {
            var knotPos = loopRotation.transform(new Vector3f(halfSize, 0.0F, 0.0F));
            submitRope(poseStack, submitNodeCollector, knotPos, renderState.handOffset.toVector3f(), 0.40F, ROPE_THICKNESS, 24, renderState.lightCoords, renderState.handLight);
        }

        poseStack.pushPose();
        poseStack.mulPose(loopRotation);
        submitLoop(poseStack, submitNodeCollector, halfSize, renderState.lightCoords);
        poseStack.popPose();

        super.submit(renderState, poseStack, submitNodeCollector, cameraRenderState);
    }

    private static void addSilkVertex(VertexConsumer consumer, PoseStack.Pose pose, float x, float y, float z, float stripe, int light) {
        consumer.addVertex(pose, x, y, z).setColor(SILK_R * stripe, SILK_G * stripe, SILK_B * stripe, 1.0F).setLight(light);
    }

    public static void submitLoop(PoseStack poseStack, SubmitNodeCollector submitNodeCollector, float halfSize, int light) {
        var segmentsPerSide = 6;
        var corners = new float[][]{
                {1.0F, 1.0F},
                {-1.0F, 1.0F},
                {-1.0F, -1.0F},
                {1.0F, -1.0F}
        };

        submitNodeCollector.submitCustomGeometry(poseStack, RenderTypes.leash(), (pose, consumer) -> {
            for (var side = 0; side < 4; side++) {
                var c0 = corners[side];
                var c1 = corners[(side + 1) % 4];
                for (var seg = 0; seg < segmentsPerSide; seg++) {
                    var t = (float) seg / segmentsPerSide;
                    var x = Mth.lerp(t, c0[0], c1[0]) * halfSize;
                    var z = Mth.lerp(t, c0[1], c1[1]) * halfSize;
                    var stripe = ((side * segmentsPerSide + seg) % 2 == 0) ? SILK_STRIPE_DARK : SILK_STRIPE_LIGHT;
                    addSilkVertex(consumer, pose, x, -HALF_ROPE, z, stripe, light);
                    addSilkVertex(consumer, pose, x, HALF_ROPE, z, stripe, light);
                }
            }
            addSilkVertex(consumer, pose, corners[0][0] * halfSize, -HALF_ROPE, corners[0][1] * halfSize, SILK_STRIPE_DARK, light);
            addSilkVertex(consumer, pose, corners[0][0] * halfSize, HALF_ROPE, corners[0][1] * halfSize, SILK_STRIPE_DARK, light);
        });
        submitNodeCollector.submitCustomGeometry(poseStack, RenderTypes.leash(), (pose, consumer) -> {
            var inner = Math.max(0.0F, halfSize - HALF_ROPE);
            var outer = halfSize + HALF_ROPE;
            for (var side = 0; side < 4; side++) {
                var c0 = corners[side];
                var c1 = corners[(side + 1) % 4];
                for (var seg = 0; seg < segmentsPerSide; seg++) {
                    var t = (float) seg / segmentsPerSide;
                    var unitX = Mth.lerp(t, c0[0], c1[0]);
                    var unitZ = Mth.lerp(t, c0[1], c1[1]);
                    var stripe = ((side * segmentsPerSide + seg) % 2 == 0) ? SILK_STRIPE_DARK : SILK_STRIPE_LIGHT;
                    addSilkVertex(consumer, pose, inner * unitX, 0.0F, inner * unitZ, stripe, light);
                    addSilkVertex(consumer, pose, outer * unitX, 0.0F, outer * unitZ, stripe, light);
                }
            }
            addSilkVertex(consumer, pose, inner * corners[0][0], 0.0F, inner * corners[0][1], SILK_STRIPE_DARK, light);
            addSilkVertex(consumer, pose, outer * corners[0][0], 0.0F, outer * corners[0][1], SILK_STRIPE_DARK, light);
        });

        // small knot where the loop meets the line
        submitNodeCollector.submitCustomGeometry(poseStack, RenderTypes.leash(), (pose, consumer) -> {
            var kw = 0.035F;
            var stripe = (SILK_STRIPE_DARK + SILK_STRIPE_LIGHT) * 0.5F;
            addSilkVertex(consumer, pose, halfSize - kw, -kw, -kw, stripe, light);
            addSilkVertex(consumer, pose, halfSize - kw, kw, kw, stripe, light);
            addSilkVertex(consumer, pose, halfSize + kw, -kw, -kw, stripe, light);
            addSilkVertex(consumer, pose, halfSize + kw, kw, kw, stripe, light);
        });
    }

    public static void submitRope(
            PoseStack poseStack,
            SubmitNodeCollector submitNodeCollector,
            Vector3f from,
            Vector3f to,
            float sag,
            float thickness,
            int steps,
            int fromLight,
            int toLight
    ) {
        var lineDx = to.x - from.x;
        var lineDz = to.z - from.z;
        var horizDistSq = lineDx * lineDx + lineDz * lineDz;
        var halfWidth = thickness / 2.0F;
        float dx;
        float dz;
        if (horizDistSq > 1.0E-4F) {
            var invLen = Mth.invSqrt(horizDistSq);
            dx = lineDz * invLen * halfWidth;
            dz = lineDx * invLen * halfWidth;
        } else {
            dx = halfWidth;
            dz = 0.0F;
        }

        for (var strip = 0; strip < 2; strip++) {
            var isFirstStrip = strip == 0;
            var darkParity = strip;
            submitNodeCollector.submitCustomGeometry(poseStack, RenderTypes.leash(), (pose, consumer) -> {
                for (var i = 0; i <= steps; i++) {
                    var s = isFirstStrip ? i : steps - i;
                    var t = (float) s / steps;
                    var x = Mth.lerp(t, from.x, to.x);
                    var y = Mth.lerp(t, from.y, to.y) - sag * 4.0F * t * (1.0F - t);
                    var z = Mth.lerp(t, from.z, to.z);

                    var light = LightTexture.pack(
                            (int) Mth.lerp(t, LightTexture.block(fromLight), LightTexture.block(toLight)),
                            (int) Mth.lerp(t, LightTexture.sky(fromLight), LightTexture.sky(toLight))
                    );
                    var stripe = s % 2 == darkParity ? SILK_STRIPE_DARK : SILK_STRIPE_LIGHT;

                    addSilkVertex(consumer, pose, x - dx, isFirstStrip ? y + thickness : y, z + dz, stripe, light);
                    addSilkVertex(consumer, pose, x + dx, isFirstStrip ? y : y + thickness, z - dz, stripe, light);
                }
            });
        }
    }
}
