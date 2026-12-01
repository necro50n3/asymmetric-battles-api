package com.necro.asymmetric.battles.common.network.packet;

import com.cobblemon.mod.common.api.battles.model.PokemonBattle;
import com.cobblemon.mod.common.battles.BattleFormat;
import com.cobblemon.mod.common.battles.BattleRegistry;
import com.cobblemon.mod.common.pokemon.Pokemon;
import com.cobblemon.mod.common.util.PlayerExtensionsKt;
import com.necro.asymmetric.battles.common.AsymmetricBattlesAPI;
import com.necro.asymmetric.battles.common.battle.multi.JoinManager;
import com.necro.asymmetric.battles.common.battle.multi.MultiBattleJoinRequest;
import com.necro.asymmetric.battles.common.network.ServerPacket;
import com.necro.asymmetric.battles.common.util.AsymmetricUtils;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import org.jetbrains.annotations.NotNull;

import java.util.UUID;

public record BattleJoinPacket(int targetedEntityId, UUID selectedPokemonId, BattleFormat format) implements ServerPacket {
    public static final ResourceLocation ID = ResourceLocation.fromNamespaceAndPath(AsymmetricBattlesAPI.MODID, "battle_join");
    public static final Type<BattleJoinPacket> PACKET_TYPE = new Type<>(ID);
    public static final StreamCodec<RegistryFriendlyByteBuf, BattleJoinPacket> CODEC = StreamCodec.ofMember(BattleJoinPacket::write, BattleJoinPacket::read);

    @Override
    public @NotNull Type<? extends CustomPacketPayload> type() {
        return PACKET_TYPE;
    }

    public void write(RegistryFriendlyByteBuf buf) {
        buf.writeInt(this.targetedEntityId);
        buf.writeUUID(this.selectedPokemonId);
        this.format.saveToBuffer(buf);
    }

    public static BattleJoinPacket read(RegistryFriendlyByteBuf buf) {
        return new BattleJoinPacket(buf.readInt(), buf.readUUID(), BattleFormat.Companion.loadFromBuffer(buf));
    }

    @Override
    public void handle(ServerPlayer player) {
        Entity entity = player.level().getEntity(this.targetedEntityId);
        if (!(entity instanceof ServerPlayer target)) return;

        PokemonBattle battle =  BattleRegistry.getBattleByParticipatingPlayer(target);
        if (battle == null || !battle.isPvW() || !AsymmetricUtils.isFormat(battle, "multi", "horde")) return;

        Pokemon leadingPokemon = PlayerExtensionsKt.party(player).get(this.selectedPokemonId);
        if (leadingPokemon == null) return;

        JoinManager.INSTANCE.setLead(player, leadingPokemon.getUuid());
        MultiBattleJoinRequest request = new MultiBattleJoinRequest(player, target, leadingPokemon.getUuid(), this.format);
        JoinManager.INSTANCE.sendRequest(request);
    }
}
