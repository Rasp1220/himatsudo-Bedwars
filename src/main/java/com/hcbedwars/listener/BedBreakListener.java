package com.hcbedwars.listener;

import com.hcbedwars.HCBedWars;
import com.hcbedwars.team.BedWarsTeam;
import com.hcbedwars.team.TeamColor;
import org.bukkit.block.Block;
import org.bukkit.block.data.type.Bed;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.block.BlockBreakEvent;

public class BedBreakListener implements Listener {

    private final HCBedWars plugin;

    public BedBreakListener(HCBedWars plugin) {
        this.plugin = plugin;
    }

    @EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
    public void onBlockBreak(BlockBreakEvent event) {
        if (!plugin.getGameManager().isRunning()) return;

        Block block = event.getBlock();
        if (!(block.getBlockData() instanceof Bed)) return;

        Player player = event.getPlayer();
        TeamColor brokenTeamColor = plugin.getBedManager().getTeamForBed(block);
        if (brokenTeamColor == null) return;

        BedWarsTeam brokenTeam = plugin.getTeamManager().getTeam(brokenTeamColor);
        if (brokenTeam == null) return;

        BedWarsTeam playerTeam = plugin.getTeamManager().getTeamOf(player);

        if (playerTeam != null && playerTeam.getColor() == brokenTeamColor) {
            event.setCancelled(true);
            player.sendMessage(com.hcbedwars.util.Messages.color("&cYou cannot break your own team's bed!"));
            return;
        }

        event.setDropItems(false);

        plugin.getGameManager().handleBedDestroyed(brokenTeam, player);
    }
}
