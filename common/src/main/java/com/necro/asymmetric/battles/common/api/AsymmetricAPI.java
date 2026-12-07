package com.necro.asymmetric.battles.common.api;

import com.cobblemon.mod.common.api.battles.model.PokemonBattle;
import com.cobblemon.mod.common.api.battles.model.actor.BattleActor;
import com.cobblemon.mod.common.api.pokemon.PokemonProperties;
import com.cobblemon.mod.common.api.pokemon.evolution.progress.EvolutionProgress;
import com.cobblemon.mod.common.api.spawning.CobblemonSpawnPools;
import com.cobblemon.mod.common.api.spawning.SpawnCause;
import com.cobblemon.mod.common.api.spawning.spawner.BasicSpawner;
import com.cobblemon.mod.common.api.storage.party.PlayerPartyStore;
import com.cobblemon.mod.common.battles.*;
import com.cobblemon.mod.common.battles.actor.PlayerBattleActor;
import com.cobblemon.mod.common.battles.pokemon.BattlePokemon;
import com.cobblemon.mod.common.battles.runner.ShowdownService;
import com.cobblemon.mod.common.pokemon.Pokemon;
import com.cobblemon.mod.common.pokemon.evolution.progress.LastBattleCriticalHitsEvolutionProgress;
import com.necro.asymmetric.battles.common.api.spawning.BattleSpawnPool;
import com.necro.asymmetric.battles.common.api.spawning.BattleSpawnablePosition;
import com.necro.asymmetric.battles.common.battle.AsymmetricActorType;
import com.necro.asymmetric.battles.common.network.AsymmetricNetworkMessages;
import com.necro.asymmetric.battles.common.registry.SpawnPoolTypeRegistry;
import com.necro.asymmetric.battles.common.util.AsymmetricUtils;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import org.jetbrains.annotations.Nullable;

import java.util.*;
import java.util.function.Supplier;

/**
 * Core runtime API for dynamically modifying active Cobblemon battles.
 * <p>
 * This class provides utility functions to join or substitute a {@link BattleActor}
 * into an ongoing Multi Battle without restarting the battle engine.
 */
public class AsymmetricAPI {
    public static BasicSpawner SPAWNER;

    /**
     * Dynamically injects a new {@link BattleActor} into an ongoing Multi Battle at the specified side slot.
     *
     * @param actor  The {@link BattleActor} joining the battle (Player, NPC, Wild, or Horde actor).
     * @param battle The active {@link PokemonBattle} instance.
     * @param slot   The battle side slot (1 to 4):
     *               <ul>
     *                 <li><b>Side 1 (Ally Team):</b>
     *                   <ul>
     *                     <li>{@code slot = 1} (Showdown {@code p1}): Primary actor (Index 0).</li>
     *                     <li>{@code slot = 3} (Showdown {@code p3}): Ally actor (Index 1).</li>
     *                   </ul>
     *                 </li>
     *                 <li><b>Side 2 (Opposing Team):</b>
     *                   <ul>
     *                     <li>{@code slot = 2} (Showdown {@code p2}): Primary opponent (Index 0).</li>
     *                     <li>{@code slot = 4} (Showdown {@code p4}): Ally opponent (Index 1).</li>
     *                   </ul>
     *                 </li>
     *               </ul>
     *
     * @see AsymmetricBattleBuilder#multiBattle(BattleParticipant, BattleParticipant, BattleParticipant, BattleParticipant, BattleFormat)
     */
    public static void setMultiBattleActor(BattleActor actor, PokemonBattle battle, int slot) {
        if (!AsymmetricUtils.formatStartsWith(battle, "multi", "raid_", "horde")) return;
        int side = slot == 1 || slot == 3 ? 1 : 2;
        int index = slot == 1 || slot == 2 ? 0 : 1;
        setBattleActor(actor, battle, side, index);
    }

    /**
     * Dynamically injects a new {@link BattleActor} into an ongoing Raid Battle at the specified slot.
     *
     * @param actor  The {@link BattleActor} joining the battle (Player, NPC, Trainer).
     * @param battle The active {@link PokemonBattle} instance.
     * @param slot   The battle side slot (0 - 3):
     *               <ul>
     *                 <li><b>Side 1 (Ally Team):</b>
     *                   <ul>
     *                     <li>{@code slot = 0} (Showdown {@code p1}): Raid participant (Index 0).</li>
     *                     <li>{@code slot = 1} (Showdown {@code p3}): Raid participant (Index 1).</li>
     *                     <li>{@code slot = 2} (Showdown {@code p5}): Raid participant (Index 2).</li>
     *                     <li>{@code slot = 3} (Showdown {@code p7}): Raid participant (Index 3).</li>
     *                   </ul>
     *                 </li>
     *                 <li><b>Side 2 (Opposing Team):</b>
     *                   <ul>
     *                     <li>(Showdown {@code p2}): Raid boss (Index 0).</li>
     *                   </ul>
     *                 </li>
     *               </ul>
     */
    public static void setRaidBattleActor(BattleActor actor, PokemonBattle battle, int slot) {
        if (!battle.getFormat().getBattleType().getName().equalsIgnoreCase("raid")) return;
        setBattleActor(actor, battle, 1, slot);
    }

