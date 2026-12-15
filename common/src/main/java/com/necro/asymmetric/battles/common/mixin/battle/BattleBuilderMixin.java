package com.necro.asymmetric.battles.common.mixin.battle;

import com.cobblemon.mod.common.api.storage.party.PartyStore;
import com.cobblemon.mod.common.battles.*;
import com.cobblemon.mod.common.battles.actor.PokemonBattleActor;
import com.cobblemon.mod.common.entity.npc.NPCBattleActor;
import com.cobblemon.mod.common.entity.pokemon.PokemonEntity;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import com.necro.asymmetric.battles.common.AsymmetricBattlesAPI;
import com.necro.asymmetric.battles.common.api.AsymmetricBattleBuilder;
import com.necro.asymmetric.battles.common.api.BattleParticipant;
import com.necro.asymmetric.battles.common.events.AsymmetricEvents;
import com.necro.asymmetric.battles.common.events.BattleInitEvent;
import com.necro.asymmetric.battles.common.util.AsymmetricUtils;
import kotlin.Unit;
import net.minecraft.server.level.ServerPlayer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.Collection;
import java.util.UUID;

@Mixin(BattleBuilder.class)
public class BattleBuilderMixin {
    @ModifyVariable(
        method = "pve(Lnet/minecraft/server/level/ServerPlayer;Lcom/cobblemon/mod/common/entity/pokemon/PokemonEntity;Ljava/util/UUID;Lcom/cobblemon/mod/common/battles/BattleFormat;ZZFLcom/cobblemon/mod/common/api/storage/party/PartyStore;)Lcom/cobblemon/mod/common/battles/BattleStartResult;",
        at = @At("HEAD"),
        argsOnly = true,
        remap = false
    )
    private BattleFormat modifyBattleFormat(BattleFormat battleFormat) {
        return AsymmetricBattlesAPI.CONFIG.WILD_BATTLE_FORMAT.format();
    }

    @Inject(method = "pve(Lnet/minecraft/server/level/ServerPlayer;Lcom/cobblemon/mod/common/entity/pokemon/PokemonEntity;Ljava/util/UUID;Lcom/cobblemon/mod/common/battles/BattleFormat;ZZFLcom/cobblemon/mod/common/api/storage/party/PartyStore;)Lcom/cobblemon/mod/common/battles/BattleStartResult;", at = @At("HEAD"), remap = false, cancellable = true)
    private void setMultiBattle(ServerPlayer player, PokemonEntity pokemonEntity, UUID leadingPokemon, BattleFormat battleFormat, boolean cloneParties, boolean healFirst, float fleeDistance, PartyStore party, CallbackInfoReturnable<BattleStartResult> cir) {
        if (AsymmetricUtils.isFormat(battleFormat, "multi")) cir.setReturnValue(AsymmetricBattleBuilder.multiBattle(BattleParticipant.player(player, leadingPokemon, battleFormat.getAdjustLevel()), BattleParticipant.wild(pokemonEntity, fleeDistance)));
    }

    @Inject(method = "pve(Lnet/minecraft/server/level/ServerPlayer;Lcom/cobblemon/mod/common/entity/pokemon/PokemonEntity;Ljava/util/UUID;Lcom/cobblemon/mod/common/battles/BattleFormat;ZZFLcom/cobblemon/mod/common/api/storage/party/PartyStore;)Lcom/cobblemon/mod/common/battles/BattleStartResult;", at = @At("RETURN"), remap = false, cancellable = true)
    private void startBattleFallback(ServerPlayer player, PokemonEntity pokemonEntity, UUID leadingPokemon, BattleFormat battleFormat, boolean cloneParties, boolean healFirst, float fleeDistance, PartyStore party, CallbackInfoReturnable<BattleStartResult> cir) {
        cir.setReturnValue(cir.getReturnValue().ifSuccessful(battle -> {
            BattleInitEvent event = new BattleInitEvent(battle);
            AsymmetricEvents.BATTLE_INIT.emit(event);
            return Unit.INSTANCE;
        }));
    }

    @ModifyExpressionValue(method = "pve*", at = @At(value = "NEW", target = "Lcom/cobblemon/mod/common/battles/actor/PokemonBattleActor;"), remap = false)
    private PokemonBattleActor replaceWildActor(PokemonBattleActor original) {
        return BattleParticipant.wild(original.getEntity()).toActor();
    }

    @ModifyExpressionValue(method = "pvn*", at = @At(value = "NEW", target = "Lcom/cobblemon/mod/common/entity/npc/NPCBattleActor;"), remap = false)
    private NPCBattleActor replaceNPCActor(NPCBattleActor original, @Local(argsOnly = true) ServerPlayer player) {
        return BattleParticipant.npc(original.getNpc(), player).toActor();
    }

    @WrapOperation(method = { "pvp1v1*", "pvp2v2*", "pve*", "pvn*" }, at = @At(value = "INVOKE", target = "Ljava/util/Collection;add(Ljava/lang/Object;)Z"), remap = false)
    private static boolean cancelInsufficientPokemonError(Collection<BattleStartError> set, Object object, Operation<Boolean> original) {
        if (object instanceof InsufficientPokemonError error && error.getHadCount() > 0) return false;
        return original.call(set, object);
    }
}
