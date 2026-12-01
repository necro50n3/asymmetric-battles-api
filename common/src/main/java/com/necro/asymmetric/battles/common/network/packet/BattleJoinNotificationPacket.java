package com.necro.asymmetric.battles.common.network.packet;

import com.cobblemon.mod.common.api.net.ClientNetworkPacketHandler;
import com.cobblemon.mod.common.api.net.NetworkPacket;
import com.cobblemon.mod.common.battles.BattleFormat;
import com.cobblemon.mod.common.client.render.ClientPlayerIcon;
import com.necro.asymmetric.battles.common.AsymmetricBattlesAPI;
import com.necro.asymmetric.battles.common.battle.client.ClientJoinRequest;
import com.necro.asymmetric.battles.common.battle.client.ClientJoinRequests;
import com.necro.asymmetric.battles.common.network.ClientPacket;
import net.minecraft.client.Minecraft;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.ResourceLocation;
import org.jetbrains.annotations.NotNull;

import java.util.UUID;

public record BattleJoinNotificationPacket(UUID requestId, UUID senderId, int expiryTime, BattleFormat format) implements ClientPacket, NetworkPacket<BattleJoinNotificationPacket>, ClientNetworkPacketHandler<BattleJoinExpiredPacket> {
    public static final ResourceLocation ID = ResourceLocation.fromNamespaceAndPath(AsymmetricBattlesAPI.MODID, "battle_join_notification");
    public static final Type<BattleJoinNotificationPacket> PACKET_TYPE = new Type<>(ID);
    public static final StreamCodec<RegistryFriendlyByteBuf, BattleJoinNotificationPacket> CODEC = StreamCodec.ofMember(BattleJoinNotificationPacket::write, BattleJoinNotificationPacket::read);

    public void write(RegistryFriendlyByteBuf buf) {
        buf.writeUUID(this.requestId);
        buf.writeUUID(this.senderId);
        buf.writeInt(this.expiryTime);
        this.format.saveToBuffer(buf);
    }

    public static BattleJoinNotificationPacket read(RegistryFriendlyByteBuf buf) {
        return new BattleJoinNotificationPacket(buf.readUUID(), buf.readUUID(), buf.readInt(), BattleFormat.Companion.loadFromBuffer(buf));
    }

    @Override
    public void handle() {
        ClientJoinRequest request = new ClientJoinRequest(this.requestId, this.senderId, this.expiryTime, this.format);
        ClientJoinRequests.JOIN_REQUESTS.put(this.senderId, request);
        ClientPlayerIcon.Companion.update(this.senderId);
    }

    @Override
    public @NotNull ResourceLocation getId() {
        return ID;
    }

    @Override
    public void encode(@NotNull RegistryFriendlyByteBuf registryFriendlyByteBuf) {
        this.write(registryFriendlyByteBuf);
    }

    @Override
    public void handle(@NotNull BattleJoinExpiredPacket packet, @NotNull Minecraft minecraft) {
        packet.handle();
    }
}
