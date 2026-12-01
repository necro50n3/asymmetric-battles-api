package com.necro.asymmetric.battles.common.network.packet;

import com.cobblemon.mod.common.api.net.ClientNetworkPacketHandler;
import com.cobblemon.mod.common.api.net.NetworkPacket;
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

import java.util.Iterator;
import java.util.Map;
import java.util.UUID;

public record BattleJoinExpiredPacket(UUID requestId) implements ClientPacket, NetworkPacket<BattleJoinExpiredPacket>, ClientNetworkPacketHandler<BattleJoinExpiredPacket> {
    public static final ResourceLocation ID = ResourceLocation.fromNamespaceAndPath(AsymmetricBattlesAPI.MODID, "battle_join_cancelled");
    public static final Type<BattleJoinExpiredPacket> PACKET_TYPE = new Type<>(ID);
    public static final StreamCodec<RegistryFriendlyByteBuf, BattleJoinExpiredPacket> CODEC = StreamCodec.ofMember(BattleJoinExpiredPacket::write, BattleJoinExpiredPacket::read);

    public void write(RegistryFriendlyByteBuf buf) {
        buf.writeUUID(this.requestId);
    }

    public static BattleJoinExpiredPacket read(RegistryFriendlyByteBuf buf) {
        return new BattleJoinExpiredPacket(buf.readUUID());
    }

    @Override
    public void handle() {
        Iterator<Map.Entry<UUID, ClientJoinRequest>> iter = ClientJoinRequests.JOIN_REQUESTS.entrySet().iterator();
        while (iter.hasNext()) {
            Map.Entry<UUID, ClientJoinRequest> entry = iter.next();
            UUID player = entry.getKey();
            if (entry.getValue().getRequestID() == this.requestId) {
                iter.remove();
                ClientPlayerIcon.Companion.update(player);
            }
        }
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
