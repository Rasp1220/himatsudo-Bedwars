package com.hcbedwars.respawn;

import com.hcbedwars.HCBedWars;
import com.hcbedwars.team.BedWarsTeam;
import com.hcbedwars.util.Messages;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.title.Title;
import org.bukkit.GameMode;
import org.bukkit.entity.Player;
import org.bukkit.scheduler.BukkitRunnable;

import java.time.Duration;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class RespawnManager {

    private final HCBedWars plugin;
    private final Map<UUID, Integer> pendingRespawns = new HashMap<>();

    public RespawnManager(HCBedWars plugin) {
        this.plugin = plugin;
    }

    public void handleDeath(Player player) {
        BedWarsTeam team = plugin.getTeamManager().getTeamOf(player);
        if (team == null) return;

        team.setDead(player.getUniqueId());

        if (team.isBedAlive()) {
            scheduleRespawn(player, team);
        } else {
            makeSpectator(player);
            plugin.getGameManager().checkElimination(team);
        }
    }

    private void scheduleRespawn(Player player, BedWarsTeam team) {
        int respawnTime = plugin.getConfig().getInt("game.respawn-time", 5);
        player.setGameMode(GameMode.SPECTATOR);

        BukkitRunnable task = new BukkitRunnable() {
            int countdown = respawnTime;

            @Override
            public void run() {
                if (!player.isOnline()) {
                    cancel();
                    pendingRespawns.remove(player.getUniqueId());
                    return;
                }

                if (countdown > 0) {
                    player.sendActionBar(Messages.raw("respawn-countdown", "time", countdown));
                    countdown--;
                } else {
                    cancel();
                    pendingRespawns.remove(player.getUniqueId());

                    if (!team.isBedAlive()) {
                        makeSpectator(player);
                        Messages.send(player, "no-respawn");
                        plugin.getGameManager().checkElimination(team);
                        return;
                    }
                    respawn(player, team);
                }
            }
        };

        int taskId = task.runTaskTimer(plugin, 0L, 20L).getTaskId();
        pendingRespawns.put(player.getUniqueId(), taskId);
    }

    public void respawn(Player player, BedWarsTeam team) {
        team.setAlive(player.getUniqueId());
        player.setGameMode(GameMode.SURVIVAL);
        player.setHealth(20.0);
        player.setFoodLevel(20);
        player.setSaturation(20.0f);
        player.getInventory().clear();

        plugin.getGameManager().giveTeamItems(player, team);

        if (team.getSpawnLocation() != null) {
            player.teleport(team.getSpawnLocation());
        } else if (team.getBedLocation() != null) {
            player.teleport(team.getBedLocation().add(0, 1, 0));
        }

        Title title = Title.title(
                Component.text("RESPAWNED", NamedTextColor.GREEN),
                Component.text("Fight!", NamedTextColor.YELLOW),
                Title.Times.times(Duration.ofMillis(500), Duration.ofMillis(1500), Duration.ofMillis(500))
        );
        player.showTitle(title);

        plugin.getScoreboardManager().update(player);
    }

    public void makeSpectator(Player player) {
        player.setGameMode(GameMode.SPECTATOR);
        plugin.getPlayerManager().getOrCreate(player).setSpectating(true);
    }

    public void cancelRespawn(UUID uuid) {
        Integer taskId = pendingRespawns.remove(uuid);
        if (taskId != null) plugin.getServer().getScheduler().cancelTask(taskId);
    }

    public void cancelAll() {
        for (int taskId : pendingRespawns.values()) {
            plugin.getServer().getScheduler().cancelTask(taskId);
        }
        pendingRespawns.clear();
    }
}
