package io.github.bonsaistudi0s.crittersandcompanions.common.network;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

import org.jetbrains.annotations.NotNull;

import dev.architectury.networking.NetworkManager;
import io.github.bonsaistudi0s.crittersandcompanions.CrittersAndCompanions;
import io.github.bonsaistudi0s.crittersandcompanions.common.extension.ISilkLeashed;

public record ClientboundSilkLeashedPacket(int entityId, boolean isSilkLeashed) implements CustomPacketPayload {

    public static final TypeAndCodec<FriendlyByteBuf, ClientboundSilkLeashedPacket> TYPE = new TypeAndCodec<>(
            new Type<>(CrittersAndCompanions.createId("silk_leashed")),
            StreamCodec.composite(
                    ByteBufCodecs.VAR_INT,
                    ClientboundSilkLeashedPacket::entityId,
                    ByteBufCodecs.BOOL,
                    ClientboundSilkLeashedPacket::isSilkLeashed,
                    ClientboundSilkLeashedPacket::new
            )
    );

    @Override
    public @NotNull Type<? extends CustomPacketPayload> type() {
        return TYPE.type();
    }

    public void handle(NetworkManager.PacketContext context) {
        context.queue(() -> {
            var level = context.getPlayer().level();
            if (level.getEntity(this.entityId) instanceof ISilkLeashed silkLeashed) {
                silkLeashed.cac$setSilkLeashed(this.isSilkLeashed);
            }
        });
    }
}
