package com.necro.asymmetric.battles.common.mixin.interaction;

import com.cobblemon.mod.common.api.interaction.ServerPlayerActionRequest;
import com.cobblemon.mod.common.battles.BattleTypes;
import com.cobblemon.mod.common.battles.ChallengeManager;
import com.cobblemon.mod.common.net.messages.server.BattleChallengePacket;
import com.cobblemon.mod.common.net.serverhandling.ChallengeHandler;
import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

import java.util.UUID;

@Mixin(ChallengeHandler.class)
public class ChallengeHandlerMixin {
    @ModifyArg(method = "handle*", at = @At(value = "INVOKE", target = "Lcom/cobblemon/mod/common/battles/ChallengeManager;sendRequest(Lcom/cobblemon/mod/common/api/interaction/ServerPlayerActionRequest;)Z"), remap = false)
    private ServerPlayerActionRequest modifyChallenge(ServerPlayerActionRequest request, @Local(argsOnly = true) BattleChallengePacket packet, @Local(argsOnly = true) ServerPlayer player, @Local(name = "targetedEntity") LivingEntity targetedEntity, @Local(name = "leadingPokemon") UUID leadingPokemon) {
        if (packet.getBattleFormat().getBattleType().getName().equals(BattleTypes.INSTANCE.getROYAL().getName())) return new ChallengeManager.MultiBattleChallenge(player, (ServerPlayer) targetedEntity, leadingPokemon, packet.getBattleFormat(), 20);
        return request;
    }
}
