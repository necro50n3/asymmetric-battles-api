package com.necro.asymmetric.battles.common.mixin.battle;

import com.cobblemon.mod.common.api.battles.model.actor.ActorType;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Mutable;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.gen.Invoker;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.Arrays;
import java.util.List;

@Mixin(ActorType.class)
public class ActorTypeMixin {
    @Shadow
    @Final
    @Mutable
    private static ActorType[] $VALUES;

    @Inject(method = "<clinit>", at = @At("TAIL"))
    private static void addAsymmetricBattleOptions(CallbackInfo ci) {
        ActorType[] newValues = $VALUES;
        List<String> types = List.of("DUMMY");
        for (String name : types) {
            ActorType type = createType(name, newValues.length);
            newValues = Arrays.copyOf(newValues, newValues.length + 1);
            newValues[newValues.length - 1] = type;
        }
        $VALUES = newValues;
    }

    @Invoker("<init>")
    private static ActorType createType(String name, int ordinal) {
        throw new AssertionError();
    }
}
