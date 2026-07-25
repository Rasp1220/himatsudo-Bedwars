package com.hcbedwars.base;

import com.hcbedwars.HCBedWars;
import com.hcbedwars.player.BedWarsPlayer;
import com.hcbedwars.team.BedWarsTeam;
import com.hcbedwars.team.TeamArea;
import com.hcbedwars.util.Messages;
import net.kyori.adventure.text.Component;
import org.bukkit.Bukkit;
import org.bukkit.GameMode;
import org.bukkit.Sound;
import org.bukkit.entity.Player;
import org.bukkit.scheduler.BukkitRunnable;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class BaseManager {

    private static final long HEAL_INTERVAL_TICKS = 40L;
    private static final double HEAL_AMOUNT = 1.0;
    private static final long INTRUSION_COOLDOWN_TICKS = 200L;

    private final HCBedWars plugin;
    private int taskId = -1;
    private final Map<String, Long> intrusionCooldowns = new HashMap<>();

    public BaseManager(HCBedWars plugin) {
        this.plugin = plugin;
    }

    public void start() {
        if (taskId != -1) return;
        taskId = new BukkitRunnable() {
            @Override
            public void run() {
                if (!plugin.getGameManager().isRunning()) return;
                tick();
            }
        }.runTaskTimer(plugin, HEAL_INTERVAL_TICKS, HEAL_INTERVAL_TICKS).getTaskId();
    }

    public void stop() {
        if (taskId != -1) {
            plugin.getServer().getScheduler().cancelTask(taskId);
            taskId = -1;
        }
        intrusionCooldowns.clear();
    }

    private void tick() {
        for (Player player : Bukkit.getOnlinePlayers()) {
            if (player.getGameMode() == GameMode.SPECTATOR) continue;

            BedWarsPlayer bwPlayer = plugin.getPlayerManager().get(player);
            if (bwPlayer == null || bwPlayer.isSpectating()) continue;

            BedWarsTeam myTeam = plugin.getTeamManager().getTeamOf(player);
            if (myTeam == null) continue;

            for (BedWarsTeam team : plugin.getTeamManager().getActiveTeams()) {
                TeamArea area = team.getArea();
                if (area == null || !area.isComplete()) continue;
                if (!area.contains(player.getLocation())) continue;

                if (team.getColor() == myTeam.getColor()) {
                    applyBaseHealing(player);
                } else {
                    notifyIntrusion(player, myTeam, team);
                }
                break;
            }
        }
    }

    private void applyBaseHealing(Player player) {
        double current = player.getHealth();
        double max = player.getMaxHealth();
        if (current < max) {
            player.setHealth(Math.min(current + HEAL_AMOUNT, max));
        }
    }

    private void notifyIntrusion(Player intruder, BedWarsTeam intruderTeam, BedWarsTeam defendingTeam) {
        String cooldownKey = defendingTeam.getColor().name() + ":" + intruder.getUniqueId();
        long now = System.currentTimeMillis();
        Long lastNotify = intrusionCooldowns.get(cooldownKey);
        long cooldownMs = INTRUSION_COOLDOWN_TICKS * 50L;

        if (lastNotify != null && now - lastNotify < cooldownMs) return;

        intrusionCooldowns.put(cooldownKey, now);

        Component msg = Messages.color(
                "&c⚠ " + intruderTeam.getColor().getChatColor()
                + intruder.getName()
                + " &c&lが拠点に侵入しました！");

        for (UUID memberId : defendingTeam.getMembers()) {
            Player member = Bukkit.getPlayer(memberId);
            if (member == null || member.getGameMode() == GameMode.SPECTATOR) continue;
            member.sendMessage(msg);
            member.playSound(member.getLocation(), Sound.BLOCK_NOTE_BLOCK_BELL, 1.0f, 1.5f);
        }
    }
}
