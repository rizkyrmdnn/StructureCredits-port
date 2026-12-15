package com.eccarrascon.structurecredits.network;

import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerPlayer;

public class StructureCreditsNet {
    public static final Identifier STRUCTURE_NAME_PACKET_ID =
            Identifier.fromNamespaceAndPath("structurecredits", "sync_structure_name");

    public record StructureNamePayload(String structureName) implements CustomPacketPayload {
        public static final Type<StructureNamePayload> TYPE = new Type<>(STRUCTURE_NAME_PACKET_ID);
        public static final StreamCodec<FriendlyByteBuf, StructureNamePayload> CODEC = StreamCodec.of(
                (buf, payload) -> buf.writeUtf(payload.structureName()),
                buf -> new StructureNamePayload(buf.readUtf())
        );

        @Override
        public Type<? extends CustomPacketPayload> type() {
            return TYPE;
        }
    }

    public static void registerPackets() {
        PayloadTypeRegistry.clientboundPlay().register(StructureNamePayload.TYPE, StructureNamePayload.CODEC);
    }

    public static void sendStructureName(ServerPlayer serverPlayer, String structureName) {
        ServerPlayNetworking.send(serverPlayer, new StructureNamePayload(structureName));
    }
}
