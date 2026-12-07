package io.github.bonsaistudi0s.crittersandcompanions.common.handler;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySelector;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

import java.util.OptionalInt;

import io.github.bonsaistudi0s.crittersandcompanions.common.entity.DumboOctopusEntity;
import io.github.bonsaistudi0s.crittersandcompanions.common.entity.KoiFishEntity;
import io.github.bonsaistudi0s.crittersandcompanions.common.extension.IBubbleState;
import io.github.bonsaistudi0s.crittersandcompanions.common.extension.IGrapplingState;
import io.github.bonsaistudi0s.crittersandcompanions.common.extension.ISilkLeashed;
import io.github.bonsaistudi0s.crittersandcompanions.common.network.*;
import io.github.bonsaistudi0s.crittersandcompanions.common.util.ParticleUtils;

public class PlayerHandler {

    public static void onPlayerTick(Player player) {
        if (player.level().isClientSide()) {
            if (player.tickCount % 2 == 0 && player instanceof IBubbleState bubbleState && bubbleState.isBubbleActive()) {
                ParticleUtils.drawPotionEffectLikeParticles(
                        ParticleTypes.BUBBLE,
                        player.level(),
                        AABB.ofSize(player.getEyePosition(), 1.0D, 1.0D, 1.0D),
                        Vec3.ZERO,
                        1
                );
            }
        } else {
            var nearKoiFishes = player.level().getEntitiesOfClass(KoiFishEntity.class, player.getBoundingBox().inflate(10.0D), EntitySelector.ENTITY_STILL_ALIVE);
            if (nearKoiFishes.size() >= 3) {
                player.addEffect(new MobEffectInstance(MobEffects.LUCK, 210, 0, false, false));
            }
        }
    }

    public static void onPlayerStartTracking(Entity target, Entity from) {
        if (target instanceof ISilkLeashed silk && from instanceof ServerPlayer player) {
            if (silk.cac$isSilkLeashed()) {
                CACPacketHandler.sendToPlayer(player, new ClientboundSilkLeashedPacket(target.getId(), true));
            }
        }

        if (target instanceof Player trackedPlayer && from instanceof ServerPlayer fromPlayer) {
            var bubbleState = (IBubbleState) trackedPlayer;
            var grappleState = (IGrapplingState) trackedPlayer;

            CACPacketHandler.sendToPlayer(fromPlayer, new ClientboundBubbleStatePacket(bubbleState.isBubbleActive(), trackedPlayer.getId(), OptionalInt.empty()));
            CACPacketHandler.sendToPlayer(fromPlayer, new ClientboundGrapplingStatePacket(grappleState.getHook() != null ? OptionalInt.of(grappleState.getHook().getId()) : OptionalInt.empty(), trackedPlayer.getId()));
        }
    }

    public static void onPlayerStopTracking(Entity target, Entity by) {
        if (target instanceof DumboOctopusEntity dumboOctopus) {
            if (dumboOctopus.getBubbledPlayer() == by) {
                dumboOctopus.sendBubble((ServerPlayer) by, false);
            }
        }
    }
}
