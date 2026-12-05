package com.necro.asymmetric.battles.common.util;

import com.cobblemon.mod.common.api.battles.model.PokemonBattle;
import com.cobblemon.mod.common.battles.BattleFormat;
import com.cobblemon.mod.common.battles.BattleType;
import com.cobblemon.mod.common.battles.BattleTypes;
import com.necro.asymmetric.battles.common.api.AsymmetricBattleFormats;

public class AsymmetricUtils {
    public static boolean isAsymmetricBattle(BattleType battleType) {
        return isFormat(
            battleType,
            AsymmetricBattleFormats.QUADRUPLES.getName(),
            AsymmetricBattleFormats.PENTUPLES.getName(),
            AsymmetricBattleFormats.SEXTUPLES.getName(),
            AsymmetricBattleFormats.HORDE.getName(),
            AsymmetricBattleFormats.RAID.getName(),
            AsymmetricBattleFormats.RAID_SINGLES.getName(),
            AsymmetricBattleFormats.RAID_DOUBLES.getName(),
            AsymmetricBattleFormats.RAID_TRIPLES.getName(),
            AsymmetricBattleFormats.RAID_QUADRUPLES.getName(),
            AsymmetricBattleFormats.RAID_PENTUPLES.getName(),
            AsymmetricBattleFormats.RAID_SEXTUPLES.getName()
        );
    }

    public static boolean isAsymmetricBattle(BattleFormat format) {
        return isAsymmetricBattle(format.getBattleType());
    }

    public static boolean isAsymmetricBattle(PokemonBattle battle) {
        return isAsymmetricBattle(battle.getFormat().getBattleType());
    }

    public static boolean isAsymmetricOrMultiBattle(BattleType battleType) {
        return isFormat(
            battleType,
            AsymmetricBattleFormats.QUADRUPLES.getName(),
            AsymmetricBattleFormats.PENTUPLES.getName(),
            AsymmetricBattleFormats.SEXTUPLES.getName(),
            AsymmetricBattleFormats.HORDE.getName(),
            AsymmetricBattleFormats.RAID.getName(),
            AsymmetricBattleFormats.RAID_SINGLES.getName(),
            AsymmetricBattleFormats.RAID_DOUBLES.getName(),
            AsymmetricBattleFormats.RAID_TRIPLES.getName(),
            AsymmetricBattleFormats.RAID_QUADRUPLES.getName(),
            AsymmetricBattleFormats.RAID_PENTUPLES.getName(),
            AsymmetricBattleFormats.RAID_SEXTUPLES.getName(),
            BattleTypes.INSTANCE.getMULTI().getName()
        );
    }

    public static boolean isAsymmetricOrMultiBattle(BattleFormat format) {
        return isAsymmetricOrMultiBattle(format.getBattleType());
    }

    public static boolean isAsymmetricOrMultiBattle(PokemonBattle battle) {
        return isAsymmetricOrMultiBattle(battle.getFormat().getBattleType());
    }

    public static boolean isAsymmetricOrMultiActorBattle(BattleType battleType) {
        return isFormat(
            battleType,
            AsymmetricBattleFormats.QUADRUPLES.getName(),
            AsymmetricBattleFormats.PENTUPLES.getName(),
            AsymmetricBattleFormats.SEXTUPLES.getName(),
            AsymmetricBattleFormats.HORDE.getName(),
            AsymmetricBattleFormats.RAID.getName(),
            AsymmetricBattleFormats.RAID_SINGLES.getName(),
            AsymmetricBattleFormats.RAID_DOUBLES.getName(),
            AsymmetricBattleFormats.RAID_TRIPLES.getName(),
            AsymmetricBattleFormats.RAID_QUADRUPLES.getName(),
            AsymmetricBattleFormats.RAID_PENTUPLES.getName(),
            AsymmetricBattleFormats.RAID_SEXTUPLES.getName(),
            BattleTypes.INSTANCE.getMULTI().getName(),
            BattleTypes.INSTANCE.getROYAL().getName()
        );
    }

    public static boolean isAsymmetricOrMultiActorBattle(BattleFormat format) {
        return isAsymmetricOrMultiActorBattle(format.getBattleType());
    }

    public static boolean isAsymmetricOrMultiActorBattle(PokemonBattle battle) {
        return isAsymmetricOrMultiActorBattle(battle.getFormat().getBattleType());
    }

    public static boolean isFormat(BattleType battleType, String... formats) {
        for (String format : formats) {
            if (battleType.getName().equalsIgnoreCase(format)) return true;
        }
        return false;
    }

    public static boolean isFormat(BattleFormat format, String... formats) {
        return isFormat(format.getBattleType(), formats);
    }

    public static boolean isFormat(PokemonBattle battle, String... formats) {
        return isFormat(battle.getFormat(), formats);
    }

    public static boolean formatStartsWith(BattleType battleType, String... prefixes) {
        for (String prefix : prefixes) {
            if (battleType.getName().startsWith(prefix)) return true;
        }
        return false;
    }

    public static boolean formatStartsWith(BattleFormat format, String... prefixes) {
        return formatStartsWith(format.getBattleType(), prefixes);
    }

    public static boolean formatStartsWith(PokemonBattle battle, String... prefixes) {
        return formatStartsWith(battle.getFormat(), prefixes);
    }
}
