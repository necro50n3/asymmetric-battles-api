package com.necro.asymmetric.battles.common.battle.multi;

import com.cobblemon.mod.common.Cobblemon;
import com.cobblemon.mod.common.api.battles.model.PokemonBattle;
import com.cobblemon.mod.common.api.battles.model.actor.BattleActor;
import com.cobblemon.mod.common.api.interaction.RequestManager;
import com.cobblemon.mod.common.api.net.NetworkPacket;
import com.cobblemon.mod.common.battles.BattleRegistry;
import com.cobblemon.mod.common.util.PlayerExtensionsKt;
import com.necro.asymmetric.battles.common.api.AsymmetricAPI;
import com.necro.asymmetric.battles.common.api.BattleParticipant;
import com.necro.asymmetric.battles.common.api.actor.DummyBattleActor;
import com.necro.asymmetric.battles.common.network.packet.BattleJoinExpiredPacket;
import com.necro.asymmetric.battles.common.network.packet.BattleJoinNotificationPacket;
import net.minecraft.ChatFormatting;
import net.minecraft.server.level.ServerPlayer;
import org.jetbrains.annotations.NotNull;

import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class JoinManager extends RequestManager<MultiBattleJoinRequest> {
    public static final JoinManager INSTANCE = new JoinManager();

    private final Map<UUID, UUID> selectedLead = new HashMap<>();

    private JoinManager() {
        RequestManager.Companion.register(this);
    }

    @Override
    protected @NotNull NetworkPacket<?> expirationPacket(@NotNull MultiBattleJoinRequest request) {
        return new BattleJoinExpiredPacket(request.getRequestID());
    }

    @Override
    protected @NotNull NetworkPacket<?> notificationPacket(@NotNull MultiBattleJoinRequest request) {
        return new BattleJoinNotificationPacket(request.getRequestID(), request.getSenderID(), request.getExpiryTime());
    }

    @Override
    public void onDecline(MultiBattleJoinRequest request) {
        request.notifySender(true, "decline.sender", request.getReceiver().getName().copy().withStyle(ChatFormatting.AQUA), request.getBattleFormat().getBattleType().getDisplayName());
        request.notifyReceiver(false, "decline.receiver", request.getSender().getName().copy().withStyle(ChatFormatting.AQUA), request.getBattleFormat().getBattleType().getDisplayName());
    }

    @Override
    public void onSend(MultiBattleJoinRequest request) {
        request.notifySender(false, "sent", request.getReceiver().getName().copy().withStyle(ChatFormatting.AQUA), request.getBattleFormat().getBattleType().getDisplayName());
        request.notifyReceiver(false, "received", request.getSender().getName().copy().withStyle(ChatFormatting.AQUA), request.getBattleFormat().getBattleType().getDisplayName());
    }

    @Override
    public void onAccept(MultiBattleJoinRequest request) {
        PokemonBattle battle = BattleRegistry.getBattleByParticipatingPlayer(request.getReceiver());
        if (battle == null) return;
        BattleActor playerActor = battle.getActor(request.getReceiver());
        if (playerActor == null) return;
        int slot;
        if (playerActor.getSide() == battle.getSide1()) slot = playerActor == battle.getSide1().getActors()[0] ? 3 : 1;
        else slot = playerActor == battle.getSide2().getActors()[0] ? 4 : 2;
        AsymmetricAPI.setMultiBattleActor(BattleParticipant.player(request.getSender(), this.selectedLead.get(request.getSenderID()), battle.getFormat().getAdjustLevel()).toActor(), battle, slot);
    }

    @Override
    public boolean isValidInteraction(@NotNull ServerPlayer player, @NotNull ServerPlayer target) {
        return PlayerExtensionsKt.canInteractWith(player, target, Cobblemon.config.getBattlePvPMaxDistance());
    }

    @Override
    public boolean canAccept(MultiBattleJoinRequest request) {
        if (PlayerExtensionsKt.party(request.getReceiver()).toGappyList().stream().noneMatch(pokemon -> pokemon != null && !pokemon.isFainted())) {
            request.notifySender(true, "error.insufficient_pokemon.other", request.getReceiver().getName().copy().withStyle(ChatFormatting.AQUA));
            request.notifyReceiver(true, "error.insufficient_pokemon.self");
            return false;
        }
        else if (PlayerExtensionsKt.party(request.getSender()).toGappyList().stream().noneMatch(pokemon -> pokemon != null && !pokemon.isFainted())) {
            request.notifySender(true, "error.insufficient_pokemon.self");
            request.notifyReceiver(true, "error.insufficient_pokemon.other", request.getSender().getName().copy().withStyle(ChatFormatting.AQUA));
            return false;
        }

        PokemonBattle battle = BattleRegistry.getBattleByParticipatingPlayer(request.getReceiver());
        if (battle == null || battle.getFormat().getBattleType().getActorsPerSide() == 1) return false;
        BattleActor actor = battle.getActor(request.getReceiver());
        if (actor == null) return false;
        if (Arrays.stream(actor.getSide().getActors()).anyMatch(DummyBattleActor.class::isInstance)) return true;
        else {
            request.notifySender(true, "error.no_space");
            request.notifyReceiver(true, "error.no_space");
        }
        return false;
    }

    @Override
    public boolean isBusy(@NotNull ServerPlayer player) {
        return PlayerExtensionsKt.isTrading(player);
    }

    public void setLead(ServerPlayer player, UUID lead) {
        this.selectedLead.put(player.getUUID(), lead);
    }
}
