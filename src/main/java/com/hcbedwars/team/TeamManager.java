package com.hcbedwars.team;

import com.hcbedwars.HCBedWars;
import com.hcbedwars.player.BedWarsPlayer;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.entity.Player;

import java.io.File;
import java.io.IOException;
import java.util.*;

public class TeamManager {

    private final HCBedWars plugin;
    private final Map<TeamColor, BedWarsTeam> teams = new EnumMap<>(TeamColor.class);
    private final Map<TeamColor, TeamArea> areas = new EnumMap<>(TeamColor.class);
    private final Map<TeamColor, Location2Pos> tempPos = new EnumMap<>(TeamColor.class);
    private int teamCount = 4;

    private static final class Location2Pos {
        org.bukkit.Location pos1;
        org.bukkit.Location pos2;
    }

    public TeamManager(HCBedWars plugin) {
        this.plugin = plugin;
        loadConfig();
        initTeams();
    }

    private void initTeams() {
        teams.clear();
        for (TeamColor color : TeamColor.forTeamCount(teamCount)) {
            BedWarsTeam team = new BedWarsTeam(color);
            TeamArea area = areas.getOrDefault(color, new TeamArea(color));
            team.setArea(area);
            teams.put(color, team);
        }
    }

    public void setTeamCount(int count) {
        if (count != 2 && count != 3 && count != 4) return;
        this.teamCount = count;
        plugin.getConfig().set("game.teams", count);
        plugin.saveConfig();
        initTeams();
    }

    public int getTeamCount() { return teamCount; }

    public Collection<BedWarsTeam> getActiveTeams() { return teams.values(); }

    public BedWarsTeam getTeam(TeamColor color) { return teams.get(color); }

    public BedWarsTeam getTeamOf(Player player) {
        for (BedWarsTeam team : teams.values()) {
            if (team.hasMember(player.getUniqueId())) return team;
        }
        return null;
    }

    public boolean assignToTeam(Player player, TeamColor color) {
        BedWarsTeam team = teams.get(color);
        if (team == null) return false;
        for (BedWarsTeam t : teams.values()) {
            if (t.hasMember(player.getUniqueId())) return false;
        }
        team.addMember(player.getUniqueId());
        plugin.getPlayerManager().getOrCreate(player).setTeam(color);
        return true;
    }

    public void randomAssign(List<Player> players) {
        List<Player> shuffled = new ArrayList<>(players);
        Collections.shuffle(shuffled);

        List<BedWarsTeam> teamList = new ArrayList<>(teams.values());
        int teamIdx = 0;

        for (Player player : shuffled) {
            BedWarsTeam team = teamList.get(teamIdx % teamList.size());
            team.addMember(player.getUniqueId());
            plugin.getPlayerManager().getOrCreate(player).setTeam(team.getColor());
            teamIdx++;
        }
    }

    public void resetAllTeams() {
        for (BedWarsTeam team : teams.values()) {
            team.clear();
        }
    }

    public TeamArea getOrCreateArea(TeamColor color) {
        return areas.computeIfAbsent(color, TeamArea::new);
    }

    public void setAreaPos1(TeamColor color, org.bukkit.Location loc) {
        TeamArea area = getOrCreateArea(color);
        area.setPos1(loc);
        areas.put(color, area);
        saveAreas();
    }

    public void setAreaPos2(TeamColor color, org.bukkit.Location loc) {
        TeamArea area = getOrCreateArea(color);
        area.setPos2(loc);
        areas.put(color, area);
        saveAreas();
    }

    public BedWarsTeam findAreaTeam(org.bukkit.Location loc) {
        for (BedWarsTeam team : teams.values()) {
            TeamArea area = team.getArea();
            if (area != null && area.contains(loc)) return team;
        }
        return null;
    }

    private void loadConfig() {
        teamCount = plugin.getConfig().getInt("game.teams", 4);
        File dataFile = new File(plugin.getDataFolder(), "areas.yml");
        if (!dataFile.exists()) return;

        YamlConfiguration cfg = YamlConfiguration.loadConfiguration(dataFile);
        for (TeamColor color : TeamColor.values()) {
            ConfigurationSection sec = cfg.getConfigurationSection(color.name());
            if (sec == null) continue;
            TeamArea area = new TeamArea(color);
            if (sec.contains("pos1")) {
                area.setPos1((org.bukkit.Location) sec.get("pos1"));
            }
            if (sec.contains("pos2")) {
                area.setPos2((org.bukkit.Location) sec.get("pos2"));
            }
            areas.put(color, area);
        }
    }

    private void saveAreas() {
        File dataFile = new File(plugin.getDataFolder(), "areas.yml");
        YamlConfiguration cfg = new YamlConfiguration();
        for (Map.Entry<TeamColor, TeamArea> entry : areas.entrySet()) {
            TeamArea area = entry.getValue();
            if (area.getPos1() != null) cfg.set(entry.getKey().name() + ".pos1", area.getPos1());
            if (area.getPos2() != null) cfg.set(entry.getKey().name() + ".pos2", area.getPos2());
        }
        try {
            cfg.save(dataFile);
        } catch (IOException e) {
            plugin.getLogger().severe("Failed to save areas.yml: " + e.getMessage());
        }
    }

    public List<BedWarsTeam> getRemainingTeams() {
        List<BedWarsTeam> remaining = new ArrayList<>();
        for (BedWarsTeam team : teams.values()) {
            if (!team.isEliminated()) remaining.add(team);
        }
        return remaining;
    }

    public List<BedWarsTeam> getEliminatedTeams() {
        List<BedWarsTeam> eliminated = new ArrayList<>();
        for (BedWarsTeam team : teams.values()) {
            if (team.isEliminated()) eliminated.add(team);
        }
        return eliminated;
    }
}
