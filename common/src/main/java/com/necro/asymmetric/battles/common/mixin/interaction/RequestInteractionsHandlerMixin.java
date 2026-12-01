package com.necro.asymmetric.battles.common.mixin.interaction;

import com.cobblemon.mod.common.api.battles.model.PokemonBattle;
import com.cobblemon.mod.common.api.battles.model.actor.BattleActor;
import com.cobblemon.mod.common.battles.BattleRegistry;
import com.cobblemon.mod.common.battles.actor.PlayerBattleActor;
import com.cobblemon.mod.common.net.messages.client.PlayerInteractOptionsPacket.Options;
import com.cobblemon.mod.common.net.messages.client.PlayerInteractOptionsPacket.OptionStatus;
import com.cobblemon.mod.common.net.messages.server.RequestPlayerInteractionsPacket;
import com.cobblemon.mod.common.net.serverhandling.RequestInteractionsHandler;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import com.necro.asymmetric.battles.common.AsymmetricBattlesAPI;
import com.necro.asymmetric.battles.common.api.actor.DummyBattleActor;
import com.necro.asymmetric.battles.common.battle.AsymmetricOptions;
import com.necro.asymmetric.battles.common.battle.multi.JoinManager;
import com.necro.asymmetric.battles.common.battle.multi.MultiBattleJoinRequest;
import com.necro.asymmetric.battles.common.util.AsymmetricUtils;
import net.minecraft.server.level.ServerPlayer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import java.util.Arrays;
import java.util.EnumMap;

@Mixin(RequestInteractionsHandler.class)
public class RequestInteractionsHandlerMixin {
    @WrapOperation(
        method = "handle(Lcom/cobblemon/mod/common/net/messages/server/RequestPlayerInteractionsPacket;Lnet/minecraft/server/MinecraftServer;Lnet/minecraft/server/level/ServerPlayer;)V",
        at = @At(
            value = "INVOKE",
            target = "Ljava/util/EnumMap;isEmpty()Z"
        ),
        remap = false
    )
    private boolean addAsymmetricBattleOptions(EnumMap<Options, OptionStatus> instance, Operation<Boolean> original, @Local(argsOnly = true) RequestPlayerInteractionsPacket packet, @Local(argsOnly = true) ServerPlayer player, @Local(argsOnly = true) ServerPlayer targetPlayerEntity) {
        if (!AsymmetricBattlesAPI.CONFIG.ENABLE_PVP_CHALLENGES) return original.call(instance);

        if (instance.containsKey(Options.SINGLE_BATTLE)) {
            instance.put(Options.DOUBLE_BATTLE, OptionStatus.AVAILABLE);
            instance.put(Options.TRIPLE_BATTLE, OptionStatus.AVAILABLE);
            instance.put(AsymmetricOptions.QUADRUPLE_BATTLE, OptionStatus.AVAILABLE);
            instance.put(AsymmetricOptions.PENTUPLE_BATTLE, OptionStatus.AVAILABLE);
            instance.put(AsymmetricOptions.SEXTUPLE_BATTLE, OptionStatus.AVAILABLE);

//            if (TeamManager.INSTANCE.getTeam(player) != null && TeamManager.INSTANCE.getTeam(targetPlayerEntity) != null) {
//                instance.put(Options.ROYAL_BATTLE, OptionStatus.AVAILABLE);
//            }
        }

        if (!AsymmetricBattlesAPI.CONFIG.ENABLE_BATTLE_JOIN) return original.call(instance);
        MultiBattleJoinRequest request = JoinManager.INSTANCE.getOutboundRequest(packet.getTargetId());
        if (request != null) instance.put(AsymmetricOptions.JOIN_BATTLE, OptionStatus.AVAILABLE);

        PokemonBattle battle = BattleRegistry.getBattleByParticipatingPlayerId(packet.getTargetId());
        if (battle == null || !battle.isPvW() || !AsymmetricUtils.isFormat(battle, "multi")) return original.call(instance);

        BattleActor actor = battle.getActor(packet.getTargetId());
        if (!(actor instanceof PlayerBattleActor target)) return original.call(instance);
        if (Arrays.stream(target.getSide().getActors()).anyMatch(DummyBattleActor.class::isInstance)) {
            instance.put(AsymmetricOptions.JOIN_BATTLE, OptionStatus.AVAILABLE);
        }

        return original.call(instance);
    }
}
