package com.necro.asymmetric.battles.common.battle.client;

import com.cobblemon.mod.common.battles.BattleFormat;
import com.cobblemon.mod.common.client.requests.ClientPlayerActionRequest;
import net.minecraft.resources.ResourceLocation;
import org.jetbrains.annotations.NotNull;

import java.util.UUID;

import static com.cobblemon.mod.common.util.MiscUtilsKt.cobblemonResource;

public class ClientJoinRequest extends ClientPlayerActionRequest {
    private final UUID requestID;
    private final UUID senderID;
    private final int expiryTime;
    private final BattleFormat format;

    public ClientJoinRequest(UUID requestID, UUID senderID, int expiryTime, BattleFormat format) {
        super(expiryTime);
        this.requestID = requestID;
        this.senderID = senderID;
        this.expiryTime = expiryTime;
        this.format = format;
    }

    @Override
    public @NotNull UUID getRequestID() {
        return this.requestID;
    }

    @Override
    public @NotNull UUID getSenderID() {
        return this.senderID;
    }

    @Override
    public int getExpiryTime() {
        return this.expiryTime;
    }

    public BattleFormat format() {
        return this.format;
    }

    @Override
    public @NotNull ResourceLocation getTexture() {
        return cobblemonResource("textures/particle/request/icon_challenge.png");
    }
}
