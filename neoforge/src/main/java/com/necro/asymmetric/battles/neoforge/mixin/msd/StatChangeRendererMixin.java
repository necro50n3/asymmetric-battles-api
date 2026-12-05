package com.necro.asymmetric.battles.neoforge.mixin.msd;

import com.cobblemon.mod.common.client.CobblemonClient;
import com.cobblemon.mod.common.client.battle.ClientBattle;
import com.cobblemon.mod.common.client.gui.battle.BattleOverlay;
import com.github.yajatkaul.mega_showdown.client.battle.hud.StatChangeRenderer;
import com.llamalad7.mixinextras.sugar.Local;
import com.necro.asymmetric.battles.common.util.AsymmetricUtils;
import net.minecraft.client.Minecraft;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

@Mixin(StatChangeRenderer.class)
public class StatChangeRendererMixin {
    @ModifyVariable(
        method = "render",
        at = @At("STORE"),
        name = "startingLeftX",
        remap = false
    )
    private static int modifyStartingLeftX(int startingLeftX, @Local(argsOnly = true) int order, @Local(argsOnly = true, ordinal = 1) boolean isCompact) {
        ClientBattle battle = CobblemonClient.INSTANCE.getBattle();
        if (battle == null) return startingLeftX;
        if (!AsymmetricUtils.isAsymmetricOrMultiActorBattle(battle.getBattleFormat())) return startingLeftX;
        else return BattleOverlay.HORIZONTAL_INSET + BattleOverlay.TILE_WIDTH - order * (isCompact ? 2 : 4);
    }

    @ModifyVariable(
        method = "render",
        at = @At("STORE"),
        name = "startingRightX",
        remap = false
    )
    private static int modifyStartingRightX(int startingRightX, @Local(argsOnly = true) int order, @Local(argsOnly = true, ordinal = 1) boolean isCompact) {
        ClientBattle battle = CobblemonClient.INSTANCE.getBattle();
        if (battle == null || !AsymmetricUtils.isAsymmetricOrMultiActorBattle(battle.getBattleFormat())) return startingRightX;

        int screenWidth = Minecraft.getInstance().getWindow().getGuiScaledWidth();
        return screenWidth - BattleOverlay.HORIZONTAL_INSET - BattleOverlay.TILE_WIDTH - 1 + order * (isCompact ? 2 : 4);
    }

    @ModifyVariable(
        method = "render",
        at = @At("STORE"),
        name = "y",
        remap = false
    )
    private static int modifyY(int y, @Local(argsOnly = true) int order, @Local(argsOnly = true, ordinal = 1) boolean isCompact) {
        ClientBattle battle = CobblemonClient.INSTANCE.getBattle();
        if (battle == null || !AsymmetricUtils.isAsymmetricOrMultiActorBattle(battle.getBattleFormat())) return y;
        return BattleOverlay.VERTICAL_INSET + order * (isCompact ? 20 : 40);
    }
}
