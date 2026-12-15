package com.necro.asymmetric.battles.common.api;

import com.cobblemon.mod.common.api.battles.model.actor.AIBattleActor;
import com.cobblemon.mod.common.api.battles.model.actor.BattleActor;
import com.cobblemon.mod.common.api.battles.model.actor.EntityBackedBattleActor;
import com.cobblemon.mod.common.api.storage.party.PlayerPartyStore;
import com.cobblemon.mod.common.battles.*;
import com.cobblemon.mod.common.battles.actor.PlayerBattleActor;
import com.cobblemon.mod.common.battles.actor.PokemonBattleActor;
import com.cobblemon.mod.common.battles.pokemon.BattlePokemon;
import com.cobblemon.mod.common.entity.npc.NPCBattleActor;
import com.necro.asymmetric.battles.common.api.actor.HordeBattleActor;
import com.necro.asymmetric.battles.common.battle.AsymmetricActorType;
import com.necro.asymmetric.battles.common.battle.InvalidDummyActorError;
import com.necro.asymmetric.battles.common.api.actor.DummyBattleActor;
import com.necro.asymmetric.battles.common.compat.ModCompat;
import com.necro.asymmetric.battles.common.compat.rctapi.RCTAsymmetricCompat;
import com.necro.asymmetric.battles.common.events.AsymmetricEvents;
import com.necro.asymmetric.battles.common.events.BattleInitEvent;
import com.necro.asymmetric.battles.common.util.PokemonLocatorUtils;
import kotlin.Unit;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.*;

/**
 * Factory and orchestrator for initiating asymmetric and standard Pokémon battles.
 * <p>
 * Supports building:
 * <ul>
 *   <li><b>Standard Battles:</b> Any battle format between players, NPCs, or wild Pokémon.</li>
 *   <li><b>Multi Battles:</b> 2v2 battles supporting dynamic ally join-in via {@link DummyBattleActor} placeholders.</li>
 *   <li><b>Horde Battles:</b> 1vX horde battles against multiple Pokémon at the same time.</li>
 * </ul>
 */
public class AsymmetricBattleBuilder {
    /**
     * Creates a {@link BattleSide} with a variable number of actors and the specified number of actors per side.
     * If {@code actorsPerSide} is greater than the number of provided actors, the remaining actors will be filled with dummy actors.
     *
     * @param actorsPerSide  The number of actors per side.
     * @param actors         The actors for the side.
     * @return A {@link BattleSide} object.
     * @see DummyBattleActor
     */
    public static BattleSide createSide(int actorsPerSide, @NotNull BattleActor actor, BattleActor @NotNull ... actors) {
        BattleActor[] result = new BattleActor[actorsPerSide];
        result[0] = actor;
        for (int i = 1; i < actorsPerSide; i++) {
            result[i] = i - 1 < actors.length ? actors[i - 1] : BattleParticipant.dummy().toActor();
        }
        return new BattleSide(result);
    }

    /**
     * Starts a standard battle between a player and an opposing participant.
     *
     * @param p1     The initiating player participant.
     * @param p2     The opposing participant (Player, NPC, Wild Pokémon, etc.).
     * @param format The battle format / ruleset to use (e.g. {@code GEN_9_SINGLES}, {@code GEN_9_QUADRUPLES}).
     * @return A {@link BattleStartResult} containing the started battle or validation errors.
     * @see com.necro.asymmetric.battles.common.api.AsymmetricBattleFormats
     */
    public static BattleStartResult battle(BattleParticipant<PlayerBattleActor> p1, BattleParticipant<? extends BattleActor> p2, BattleFormat format) {
        return battle(p1.toActor(), p2.toActor(), format);
    }

    /**
     * Starts a standard battle between a player and an opposing participant.
     *
     * @param p1          The initiating player participant.
     * @param p2          The opposing participant (Player, NPC, Wild Pokémon, etc.).
     * @param format      The battle format / ruleset to use (e.g. {@code GEN_9_SINGLES}, {@code GEN_9_QUADRUPLES}).
     * @return A {@link BattleStartResult} containing the started battle or validation errors.
     * @see com.necro.asymmetric.battles.common.api.AsymmetricBattleFormats
     */
    private static BattleStartResult battle(PlayerBattleActor p1, BattleActor p2, BattleFormat format) {
        List<PlayerPartyStore> battlePartyStores = new ArrayList<>();
        ErroredBattleStart errors = new ErroredBattleStart();

        checkActor(p1, errors, format, getBattleTheme(p2), format.getAdjustLevel(), battlePartyStores);
        checkActor(p2, errors, format, getBattleTheme(p1), format.getAdjustLevel(), battlePartyStores);

        if (errors.isEmpty()) {
            BattleSide side1 = createSide(format.getBattleType().getActorsPerSide(), p1);
            BattleSide side2 = createSide(format.getBattleType().getActorsPerSide(), p2);
            PokemonLocatorUtils.rearrangeBattle(side1, side2);
            return BattleRegistry.startBattle(format, side1, side2, true)
                .ifSuccessful(battle -> {
                    battle.getBattlePartyStores().addAll(battlePartyStores);
                    BattleInitEvent event = new BattleInitEvent(battle);
                    AsymmetricEvents.BATTLE_INIT.emit(event);
                    return Unit.INSTANCE;
                });
        }
        else return errors;
    }