    /**
     * Dynamically injects a new {@link BattleActor} into an ongoing Raid Battle at the next empty slot.
     *
     * @param actor  The {@link BattleActor} joining the battle (Player, NPC, Trainer).
     * @param battle The active {@link PokemonBattle} instance.
     *
     * @see AsymmetricAPI#setRaidBattleActor(BattleActor, PokemonBattle, int)
     */
    public static void setRaidBattleActor(BattleActor actor, PokemonBattle battle) {
        int index = -1;
        BattleActor[] actors = battle.getSide1().getActors();
        for (int i = 0; i < actors.length; i++) {
            if (actors[i].getType() == AsymmetricActorType.DUMMY) {
                index = i;
                break;
            }
        }

        if (index == -1 || index > 3) return;
        setRaidBattleActor(actor, battle, index);
    }

    private static void setBattleActor(BattleActor actor, PokemonBattle battle, int side, int index) {
        if (battle.getEnded()) return;

        PlayerPartyStore playerStore = null;

        if (battle.getFormat().getAdjustLevel() > 0) {
            if (actor instanceof PlayerBattleActor player) playerStore = new PlayerPartyStore(player.getUuid());
            for (int i = 0; i < actor.getPokemonList().size(); i++) {
                BattlePokemon battlePokemon = actor.getPokemonList().get(i);
                battlePokemon.getEffectedPokemon().setLevel(battle.getFormat().getAdjustLevel());
                battlePokemon.getEffectedPokemon().heal();
                if (playerStore != null) playerStore.set(i, battlePokemon.getEffectedPokemon());
            }
        }

        BattleSide battleSide = side == 1 ? battle.getSide1() : battle.getSide2();
        battleSide.getActors()[index] = actor;
        int slot = showdownId(side, index);
        actor.setBattle(battle);
        actor.setShowdownId("p" + slot);
        if (!actor.getPokemonList().isEmpty()) {
            for (int i = 0; i < Math.min(actor.getPokemonList().size(), battle.getFormat().getBattleType().getSlotsPerActor()); i++) {
                BattlePokemon pokemon = actor.getPokemonList().get(i);
                actor.getActivePokemon().add(new ActiveBattlePokemon(actor, pokemon.getEntity() != null ? pokemon : null));
            }
        }
        actor.getPokemonList().forEach(pokemon -> {
            if (pokemon.getEntity() != null) pokemon.getEntity().setBattleId(battle.getBattleId());
            pokemon.getEffectedPokemon().getEvolutionProxy().current().progress()
                .stream().filter(LastBattleCriticalHitsEvolutionProgress.class::isInstance)
                .forEach(EvolutionProgress::reset);
        });
        if (actor instanceof PlayerBattleActor playerActor) {
            BattleActor foeActor = Arrays.stream(battleSide.getOppositeSide().getActors()).filter(a -> a.getType() != AsymmetricActorType.DUMMY).findFirst().orElse(null);
            ResourceLocation theme = foeActor != null ? AsymmetricBattleBuilder.getBattleTheme(foeActor) : null;
            if (theme != null) playerActor.setBattleTheme(theme);
        }

        List<String> messages = new ArrayList<>();
        messages.add(String.format(
            ">insertactor %1$d %2$s %3$s",
            slot - 1,
            actor.getUuid(),
            BattleRegistry.INSTANCE.packTeam(actor.getPokemonList())
        ));

        ShowdownService.Companion.getService().send(battle.getBattleId(), messages.toArray(new String[]{}));
        for (BattleActor iterActor : battle.getActors()) {
            if (!(iterActor instanceof PlayerBattleActor player)) continue;
            AsymmetricNetworkMessages.BATTLE_ACTOR_UPDATE.accept(player.getEntity(), side, index, player.getSide() == battleSide, actor);
        }
        if (playerStore != null) battle.getBattlePartyStores().add(playerStore);

        if (!battle.getPlayers().isEmpty()) {
            MinecraftServer server = battle.getPlayers().getFirst().getServer();
            if (server == null) return;
            for (UUID spectatorId : battle.getSpectators()) {
                ServerPlayer spectator = server.getPlayerList().getPlayer(spectatorId);
                if (spectator != null) AsymmetricNetworkMessages.BATTLE_ACTOR_UPDATE.accept(spectator, side, index, false, actor);
            }
        }
    }

    private static int showdownId(int side, int index) {
        return (side - 1) % 2 + 1 + index * 2;
    }

