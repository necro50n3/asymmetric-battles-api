package com.necro.asymmetric.battles.common.mixin.client;

import com.cobblemon.mod.common.client.requests.ClientPlayerActionRequest;
import com.cobblemon.mod.common.client.requests.ClientPlayerActionRequests;
import com.necro.asymmetric.battles.common.battle.client.ClientJoinRequest;
import com.necro.asymmetric.battles.common.battle.client.ClientJoinRequests;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.List;
import java.util.UUID;

@Mixin(ClientPlayerActionRequests.class)
public class ClientPlayerActionRequestsMixin {
    @Inject(method = "getRequestsFrom", at = @At("RETURN"), remap = false)
    private void addJoinRequests(UUID player, CallbackInfoReturnable<List<ClientPlayerActionRequest>> cir) {
        ClientJoinRequest request = ClientJoinRequests.getRequestFrom(player);
        if (request != null) cir.getReturnValue().add(request);
    }
}