    /**
     * Starts a 4-participant Multi Battle.
     *
     * @param p1 Side 1 Primary actor (Slot 1).
     * @param p2 Side 2 Primary actor (Slot 2).
     * @param p3 Side 1 Ally actor (Slot 3).
     * @param p4 Side 2 Ally actor (Slot 4).
     * @return A {@link BattleStartResult} containing the started battle or validation errors.
     */
    public static BattleStartResult multiBattle(BattleParticipant<? extends BattleActor> p1, BattleParticipant<? extends BattleActor> p2, BattleParticipant<? extends BattleActor> p3, BattleParticipant<? extends BattleActor> p4) {
        return multiBattle(p1, p2, p3, p4, BattleFormat.Companion.getGEN_9_MULTI());
    }

    /**
     * Starts a 4-participant Multi Battle.
     *
     * @param p1          Side 1 Primary actor (Slot 1).
     * @param p2          Side 2 Primary actor (Slot 2).
     * @param p3          Side 1 Ally actor (Slot 3).
     * @param p4          Side 2 Ally actor (Slot 4).
     * @param format      The Multi-Battle battle format.
     * @return A {@link BattleStartResult} containing the started battle or validation errors.
     */
    public static BattleStartResult multiBattle(BattleParticipant<? extends BattleActor> p1, BattleParticipant<? extends BattleActor> p2, BattleParticipant<? extends BattleActor> p3, BattleParticipant<? extends BattleActor> p4, BattleFormat format) {
        return multiBattle(p1.toActor(), p2.toActor(), p3.toActor(), p4.toActor(), format);
    }

    /**
     * Starts an open Multi Battle with 2 initial primary participants.
     * <p>
     * Slots 3 and 4 are populated with {@link DummyBattleActor} instances, allowing additional actors
     * to join mid-battle via {@link AsymmetricAPI#setMultiBattleActor}.
     *
     * @param p1 Side 1 Primary actor (Slot 1).
     * @param p2 Side 2 Primary actor (Slot 2).
     * @return A {@link BattleStartResult} containing the started battle or validation errors.
     */
    public static BattleStartResult multiBattle(BattleParticipant<? extends BattleActor> p1, BattleParticipant<? extends BattleActor> p2) {
        return multiBattle(p1, p2, BattleFormat.Companion.getGEN_9_MULTI());
    }

    /**
     * Starts an open Multi Battle with 2 initial primary participants, placeholder ally slots, and level adjustment.
     *
     * @param p1 Side 1 Primary actor (Slot 1).
     * @param p2 Side 2 Primary actor (Slot 2).
     * @param format      The Multi-Battle battle format.
     * @return A {@link BattleStartResult} containing the started battle or validation errors.
     */
    public static BattleStartResult multiBattle(BattleParticipant<? extends BattleActor> p1, BattleParticipant<? extends BattleActor> p2, BattleFormat format) {
        return multiBattle(p1.toActor(), p2.toActor(), BattleParticipant.dummy().toActor(), BattleParticipant.dummy().toActor(), format);
    }

