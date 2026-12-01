package com.necro.asymmetric.battles.common.network.packet;

import com.cobblemon.mod.common.entity.pokemon.PokemonEntity;
import com.cobblemon.mod.common.pokemon.Pokemon;
import com.cobblemon.mod.common.util.PlayerExtensionsKt;
import com.necro.asymmetric.battles.common.AsymmetricBattlesAPI;
import com.necro.asymmetric.battles.common.battle.multi.JoinManager;
import com.necro.asymmetric.battles.common.network.ServerPacket;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import org.jetbrains.annotations.NotNull;

import java.util.UUID;

public record BattleJoinResponsePacket(int targetedEntityId, UUID requestId, UUID selectedPokemonId, boolean accept) implements ServerPacket {
    public static final ResourceLocation ID = ResourceLocation.fromNamespaceAndPath(AsymmetricBattlesAPI.MODID, "battle_join_response");
    public static final Type<BattleJoinResponsePacket> PACKET_TYPE = new Type<>(ID);
    public static final StreamCodec<RegistryFriendlyByteBuf, BattleJoinResponsePacket> CODEC = StreamCodec.ofMember(BattleJoinResponsePacket::write, BattleJoinResponsePacket::read);

    @Override
    public @NotNull Type<? extends CustomPacketPayload> type() {
        return PACKET_TYPE;
    }

    public void write(RegistryFriendlyByteBuf buf) {
        buf.writeInt(this.targetedEntityId);
        buf.writeUUID(this.requestId);
        buf.writeUUID(this.selectedPokemonId);
        buf.writeBoolean(this.accept);
    }

    public static BattleJoinResponsePacket read(RegistryFriendlyByteBuf buf) {
        return new BattleJoinResponsePacket(buf.readInt(), buf.readUUID(), buf.readUUID(), buf.readBoolean());
    }

    @Override
    public void handle(ServerPlayer player) {
        Entity entity = player.level().getEntity(this.targetedEntityId);
        ServerPlayer target;
        if (entity instanceof PokemonEntity pokemon && pokemon.getOwner() instanceof ServerPlayer owner) target = owner;
        else if (entity instanceof ServerPlayer owner) target = owner;
        else return;

        Pokemon leadingPokemon = PlayerExtensionsKt.party(player).get(this.selectedPokemonId);
        if (leadingPokemon == null) return;

        JoinManager.INSTANCE.setLead(player, leadingPokemon.getUuid());
        if (this.accept) JoinManager.INSTANCE.acceptRequest(player, this.requestId, target);
        else JoinManager.INSTANCE.declineRequest(player, this.requestId);
    }
}
