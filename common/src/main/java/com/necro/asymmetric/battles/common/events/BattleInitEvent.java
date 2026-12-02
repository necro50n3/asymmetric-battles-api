package com.necro.asymmetric.battles.common.events;

import com.cobblemon.mod.common.api.battles.model.PokemonBattle;
import com.cobblemon.mod.common.api.battles.model.actor.BattleActor;
import com.cobblemon.mod.common.battles.BattleFormat;
import com.cobblemon.mod.common.battles.BattleStartResult;
import kotlin.Unit;
import kotlin.jvm.functions.Function1;
import org.jetbrains.annotations.Nullable;

public class BattleInitEvent {
    private BattleStartResult result;
    private final BattleActor p1;
    private final @Nullable BattleActor p3;
    private final BattleActor p2;
    private final @Nullable BattleActor p4;
    private final BattleFormat format;

    public BattleInitEvent(BattleStartResult result, BattleActor p1, @Nullable BattleActor p3, BattleActor p2, @Nullable BattleActor p4, BattleFormat format) {
        this.result = result;
        this.p1 = p1;
        this.p3 = p3;
        this.p2 = p2;
        this.p4 = p4;
        this.format = format;
    }

    public BattleStartResult ifSuccessful(Function1<PokemonBattle, Unit> action) {
        this.result = this.result.ifSuccessful(action);
        return this.result;
    }

    public BattleStartResult result() {
        return this.result;
    }

    public BattleActor p1() {
        return this.p1;
    }

    public @Nullable BattleActor p3() {
        return this.p3;
    }

    public BattleActor p2() {
        return this.p2;
    }

    public @Nullable BattleActor p4() {
        return this.p4;
    }

    public BattleFormat format() {
        return this.format;
    }
}
