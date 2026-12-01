package com.necro.asymmetric.battles.common.network;

import com.cobblemon.mod.common.api.battles.model.actor.BattleActor;
import com.cobblemon.mod.common.battles.BattleFormat;
import com.necro.asymmetric.battles.common.network.packet.*;
import com.necro.asymmetric.battles.common.util.QuadConsumer;
import com.necro.asymmetric.battles.common.util.QuintConsumer;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import org.apache.logging.log4j.util.TriConsumer;

import java.util.Set;
import java.util.UUID;
import java.util.function.BiConsumer;
import java.util.function.Consumer;

public class AsymmetricNetworkMessages {
    public static Consumer<CustomPacketPayload> SEND_TO_SERVER;
    public static BiConsumer<MinecraftServer, CustomPacketPayload> SEND_TO_ALL;
    public static BiConsumer<ServerPlayer, CustomPacketPayload> SEND_TO_PLAYER;

    public static final Set<PacketRegistration<? extends ClientPacket>> S2C_PACKETS = Set.of(
        new PacketRegistration<>(MultiBattleActorUpdatePacket.PACKET_TYPE, MultiBattleActorUpdatePacket.CODEC),
        new PacketRegistration<>(BattleJoinExpiredPacket.PACKET_TYPE, BattleJoinExpiredPacket.CODEC),
        new PacketRegistration<>(BattleJoinNotificationPacket.PACKET_TYPE, BattleJoinNotificationPacket.CODEC)
    );
    public static final Set<PacketRegistration<? extends ServerPacket>> C2S_PACKETS = Set.of(
        new PacketRegistration<>(BattleJoinPacket.PACKET_TYPE, BattleJoinPacket.CODEC),
        new PacketRegistration<>(BattleJoinResponsePacket.PACKET_TYPE, BattleJoinResponsePacket.CODEC)
    );

    // S2C
    public static final QuintConsumer<ServerPlayer, Integer, Integer, Boolean, BattleActor> BATTLE_ACTOR_UPDATE = (player, side, slot, isAlly, actor) ->
        SEND_TO_PLAYER.accept(player, new MultiBattleActorUpdatePacket(side, slot, isAlly, actor));
    public static final BiConsumer<ServerPlayer, UUID> BATTLE_JOIN_EXPIRED = (player, requestId) -> SEND_TO_PLAYER.accept(player, new BattleJoinExpiredPacket(requestId));
    public static final QuintConsumer<ServerPlayer, UUID, UUID, Integer, BattleFormat> BATTLE_JOIN_NOTIFICATION = (player, requestId, senderId, expiryTime, format) ->
        SEND_TO_PLAYER.accept(player, new BattleJoinNotificationPacket(requestId, senderId, expiryTime, format));

    // C2S
    public static final TriConsumer<Integer, UUID, BattleFormat> BATTLE_JOIN = (targetId, selectedPokemonId, format) -> SEND_TO_SERVER.accept(new BattleJoinPacket(targetId, selectedPokemonId, format));
    public static final QuadConsumer<Integer, UUID, UUID, Boolean> BATTLE_JOIN_RESPONSE = (targetId, requestId, selectedPokemonId, accept) -> SEND_TO_SERVER.accept(new BattleJoinResponsePacket(targetId, requestId, selectedPokemonId, accept));

    public record PacketRegistration<T extends CustomPacketPayload>(CustomPacketPayload.Type<T> type, StreamCodec<? super RegistryFriendlyByteBuf, T> codec) {}
}
