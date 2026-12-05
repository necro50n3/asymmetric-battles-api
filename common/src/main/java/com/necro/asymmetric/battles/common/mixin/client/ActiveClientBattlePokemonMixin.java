package com.necro.asymmetric.battles.common.mixin.client;

import com.cobblemon.mod.common.battles.BattleFormat;
import com.cobblemon.mod.common.battles.BattleTypes;
import com.cobblemon.mod.common.battles.Targetable;
import com.cobblemon.mod.common.client.battle.*;
import com.necro.asymmetric.battles.common.util.AsymmetricUtils;
import kotlin.collections.CollectionsKt;
import org.jetbrains.annotations.NotNull;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.List;

@Mixin(ActiveClientBattlePokemon.class)
public abstract class ActiveClientBattlePokemonMixin implements Targetable {
    @Shadow
    public abstract @NotNull BattleFormat getFormat();

    @Shadow
    public abstract @NotNull Iterable<Targetable> getAllActivePokemon();

    @Shadow
    public abstract @NotNull ClientBattleActor getActor();

    @Inject(method = "getLetter", at = @At("HEAD"), cancellable = true, remap = false, require = 1)
    private void getCorrectLetter(CallbackInfoReturnable<Character> cir) {
        ClientBattleActor actor = this.getActor();
        ClientBattleSide side = this.getActor().getSide();

        List<ClientBattleActor> actors = side.getActors();
        int actorIndex = actors.indexOf(actor);
        if (actorIndex == -1) return;

        int slotsPerActor = this.getFormat().getBattleType().getSlotsPerActor();
        int activeIndex = Math.max(0, actor.getActivePokemon().indexOf((ActiveClientBattlePokemon) (Object) this));

        int slotOffset = (actorIndex * slotsPerActor) + activeIndex;
        cir.setReturnValue((char) ('a' + slotOffset));
    }

    @Inject(method = "isAllied", at = @At("HEAD"), remap = false, cancellable = true)
    private void isAlliedFreeForAll(Targetable other, CallbackInfoReturnable<Boolean> cir) {
        if (AsymmetricUtils.isFormat(this.getFormat(), BattleTypes.INSTANCE.getROYAL().getName())) cir.setReturnValue(other == this);
    }

    @Inject(method = "getSidePokemon*", at = @At("HEAD"), remap = false, cancellable = true)
    private void getSidePokemonFreeForAll(CallbackInfoReturnable<Iterable<ActiveClientBattlePokemon>> cir) {
        if (AsymmetricUtils.isFormat(this.getFormat(), BattleTypes.INSTANCE.getROYAL().getName())) cir.setReturnValue(this.getActor().getActivePokemon());
    }

    @Inject(method = "getAdjacent", at = @At("HEAD"), cancellable = true, remap = false)
    private void getAllAdjacent(CallbackInfoReturnable<List<Targetable>> cir) {
        if (!AsymmetricUtils.isAsymmetricBattle(this.getFormat()) && !AsymmetricUtils.isFormat(this.getFormat(), BattleTypes.INSTANCE.getROYAL().getName())) return;
        cir.setReturnValue(CollectionsKt.filter(
            this.getAllActivePokemon(),
            pokemon -> {
                if (pokemon == this) return false;
                ClientBattlePokemon battlePokemon = ((ActiveClientBattlePokemon) pokemon).getBattlePokemon();
                return battlePokemon != null && battlePokemon.getHpValue() > 0;
            }
        ));
    }

    @Inject(method = "getSignedDigitRelativeTo", at = @At("HEAD"), remap = false, cancellable = true)
    private void aba_getRoyalSignedDigit(Targetable other, CallbackInfoReturnable<String> cir) {
        if (!AsymmetricUtils.isFormat(this.getFormat(), BattleTypes.INSTANCE.getROYAL().getName())) return;

        int targetIndex = Integer.parseInt(this.getActorShowdownId().substring(1)) - 1;
        int sourceIndex = Integer.parseInt(other.getActorShowdownId().substring(1)) - 1;

        int digit = (targetIndex / 2) + 1;
        boolean sameHalf = targetIndex % 2 == sourceIndex % 2;
        cir.setReturnValue((sameHalf ? "-" : "+") + digit);
    }

    @Inject(method = "getOppositeOpponent", at = @At("HEAD"), remap = false, cancellable = true)
    private void aba_getFreeForAllOppositeOpponent(CallbackInfoReturnable<Targetable> cir) {
        if (!AsymmetricUtils.isFormat(this.getFormat(), BattleTypes.INSTANCE.getROYAL().getName())) return;
        int digit = this.getDigit(true);
        Targetable fallback = null;

        for (Targetable pokemon : this.getAllActivePokemon()) {
            if (pokemon == null || isAllied(pokemon)) continue;
            if (pokemon.getDigit(false) == digit) {
                cir.setReturnValue(pokemon);
                return;
            }
            if (pokemon.getDigit(false) == 1) fallback = pokemon;
        }

        cir.setReturnValue(fallback);
    }
}
