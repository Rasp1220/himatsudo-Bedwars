package com.hcbedwars.scoreboard;

import com.hcbedwars.HCBedWars;
import com.hcbedwars.player.BedWarsPlayer;
import com.hcbedwars.team.BedWarsTeam;
import com.hcbedwars.team.TeamColor;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.format.TextDecoration;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.scoreboard.DisplaySlot;
import org.bukkit.scoreboard.Objective;
import org.bukkit.scoreboard.Score;
import org.bukkit.scoreboard.Scoreboard;
import org.bukkit.scoreboard.Team;

import java.util.Collection;

public class ScoreboardManager {

    private static final String[] ENTRIES = {
            "§0", "§1", "§2", "§3", "§4",
            "§5", "§6", "§7", "§8", "§9",
            "§a", "§b", "§c", "§d", "§e", "§f"
    };

    private final HCBedWars plugin;

    public ScoreboardManager(HCBedWars plugin) {
        this.plugin = plugin;
    }

    public void update(Player player) {
        Scoreboard sb = Bukkit.getScoreboardManager().getNewScoreboard();
        Objective obj = sb.registerNewObjective("bedwars", "dummy",
                Component.text("BED WARS", NamedTextColor.AQUA, TextDecoration.BOLD));
        obj.setDisplaySlot(DisplaySlot.SIDEBAR);

        Collection<BedWarsTeam> teams = plugin.getTeamManager().getActiveTeams();
        BedWarsPlayer bwPlayer = plugin.getPlayerManager().getOrCreate(player);
        TeamColor myColor = bwPlayer.getTeam();
        BedWarsTeam myTeam = myColor != null ? plugin.getTeamManager().getTeam(myColor) : null;

        int lineScore = teams.size() + 4;

        setLine(sb, obj, lineScore--, ENTRIES[0], "");

        int entryIdx = 1;
        for (BedWarsTeam team : teams) {
            if (myTeam != null && team.getColor() == myTeam.getColor()) continue;
            String status = getStatus(team);
            String line = team.getColor().getChatColor() + team.getColor().getDisplayName()
                    + " §r " + status;
            setLine(sb, obj, lineScore--, ENTRIES[entryIdx++], line);
        }

        setLine(sb, obj, lineScore--, ENTRIES[entryIdx++], "");

        if (myTeam != null) {
            String myStatus = getStatus(myTeam);
            String myLine = myTeam.getColor().getChatColor() + myTeam.getColor().getDisplayName()
                    + " §r " + myStatus;
            setLine(sb, obj, lineScore--, ENTRIES[entryIdx++], myLine);
        }

        setLine(sb, obj, lineScore--, ENTRIES[entryIdx++], "");

        String yourTeam = "§7Your Team: "
                + (myTeam != null ? myTeam.getColor().getChatColor() + myTeam.getColor().getDisplayName() : "§cNone");
        setLine(sb, obj, lineScore, ENTRIES[entryIdx], yourTeam);

        player.setScoreboard(sb);
    }

    private String getStatus(BedWarsTeam team) {
        if (team.isEliminated()) return "❌";
        if (team.isBedAlive()) return "✅";
        return "🟧";
    }

    private void setLine(Scoreboard sb, Objective obj, int score, String entry, String text) {
        Team team = sb.registerNewTeam("l" + score);
        team.addEntry(entry);

        if (text.length() <= 64) {
            team.setPrefix(text);
        } else {
            team.setPrefix(text.substring(0, 64));
            team.setSuffix(text.substring(64, Math.min(text.length(), 128)));
        }

        Score s = obj.getScore(entry);
        s.setScore(score);
    }

    public void updateAll() {
        for (Player player : Bukkit.getOnlinePlayers()) {
            update(player);
        }
    }

    public void remove(Player player) {
        player.setScoreboard(Bukkit.getScoreboardManager().getMainScoreboard());
    }
}
