package com.necro.asymmetric.battles.common.mixin.battle;

import com.cobblemon.mod.common.api.battles.model.PokemonBattle;
import com.cobblemon.mod.common.api.battles.model.actor.ActorType;
import com.cobblemon.mod.common.battles.BattleSide;
import com.necro.asymmetric.battles.common.battle.AsymmetricActorType;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.Arrays;
import java.util.stream.StreamSupport;

@Mixin(PokemonBattle.class)
public abstract class PokemonBattleMixin {
    @Shadow
    public abstract Iterable<BattleSide> getSides();

    @Inject(method = "isPvW", at = @At("HEAD"), remap = false, cancellable = true)
    private void isPvWInject(CallbackInfoReturnable<Boolean> cir) {
        BattleSide playerSide = StreamSupport.stream(this.getSides().spliterator(), false)
            .filter(side -> Arrays.stream(side.getActors()).anyMatch(actor -> actor.getType() == ActorType.PLAYER))
            .findFirst()
            .orElse(null);
        if (playerSide == null) {
            cir.setReturnValue(false);
            return;
        }

        BattleSide otherSide = playerSide.getOppositeSide();

        cir.setReturnValue(Arrays.stream(otherSide.getActors()).allMatch(actor -> actor.getType() == ActorType.WILD || actor.getType() == AsymmetricActorType.DUMMY));
    }
}