    /**
     * Starts an open Multi Battle with 2 initial primary participants, placeholder ally slots, and level adjustment.
     *
     * @param p1          Side 1 Primary actor (Slot 1).
     * @param p2          Side 2 Primary actor (Slot 2).
     * @param p3          Side 1 Ally actor (Slot 3).
     * @param p4          Side 2 Ally actor (Slot 4).
     * @param format      The Multi-Battle battle format.
     * @return A {@link BattleStartResult} containing the started battle or validation errors.
     */
    private static BattleStartResult multiBattle(BattleActor p1, BattleActor p2, BattleActor p3, BattleActor p4, BattleFormat format) {
        List<PlayerPartyStore> playerPartyStores = new ArrayList<>();
        ErroredBattleStart errors = new ErroredBattleStart();

        if (p1.getType() == AsymmetricActorType.DUMMY || p2.getType() == AsymmetricActorType.DUMMY) {
            errors.getGeneralErrors().add(new InvalidDummyActorError());
        }
        else {
            ResourceLocation side1Theme = getBattleTheme(p1);
            ResourceLocation side2Theme = getBattleTheme(p2);
            checkActor(p1, errors, format, side2Theme, format.getAdjustLevel(), playerPartyStores);
            checkActor(p2, errors, format, side1Theme, format.getAdjustLevel(), playerPartyStores);
            checkActor(p3, errors, format, side2Theme, format.getAdjustLevel(), playerPartyStores);
            checkActor(p4, errors, format, side1Theme, format.getAdjustLevel(), playerPartyStores);
        }

        if (errors.isEmpty()) {
            BattleSide side1 = createSide(format.getBattleType().getActorsPerSide(), p1, p3);
            BattleSide side2 = createSide(format.getBattleType().getActorsPerSide(), p2, p4);
            PokemonLocatorUtils.rearrangeBattle(side1, side2);
            return BattleRegistry.startBattle(format, side1, side2, true)
                .ifSuccessful(battle -> {
                    battle.getBattlePartyStores().addAll(playerPartyStores);
                    BattleInitEvent event = new BattleInitEvent(battle);
                    AsymmetricEvents.BATTLE_INIT.emit(event);
                    return Unit.INSTANCE;
                });
        }
        else return errors;
    }

    /**
     * Starts a Horde Battle between a player and a wild Pokémon horde.
     *
     * @param p1 The player participant.
     * @param p2 The wild horde.
     * @return A {@link BattleStartResult} containing the started battle or validation errors.
     */
    public static BattleStartResult hordeBattle(BattleParticipant<PlayerBattleActor> p1, BattleParticipant<HordeBattleActor> p2) {
        return hordeBattle(p1.toActor(), p2.toActor());
    }

    /**
     * Starts a Horde Battle between a player and a wild Pokémon horde.
     *
     * @param p1 The player participant.
     * @param p2 The wild horde.
     * @return A {@link BattleStartResult} containing the started battle or validation errors.
     */
    private static BattleStartResult hordeBattle(PlayerBattleActor p1, HordeBattleActor p2) {
        BattleFormat format = AsymmetricBattleFormats.GEN_9_HORDE;
        ErroredBattleStart errors = new ErroredBattleStart();

        checkActor(p1, errors, format, getBattleTheme(p2), -1, List.of());

        if (errors.isEmpty()) {
            BattleSide side1 = createSide(format.getBattleType().getActorsPerSide(), p1);
            BattleSide side2 = createSide(format.getBattleType().getActorsPerSide(), p2);
            PokemonLocatorUtils.rearrangeBattle(side1, side2);
            return BattleRegistry.startBattle(format, side1, side2, true)
                .ifSuccessful(battle -> {
                    BattleInitEvent event = new BattleInitEvent(battle);
                    AsymmetricEvents.BATTLE_INIT.emit(event);
                    return Unit.INSTANCE;
                });
        }
        else return errors;
    }

    /**
     * Validates an actor's battle eligibility, applies level adjustments to a temporary party store,
     * checks for busy/fainted Pokémon, and configures the opposing battle BGM theme.
     *
     * @param actor              The actor to validate.
     * @param errors             The error accumulator.
     * @param battleTheme        The battle theme BGM to assign to the player.
     * @param adjustLevel        Target level scaling, or {@code -1}.
     * @param battlePartyStores  Output list storing temporary cloned party data for level-scaled battles.
     *
     * @see checkPlayerActor
     * @see checkAiActor
     */
    private static void checkActor(BattleActor actor, ErroredBattleStart errors, BattleFormat format, @Nullable ResourceLocation battleTheme, int adjustLevel, List<PlayerPartyStore> battlePartyStores) {
        if (actor instanceof PlayerBattleActor playerActor) checkPlayerActor(playerActor, errors, format, battleTheme, adjustLevel, battlePartyStores);
        else if (actor instanceof AIBattleActor aiActor && actor instanceof EntityBackedBattleActor<?>) checkAiActor(aiActor, errors, format, adjustLevel);
    }

