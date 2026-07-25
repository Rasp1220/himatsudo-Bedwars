package com.hcbedwars.game;

import com.hcbedwars.HCBedWars;
import com.hcbedwars.team.BedWarsTeam;
import com.hcbedwars.team.TeamColor;
import com.hcbedwars.util.Messages;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.format.TextDecoration;
import net.kyori.adventure.title.Title;
import org.bukkit.Bukkit;
import org.bukkit.Color;
import org.bukkit.FireworkEffect;
import org.bukkit.GameMode;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.Sound;
import org.bukkit.entity.Firework;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.FireworkMeta;
import org.bukkit.scheduler.BukkitRunnable;

import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class GameManager {

    private final HCBedWars plugin;
    private GameState state = GameState.WAITING;
    private int startTaskId = -1;

    public GameManager(HCBedWars plugin) {
        this.plugin = plugin;
    }

    public GameState getState() { return state; }
    public boolean isRunning() { return state == GameState.RUNNING; }
    public boolean isWaiting() { return state == GameState.WAITING || state == GameState.STARTING; }

    public boolean startGame() {
        if (state != GameState.WAITING) return false;

        List<Player> online = new ArrayList<>(Bukkit.getOnlinePlayers());
        int minPlayers = plugin.getConfig().getInt("game.min-players", 2);

        if (online.size() < minPlayers) return false;

        int countdown = plugin.getConfig().getInt("game.start-countdown", 10);
        state = GameState.STARTING;

        plugin.getTeamManager().randomAssign(online);

        new BukkitRunnable() {
            int remaining = countdown;

            @Override
            public void run() {
                if (remaining > 0) {
                    Bukkit.broadcast(Messages.color("&eGame starts in &6" + remaining + "&e seconds!"));
                    remaining--;
                } else {
                    cancel();
                    launchGame(online);
                }
            }
        }.runTaskTimer(plugin, 0L, 20L);

        return true;
    }

    private void launchGame(List<Player> players) {
        state = GameState.RUNNING;
        plugin.getGeneratorManager().startAll();

        for (Player player : players) {
            BedWarsTeam team = plugin.getTeamManager().getTeamOf(player);
            if (team != null) {
                player.setGameMode(GameMode.SURVIVAL);
                player.getInventory().clear();
                giveTeamItems(player, team);
                if (team.getSpawnLocation() != null) {
                    player.teleport(team.getSpawnLocation());
                }
            }
            plugin.getScoreboardManager().update(player);
        }

        plugin.getBaseManager().start();
        Messages.broadcast("game-start");
        for (Player p : Bukkit.getOnlinePlayers()) {
            p.playSound(p.getLocation(), Sound.ENTITY_ENDER_DRAGON_GROWL, 1.0f, 1.0f);
        }
    }

    public void stopGame(BedWarsTeam winner) {
        if (state == GameState.ENDING) return;
        state = GameState.ENDING;

        plugin.getGeneratorManager().stopAll();
        plugin.getRespawnManager().cancelAll();
        plugin.getBaseManager().stop();

        if (winner != null) {
            announceWinner(winner);
        }

        new BukkitRunnable() {
            int delay = 10;

            @Override
            public void run() {
                if (delay <= 0) {
                    cancel();
                    resetGame();
                } else {
                    delay--;
                }
            }
        }.runTaskTimer(plugin, 20L, 20L);
    }

    private void announceWinner(BedWarsTeam winner) {
        Title title = Title.title(
                Component.text(winner.getColor().getDisplayName() + " WINS!", winner.getColor().getTextColor(), TextDecoration.BOLD),
                Component.text("Congratulations!", NamedTextColor.YELLOW),
                Title.Times.times(Duration.ofMillis(500), Duration.ofMillis(4000), Duration.ofMillis(1000))
        );

        for (Player player : Bukkit.getOnlinePlayers()) {
            player.showTitle(title);
            player.playSound(player.getLocation(), Sound.UI_TOAST_CHALLENGE_COMPLETE, 1.0f, 1.0f);
            launchFirework(player.getLocation(), winner.getColor());
        }

        Messages.broadcast("game-win", "team", winner.getColor().getDisplayName());
    }

    private void launchFirework(Location loc, TeamColor color) {
        if (loc.getWorld() == null) return;
        Firework fw = loc.getWorld().spawn(loc, Firework.class);
        FireworkMeta meta = fw.getFireworkMeta();
        Color fwColor = switch (color) {
            case RED -> Color.RED;
            case BLUE -> Color.BLUE;
            case GREEN -> Color.GREEN;
            case YELLOW -> Color.YELLOW;
        };
        meta.addEffect(FireworkEffect.builder()
                .with(FireworkEffect.Type.BALL_LARGE)
                .withColor(fwColor)
                .withFade(Color.WHITE)
                .withTrail()
                .build());
        meta.setPower(1);
        fw.setFireworkMeta(meta);
    }

    public void handleBedDestroyed(BedWarsTeam team, Player destroyer) {
        team.destroyBed();
        plugin.getBedManager().removeBed(team.getColor());

        Messages.broadcast("bed-broken",
                "team", team.getColor().getDisplayName(),
                "player", destroyer != null ? destroyer.getName() : "unknown");

        Title title = Title.title(
                Component.text("BED DESTROYED!", NamedTextColor.RED, TextDecoration.BOLD),
                Component.text("You can no longer respawn!", NamedTextColor.YELLOW),
                Title.Times.times(Duration.ofMillis(300), Duration.ofMillis(3000), Duration.ofMillis(500))
        );

        for (UUID memberId : team.getMembers()) {
            Player member = Bukkit.getPlayer(memberId);
            if (member != null) {
                member.showTitle(title);
                member.playSound(member.getLocation(), Sound.ENTITY_LIGHTNING_BOLT_THUNDER, 1.0f, 0.8f);
            }
        }

        if (destroyer != null) {
            plugin.getPlayerManager().getOrCreate(destroyer).addBedDestroyed();
        }

        plugin.getScoreboardManager().updateAll();
        checkElimination(team);
    }

    public void checkElimination(BedWarsTeam team) {
        if (!team.isEliminated()) return;

        Messages.broadcast("team-eliminated", "team", team.getColor().getDisplayName());
        plugin.getScoreboardManager().updateAll();
        checkWinCondition();
    }

    public void checkWinCondition() {
        List<BedWarsTeam> remaining = plugin.getTeamManager().getRemainingTeams();
        if (remaining.size() <= 1) {
            BedWarsTeam winner = remaining.isEmpty() ? null : remaining.get(0);
            stopGame(winner);
        }
    }

    public void resetGame() {
        state = GameState.WAITING;
        plugin.getTeamManager().resetAllTeams();
        plugin.getPlayerManager().clearAll();
        plugin.getSpecialItemManager().cleanup();
        plugin.getRespawnManager().cancelAll();

        for (Player player : Bukkit.getOnlinePlayers()) {
            player.getInventory().clear();
            player.setGameMode(GameMode.SURVIVAL);
            player.setHealth(20.0);
            player.setFoodLevel(20);
            plugin.getScoreboardManager().remove(player);
        }
    }

    public void giveTeamItems(Player player, BedWarsTeam team) {
        player.getInventory().addItem(new ItemStack(Material.WOODEN_SWORD));
        player.getInventory().addItem(new ItemStack(team.getColor().getWoolMaterial(), 8));
    }

    public void forceStart() {
        if (state != GameState.WAITING) return;
        List<Player> online = new ArrayList<>(Bukkit.getOnlinePlayers());
        plugin.getTeamManager().randomAssign(online);
        launchGame(online);
    }

    public void forceStop() {
        stopGame(null);
    }
}
