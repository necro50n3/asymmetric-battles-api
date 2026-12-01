package com.necro.asymmetric.battles.common.battle.multi;

import com.cobblemon.mod.common.api.interaction.ServerPlayerActionRequest;
import com.cobblemon.mod.common.battles.BattleFormat;
import net.minecraft.server.level.ServerPlayer;
import org.jetbrains.annotations.NotNull;

import java.util.UUID;

public class MultiBattleJoinRequest implements ServerPlayerActionRequest {
    private final UUID requestID;
    private final ServerPlayer sender;
    private final ServerPlayer receiver;
    private final UUID selectedPokemonId;
    private final BattleFormat format;
    private final int expiryTime;

    public MultiBattleJoinRequest(ServerPlayer sender, ServerPlayer receiver, UUID selectedPokemonId, BattleFormat format, int expiryTime) {
        this.requestID = UUID.randomUUID();
        this.sender = sender;
        this.receiver = receiver;
        this.selectedPokemonId = selectedPokemonId;
        this.format = format;
        this.expiryTime = expiryTime;
    }

    public MultiBattleJoinRequest(ServerPlayer sender, ServerPlayer receiver, UUID selectedPokemonId, BattleFormat format) {
        this(sender, receiver, selectedPokemonId, format, 20);
    }

    @Override
    public @NotNull ServerPlayer getSender() {
        return this.sender;
    }

    @Override
    public @NotNull ServerPlayer getReceiver() {
        return this.receiver;
    }

    public @NotNull UUID getSelectedPokemonId() {
        return this.selectedPokemonId;
    }

    public @NotNull BattleFormat getBattleFormat() {
        return this.format;
    }

    @Override
    public @NotNull String getKey() {
        return "join";
    }

    @Override
    public int getExpiryTime() {
        return this.expiryTime;
    }

    @Override
    public @NotNull UUID getRequestID() {
        return this.requestID;
    }
}
