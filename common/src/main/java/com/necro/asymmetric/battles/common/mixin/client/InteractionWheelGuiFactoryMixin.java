package com.necro.asymmetric.battles.common.mixin.client;

import com.cobblemon.mod.common.battles.BattleFormat;
import com.cobblemon.mod.common.client.CobblemonClient;
import com.cobblemon.mod.common.client.gui.interact.wheel.InteractWheelGUI;
import com.cobblemon.mod.common.client.gui.interact.wheel.InteractWheelGuiFactoryKt;
import com.cobblemon.mod.common.client.gui.interact.wheel.InteractWheelOption;
import com.cobblemon.mod.common.client.gui.interact.wheel.Orientation;
import com.cobblemon.mod.common.net.messages.client.PlayerInteractOptionsPacket;
import com.google.common.collect.Multimap;
import com.llamalad7.mixinextras.sugar.Local;
import com.necro.asymmetric.battles.common.battle.AsymmetricOptions;
import com.necro.asymmetric.battles.common.battle.client.ClientJoinRequest;
import com.necro.asymmetric.battles.common.battle.client.ClientJoinRequests;
import com.necro.asymmetric.battles.common.network.AsymmetricNetworkMessages;
import kotlin.Unit;
import net.minecraft.client.Minecraft;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import static com.cobblemon.mod.common.util.MiscUtilsKt.cobblemonResource;

@Mixin(InteractWheelGuiFactoryKt.class)
public class InteractionWheelGuiFactoryMixin {
    @Inject(method = "createPlayerInteractGui", at = @At("RETURN"), remap = false)
    private static void removeTradeOptionInBattle(PlayerInteractOptionsPacket optionsPacket, CallbackInfoReturnable<InteractWheelGUI> cir, @Local(name = "options") Multimap<Orientation, InteractWheelOption> options) {
        ClientJoinRequest request = ClientJoinRequests.getRequestFrom(optionsPacket.getTargetId());

        if (optionsPacket.getOptions().get(AsymmetricOptions.JOIN_BATTLE) == PlayerInteractOptionsPacket.OptionStatus.AVAILABLE) {
            InteractWheelOption joinOption = new InteractWheelOption(
                cobblemonResource("textures/gui/interact/interact_wheel_icon_battle.png"),
                null,
                true,
                "asymmetricbattles.ui.interact.join",
                () -> null,
                () -> {
                    AsymmetricNetworkMessages.BATTLE_JOIN.accept(optionsPacket.getNumericTargetId(), optionsPacket.getSelectedPokemonId(), BattleFormat.Companion.getGEN_9_MULTI());
                    Minecraft.getInstance().setScreen(null);
                    return Unit.INSTANCE;
                }
            );

            options.removeAll(Orientation.NORTHEAST);
            options.put(Orientation.NORTHEAST, joinOption);
        }
        else if (CobblemonClient.INSTANCE.getBattle() != null && request != null) {
            InteractWheelOption accept = new InteractWheelOption(
                cobblemonResource("textures/gui/interact/interact_wheel_icon_battle.png"),
                cobblemonResource("textures/gui/interact/interact_wheel_icon_exclamation.png"),
                true,
                "asymmetricbattles.ui.interact.join",
                () -> null,
                () -> {
                    AsymmetricNetworkMessages.BATTLE_JOIN_RESPONSE.accept(optionsPacket.getNumericTargetId(), request.getRequestID(), optionsPacket.getSelectedPokemonId(), true);
                    ClientJoinRequests.JOIN_REQUESTS.remove(optionsPacket.getTargetId());
                    Minecraft.getInstance().setScreen(null);
                    return Unit.INSTANCE;
                }
            );

            options.removeAll(Orientation.NORTHEAST);
            options.removeAll(Orientation.NORTH);
            options.put(Orientation.NORTH, accept);
        }
    }
}
