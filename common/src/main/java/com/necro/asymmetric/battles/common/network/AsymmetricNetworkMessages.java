package com.necro.asymmetric.battles.common.network;

import com.cobblemon.mod.common.api.battles.model.actor.BattleActor;
import com.necro.asymmetric.battles.common.network.packet.MultiBattleActorUpdatePacket;
import com.necro.asymmetric.battles.common.util.QuintConsumer;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;

import java.util.Set;
import java.util.function.BiConsumer;
import java.util.function.Consumer;

public class AsymmetricNetworkMessages {
    public static Consumer<CustomPacketPayload> SEND_TO_SERVER;
    public static BiConsumer<MinecraftServer, CustomPacketPayload> SEND_TO_ALL;
    public static BiConsumer<ServerPlayer, CustomPacketPayload> SEND_TO_PLAYER;

    public static final Set<PacketRegistration<? extends ClientPacket>> S2C_PACKETS = Set.of(
        new PacketRegistration<>(MultiBattleActorUpdatePacket.PACKET_TYPE, MultiBattleActorUpdatePacket.CODEC)
    );
    public static final Set<PacketRegistration<? extends ServerPacket>> C2S_PACKETS = Set.of();

    public static final QuintConsumer<ServerPlayer, Integer, Integer, Boolean, BattleActor> BATTLE_ACTOR_UPDATE = (player, side, slot, isAlly, actor) ->
        SEND_TO_PLAYER.accept(player, new MultiBattleActorUpdatePacket(side, slot, isAlly, actor));

    public record PacketRegistration<T extends CustomPacketPayload>(CustomPacketPayload.Type<T> type, StreamCodec<? super RegistryFriendlyByteBuf, T> codec) {}
}