    /**
     * Randomly spawns a Pokémon from a {@link BattleSpawnPool}.
     *
     * @param pool            The {@link BattleSpawnPool} to generate a spawn from mid-battle.
     * @param player          The {@link ServerPlayer} triggering the battle spawn.
     * @param level           The {@link ServerLevel} the battle is taking place in.
     * @param blockPos        The {@link BlockPos} of the battle spawn.
     * @param battle          The active {@link PokemonBattle} instance.
     * @param rootProperties  The {@link PokemonProperties} of the base Pokémon all battle spawns are based on.
     * @param baseLevel       The level of the base Pokémon.
     * @param defaultSpawn    A {@link Supplier} of a {@link Pokemon} to spawn if no other spawns are available.
     *
     * @see BattleSpawnPool
     */
    public static @Nullable Pokemon getRandomBattleSpawn(@Nullable BattleSpawnPool pool, ServerPlayer player, ServerLevel level, BlockPos blockPos, PokemonBattle battle, PokemonProperties rootProperties, int baseLevel, Supplier<Pokemon> defaultSpawn) {
        if (pool == null) return defaultSpawn.get();
        SpawnCause cause = new SpawnCause(SPAWNER, player);
        BattleSpawnablePosition spawnablePosition = new BattleSpawnablePosition(cause, level, blockPos, List.of(), battle, rootProperties, baseLevel);
        Pokemon pokemon = pool.getRandom(spawnablePosition, player);
        return pokemon != null ? pokemon : defaultSpawn.get();
    }

    /**
     * Randomly spawns a Pokémon from a {@link BattleSpawnPool} with no default spawn.
     *
     * @param pool            The {@link BattleSpawnPool} to generate a spawn from mid-battle.
     * @param player          The {@link ServerPlayer} triggering the battle spawn.
     * @param level           The {@link ServerLevel} the battle is taking place in.
     * @param blockPos        The {@link BlockPos} of the battle spawn.
     * @param battle          The active {@link PokemonBattle} instance.
     * @param rootProperties  The {@link PokemonProperties} of the base Pokémon all battle spawns are based on.
     * @param baseLevel       The level of the base Pokémon.
     *
     * @see BattleSpawnPool
     */
    public static @Nullable Pokemon getRandomBattleSpawn(@Nullable BattleSpawnPool pool, ServerPlayer player, ServerLevel level, BlockPos blockPos, PokemonBattle battle, PokemonProperties rootProperties, int baseLevel) {
        return getRandomBattleSpawn(pool, player, level, blockPos, battle, rootProperties, baseLevel, () -> null);
    }

    /**
     * Randomly spawns a Pokémon from a {@link BattleSpawnPool} type.
     *
     * @param type            The type of {@link BattleSpawnPool} to generate a spawn from mid-battle.
     * @param player          The {@link ServerPlayer} triggering the battle spawn.
     * @param level           The {@link ServerLevel} the battle is taking place in.
     * @param blockPos        The {@link BlockPos} of the battle spawn.
     * @param battle          The active {@link PokemonBattle} instance.
     * @param rootProperties  The {@link PokemonProperties} of the base Pokémon all battle spawns are based on.
     * @param baseLevel       The level of the base Pokémon.
     * @param defaultSpawn    A {@link Supplier} of a {@link Pokemon} to spawn if no other spawns are available.
     *
     * @see BattleSpawnPool
     */
    public static @Nullable Pokemon getRandomBattleSpawn(String type, ServerPlayer player, ServerLevel level, BlockPos blockPos, PokemonBattle battle, PokemonProperties rootProperties, int baseLevel, Supplier<Pokemon> defaultSpawn) {
        return getRandomBattleSpawn(SpawnPoolTypeRegistry.get(type, rootProperties), player, level, blockPos, battle, rootProperties, baseLevel, defaultSpawn);
    }

    /**
     * Randomly spawns a Pokémon from a {@link BattleSpawnPool} type with no default spawn.
     *
     * @param type            The type of {@link BattleSpawnPool} to generate a spawn from mid-battle.
     * @param player          The {@link ServerPlayer} triggering the battle spawn.
     * @param level           The {@link ServerLevel} the battle is taking place in.
     * @param blockPos        The {@link BlockPos} of the battle spawn.
     * @param battle          The active {@link PokemonBattle} instance.
     * @param rootProperties  The {@link PokemonProperties} of the base Pokémon all battle spawns are based on.
     * @param baseLevel       The level of the base Pokémon.
     *
     * @see BattleSpawnPool
     */
    public static @Nullable Pokemon getRandomBattleSpawn(String type, ServerPlayer player, ServerLevel level, BlockPos blockPos, PokemonBattle battle, PokemonProperties rootProperties, int baseLevel) {
        return getRandomBattleSpawn(type, player, level, blockPos, battle, rootProperties, baseLevel, () -> null);
    }

    public static void onServerStart() {
        SPAWNER = new BasicSpawner("battle", CobblemonSpawnPools.WORLD_SPAWN_POOL, 0, Map.of());
    }
}
