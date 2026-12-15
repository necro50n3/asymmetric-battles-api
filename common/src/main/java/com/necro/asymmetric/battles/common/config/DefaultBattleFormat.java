package com.necro.asymmetric.battles.common.config;

import com.cobblemon.mod.common.battles.BattleFormat;

public enum DefaultBattleFormat {
    SINGLES(BattleFormat.Companion.getGEN_9_SINGLES()),
    MULTI(BattleFormat.Companion.getGEN_9_MULTI());

    private final BattleFormat format;

    DefaultBattleFormat(BattleFormat format) {
        this.format = format;
    }

    public BattleFormat format() {
        return this.format;
    }
}
