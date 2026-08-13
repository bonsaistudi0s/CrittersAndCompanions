package io.github.bonsaistudi0s.crittersandcompanions.common.network;

import dev.architectury.networking.NetworkManager;
import io.github.bonsaistudi0s.crittersandcompanions.CrittersAndCompanions;
import io.github.bonsaistudi0s.crittersandcompanions.common.entity.GrapplingHookEntity;
import io.github.bonsaistudi0s.crittersandcompanions.common.extension.IGrapplingState;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.world.entity.player.Player;

import java.util.OptionalInt;

public record ClientboundGrapplingStatePacket(OptionalInt hook, int playerId) implements CustomPacketPayload {

    public static final TypeAndCodec<FriendlyByteBuf, ClientboundGrapplingStatePacket> TYPE = new TypeAndCodec<>(
            new Type<>(CrittersAndCompanions.createId("grappling_state")),
            StreamCodec.composite(
                    CACCodecs.OPTIONAL_VAR_INT,
                    ClientboundGrapplingStatePacket::hook,
                    ByteBufCodecs.VAR_INT,
                    ClientboundGrapplingStatePacket::playerId,
                    ClientboundGrapplingStatePacket::new
            )
    );

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE.type();
    }

    public void handle(NetworkManager.PacketContext context) {
        context.queue(() -> {
            var level = context.getPlayer().level();
            var player = (Player) level.getEntity(playerId);

            if (!(player instanceof IGrapplingState grappleState)) {
                return;
            }

            hook.ifPresentOrElse(id -> {
                var entity = (GrapplingHookEntity) level.getEntity(id);
                grappleState.setHook(entity);
            }, () -> grappleState.setHook(null));
        });
    }

}
