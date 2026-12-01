package com.necro.asymmetric.battles.common.battle.client;

import org.jetbrains.annotations.Nullable;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class ClientJoinRequests {
    public static final Map<UUID, ClientJoinRequest> JOIN_REQUESTS = new HashMap<>();

    public static @Nullable ClientJoinRequest getRequestFrom(UUID player) {
        return JOIN_REQUESTS.get(player);
    }
}