    /**
     * Validates a player actor's battle eligibility, applies level adjustments to a temporary party store,
     * checks for busy/fainted Pokémon, and configures the opposing battle BGM theme.
     *
     * @param actor              The player to validate.
     * @param errors             The error accumulator.
     * @param battleTheme        The battle theme BGM to assign to the player.
     * @param adjustLevel        Target level scaling, or {@code -1}.
     * @param battlePartyStores  Output list storing temporary cloned party data for level-scaled battles.
     */
    private static void checkPlayerActor(PlayerBattleActor actor, ErroredBattleStart errors, BattleFormat format, @Nullable ResourceLocation battleTheme, int adjustLevel, List<PlayerPartyStore> battlePartyStores) {
        ServerPlayer player = actor.getEntity();
        if (player == null) return;

        List<BattlePokemon> battleTeam = actor.getPokemonList();

        if (adjustLevel > 0) {
            PlayerPartyStore tempStore = new PlayerPartyStore(player.getUUID());
            for (int i = 0; i < battleTeam.size(); i++) {
                BattlePokemon battlePokemon = battleTeam.get(i);
                battlePokemon.getEffectedPokemon().setLevel(adjustLevel);
                battlePokemon.getEffectedPokemon().heal();
                tempStore.set(i, battlePokemon.getEffectedPokemon());
            }
            battlePartyStores.add(tempStore);
        }

        if (battleTeam.isEmpty() || battleTeam.stream().allMatch(battlePokemon -> battlePokemon.getHealth() <= 0)) {
            errors.getParticipantErrors().get(actor).add(BattleStartError.Companion.insufficientPokemon(
                player,
                format.getBattleType().getSlotsPerActor(),
                actor.getPokemonList().size()
            ));
        }

        if (actor.getPokemonList().stream().anyMatch(battlePokemon -> battlePokemon.getEntity() != null && battlePokemon.getEntity().isBusy())) {
            errors.getParticipantErrors().get(actor).add(BattleStartError.Companion.targetIsBusy(player.getDisplayName()));
        }

        if (BattleRegistry.getBattleByParticipatingPlayer(player) != null) {
            errors.getParticipantErrors().get(actor).add(BattleStartError.Companion.alreadyInBattle(actor));
        }

        if (battleTheme != null) actor.setBattleTheme(battleTheme);
    }

    /**
     * Validates an AI actor's battle eligibility, applies level adjustments to a temporary party store,
     * checks for busy/fainted Pokémon, and configures the opposing battle BGM theme.
     *
     * @param actor              The player to validate.
     * @param errors             The error accumulator.
     * @param adjustLevel        Target level scaling, or {@code -1}.
     */
    private static void checkAiActor(AIBattleActor actor, ErroredBattleStart errors, BattleFormat format, int adjustLevel) {
        LivingEntity entity = ((EntityBackedBattleActor<? extends LivingEntity>) actor).getEntity();
        if (entity == null) return;

        List<BattlePokemon> battleTeam = actor.getPokemonList();

        if (adjustLevel > 0) {
            for (BattlePokemon battlePokemon : battleTeam) {
                battlePokemon.getEffectedPokemon().setLevel(adjustLevel);
                battlePokemon.getEffectedPokemon().heal();
            }
        }

        if (battleTeam.isEmpty() || battleTeam.stream().allMatch(battlePokemon -> battlePokemon.getHealth() <= 0)) {
            errors.getParticipantErrors().get(actor).add(BattleStartError.Companion.insufficientPokemon(
                entity,
                format.getBattleType().getSlotsPerActor(),
                actor.getPokemonList().size()
            ));
        }

        if (actor.getPokemonList().stream().anyMatch(battlePokemon -> battlePokemon.getEntity() != null && battlePokemon.getEntity().isBusy())) {
            errors.getParticipantErrors().get(actor).add(BattleStartError.Companion.targetIsBusy(actor.getName()));
        }
    }

    /**
     * Resolves the custom battle BGM theme associated with an actor or its underlying entity.
     *
     * @param actor The battle actor to query.
     * @return The {@link ResourceLocation} of the battle theme, or {@code null} if none is specified.
     */
    static ResourceLocation getBattleTheme(BattleActor actor) {
        ResourceLocation theme = switch (actor) {
            case PlayerBattleActor playerActor -> playerActor.getBattleTheme();
            case PokemonBattleActor pokemonActor when pokemonActor.getEntity() != null -> pokemonActor.getEntity().getBattleTheme();
            case NPCBattleActor npcActor -> npcActor.getEntity().getBattleTheme();
            case HordeBattleActor hordeActor when hordeActor.getEntity() != null -> hordeActor.getEntity().getBattleTheme();
            case null, default -> null;
        };
        if (theme == null && ModCompat.RCT_API.isLoaded()) return RCTAsymmetricCompat.getTheme(actor);
        return theme;
    }
}
