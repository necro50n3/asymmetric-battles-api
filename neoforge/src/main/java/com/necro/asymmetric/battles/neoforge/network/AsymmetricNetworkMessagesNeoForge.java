package com.necro.asymmetric.battles.neoforge.network;

import com.necro.asymmetric.battles.common.AsymmetricBattlesAPI;
import com.necro.asymmetric.battles.common.network.AsymmetricNetworkMessages;
import com.necro.asymmetric.battles.common.network.ClientPacket;
import com.necro.asymmetric.battles.common.network.ServerPacket;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import net.neoforged.neoforge.network.registration.PayloadRegistrar;

@EventBusSubscriber(modid = AsymmetricBattlesAPI.MODID)
public class AsymmetricNetworkMessagesNeoForge {
    @SubscribeEvent
    public static void register(RegisterPayloadHandlersEvent event) {
        final PayloadRegistrar payloadRegistrar = event.registrar(AsymmetricBattlesAPI.MODID).versioned("1.0.0").optional();
        AsymmetricNetworkMessages.S2C_PACKETS.forEach(packet -> AsymmetricNetworkMessagesNeoForge.registerS2C(payloadRegistrar, packet));
        AsymmetricNetworkMessages.C2S_PACKETS.forEach(packet -> AsymmetricNetworkMessagesNeoForge.registerC2S(payloadRegistrar, packet));

        init();
    }

    private static <T extends ClientPacket> void registerS2C(PayloadRegistrar payloadRegistrar, AsymmetricNetworkMessages.PacketRegistration<T> packet) {
        payloadRegistrar.playToClient(packet.type(), packet.codec(), AsymmetricNetworkMessagesNeoForge::handle);
    }

    private static <T extends ServerPacket> void registerC2S(PayloadRegistrar payloadRegistrar, AsymmetricNetworkMessages.PacketRegistration<T> packet) {
        payloadRegistrar.playToServer(packet.type(), packet.codec(), AsymmetricNetworkMessagesNeoForge::handle);
    }

    public static void init() {
        AsymmetricNetworkMessages.SEND_TO_SERVER = AsymmetricNetworkMessagesNeoForge::sendPacketToServer;
        AsymmetricNetworkMessages.SEND_TO_ALL = AsymmetricNetworkMessagesNeoForge::sendPacketToAll;
        AsymmetricNetworkMessages.SEND_TO_PLAYER = AsymmetricNetworkMessagesNeoForge::sendPacketToPlayer;
    }

    public static void sendPacketToServer(CustomPacketPayload packet) {
        PacketDistributor.sendToServer(packet);
    }

    public static void sendPacketToAll(MinecraftServer server, CustomPacketPayload packet) {
        PacketDistributor.sendToAllPlayers(packet);
    }

    public static void sendPacketToPlayer(ServerPlayer player, CustomPacketPayload packet) {
        PacketDistributor.sendToPlayer(player, packet);
    }

    private static void handle(ClientPacket packet, IPayloadContext context) {
        context.enqueueWork(packet::handle);
    }

    private static void handle(ServerPacket packet, IPayloadContext context) {
        context.enqueueWork(() -> packet.handle((ServerPlayer) context.player()));
    }
}