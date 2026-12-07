package com.necro.asymmetric.battles.common.mixin.client;

import com.cobblemon.mod.common.api.battles.model.actor.ActorType;
import com.cobblemon.mod.common.client.battle.ClientBattle;
import com.cobblemon.mod.common.client.battle.ClientBattleSide;
import com.necro.asymmetric.battles.common.battle.AsymmetricActorType;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.Arrays;

@Mixin(ClientBattle.class)
public abstract class ClientBattleMixin {
    @Shadow
    public abstract ClientBattleSide[] getSides();

    @Inject(method = "isPvW", at = @At("HEAD"), remap = false, cancellable = true)
    private void isAsymmetricPvW(CallbackInfoReturnable<Boolean> cir) {
        ClientBattleSide playerSide = Arrays.stream(this.getSides())
            .filter(side -> side.getActors().stream().anyMatch(actor -> actor.getType() == ActorType.PLAYER))
            .findFirst()
            .orElse(null);
        if (playerSide == null) {
            cir.setReturnValue(false);
            return;
        }

        ClientBattleSide otherSide = Arrays.stream(this.getSides())
            .filter(side -> side != playerSide)
            .findFirst()
            .orElseThrow();

        cir.setReturnValue(otherSide.getActors().stream().allMatch(actor -> actor.getType() == ActorType.WILD || actor.getType() == AsymmetricActorType.DUMMY));
    }
}
