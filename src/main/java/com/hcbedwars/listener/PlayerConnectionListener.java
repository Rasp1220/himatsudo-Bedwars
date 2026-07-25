package com.hcbedwars.listener;

import com.hcbedwars.HCBedWars;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerQuitEvent;

public class PlayerConnectionListener implements Listener {

    private final HCBedWars plugin;

    public PlayerConnectionListener(HCBedWars plugin) {
        this.plugin = plugin;
    }

    @EventHandler
    public void onPlayerJoin(PlayerJoinEvent event) {
        Player player = event.getPlayer();
        plugin.getPlayerManager().getOrCreate(player);

        if (plugin.getGameManager().isRunning()) {
            plugin.getScoreboardManager().update(player);
        }
    }

    @EventHandler
    public void onPlayerQuit(PlayerQuitEvent event) {
        Player player = event.getPlayer();
        plugin.getRespawnManager().cancelRespawn(player.getUniqueId());

        if (plugin.getGameManager().isRunning()) {
            com.hcbedwars.team.BedWarsTeam team = plugin.getTeamManager().getTeamOf(player);
            if (team != null) {
                team.setDead(player.getUniqueId());
                plugin.getGameManager().checkElimination(team);
            }
        }

        plugin.getPlayerManager().remove(player.getUniqueId());
    }
}
