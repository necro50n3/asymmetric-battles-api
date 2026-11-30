package com.necro.asymmetric.battles.common.compat.rctapi;

import com.cobblemon.mod.common.api.battles.model.actor.BattleActor;
import com.gitlab.srcmc.rctapi.api.RCTApi;
import com.gitlab.srcmc.rctapi.api.battle.BattleManager;
import com.gitlab.srcmc.rctapi.api.trainer.TrainerNPC;
import com.necro.asymmetric.battles.common.compat.ModCompat;
import net.minecraft.resources.ResourceLocation;

public class RCTAsymmetricCompat {
    public static ResourceLocation getTheme(BattleActor actor) {
        if (!(actor instanceof BattleManager.TrainerEntityBattleActor trainer)) return null;
        RCTApi instance = RCTApi.getInstance("rctmod");
        if (instance == null) return null;

        String id = null;
        if (ModCompat.RCT_MOD.isLoaded()) id = RCTModHelper.getId(trainer.getEntity());
        if (id == null) id = instance.getTrainerRegistry().getId(trainer.getEntity());
        if (id == null) return null;

        TrainerNPC npc = instance.getTrainerRegistry().getById(id, TrainerNPC.class);
        return npc != null ? npc.getBattleTheme() : null;
    }
}
