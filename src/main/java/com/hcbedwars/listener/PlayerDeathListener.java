package com.hcbedwars.listener;

import com.hcbedwars.HCBedWars;
import com.hcbedwars.player.BedWarsPlayer;
import com.hcbedwars.team.BedWarsTeam;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.PlayerDeathEvent;

public class PlayerDeathListener implements Listener {

    private final HCBedWars plugin;

    public PlayerDeathListener(HCBedWars plugin) {
        this.plugin = plugin;
    }

    @EventHandler(priority = EventPriority.HIGH)
    public void onPlayerDeath(PlayerDeathEvent event) {
        if (!plugin.getGameManager().isRunning()) return;

        Player dead = event.getEntity();
        event.setDeathMessage(null);
        event.getDrops().clear();
        event.setDroppedExp(0);
        event.setKeepInventory(false);

        Entity killer = dead.getKiller();
        if (killer instanceof Player killerPlayer) {
            BedWarsPlayer killerBw = plugin.getPlayerManager().getOrCreate(killerPlayer);
            BedWarsTeam deadTeam = plugin.getTeamManager().getTeamOf(dead);

            if (deadTeam != null && !deadTeam.isBedAlive()) {
                killerBw.addFinalKill();
                dead.sendMessage(com.hcbedwars.util.Messages.color(
                        "&c" + killerPlayer.getName() + " dealt the final blow!"));
            } else {
                killerBw.addKill();
            }
        }

        BedWarsPlayer deadBw = plugin.getPlayerManager().getOrCreate(dead);
        deadBw.addDeath();

        plugin.getRespawnManager().handleDeath(dead);
    }
}
