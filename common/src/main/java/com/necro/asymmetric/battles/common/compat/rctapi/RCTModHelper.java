package com.necro.asymmetric.battles.common.compat.rctapi;

import com.gitlab.srcmc.rctmod.world.entities.TrainerMob;
import net.minecraft.world.entity.LivingEntity;

public class RCTModHelper {
    public static String getId(LivingEntity entity) {
        if (entity instanceof TrainerMob trainer) return trainer.getTrainerId();
        else return null;
    }
}
