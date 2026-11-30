package com.necro.asymmetric.battles.fabric.network;

import com.necro.asymmetric.battles.common.network.AsymmetricNetworkMessages;
import com.necro.asymmetric.battles.common.network.ClientPacket;
import com.necro.asymmetric.battles.common.network.ServerPacket;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;

public class AsymmetricNetworkMessagesFabric {
    public static void registerPayload() {
        AsymmetricNetworkMessages.S2C_PACKETS.forEach(AsymmetricNetworkMessagesFabric::registerS2C);
        AsymmetricNetworkMessages.C2S_PACKETS.forEach(AsymmetricNetworkMessagesFabric::registerC2S);

        init();
    }

    private static <T extends ClientPacket> void registerS2C(AsymmetricNetworkMessages.PacketRegistration<T> packet) {
        PayloadTypeRegistry.playS2C().register(packet.type(), packet.codec());
    }

    private static <T extends ServerPacket> void registerC2S(AsymmetricNetworkMessages.PacketRegistration<T> packet) {
        PayloadTypeRegistry.playC2S().register(packet.type(), packet.codec());
        ServerPlayNetworking.registerGlobalReceiver(packet.type(), AsymmetricNetworkMessagesFabric::handle);
    }

    public static void registerS2CPayload() {
        AsymmetricNetworkMessages.S2C_PACKETS.forEach(AsymmetricNetworkMessagesFabric::registerClient);
    }

    private static <T extends ClientPacket> void registerClient(AsymmetricNetworkMessages.PacketRegistration<T> packet) {
        ClientPlayNetworking.registerGlobalReceiver(packet.type(), AsymmetricNetworkMessagesFabric::handle);
    }

    public static void init() {
        AsymmetricNetworkMessages.SEND_TO_SERVER = AsymmetricNetworkMessagesFabric::sendPacketToServer;
        AsymmetricNetworkMessages.SEND_TO_ALL = AsymmetricNetworkMessagesFabric::sendPacketToAll;
        AsymmetricNetworkMessages.SEND_TO_PLAYER = AsymmetricNetworkMessagesFabric::sendPacketToPlayer;
    }

    public static void sendPacketToServer(CustomPacketPayload packet) {
        ClientPlayNetworking.send(packet);
    }

    public static void sendPacketToAll(MinecraftServer server, CustomPacketPayload packet) {
        server.getPlayerList().getPlayers().forEach(player -> ServerPlayNetworking.send(player, packet));
    }

    public static void sendPacketToPlayer(ServerPlayer player, CustomPacketPayload packet) {
        ServerPlayNetworking.send(player, packet);
    }

    private static void handle(ClientPacket packet, ClientPlayNetworking.Context context) {
        packet.handle();
    }

    private static void handle(ServerPacket packet, ServerPlayNetworking.Context context) {
        context.server().execute(() -> packet.handle(context.player()));
    }
}
