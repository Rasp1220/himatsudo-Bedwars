package com.hcbedwars.team;

import org.bukkit.Location;
import org.bukkit.entity.Player;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.UUID;

public class BedWarsTeam {

    private final TeamColor color;
    private final List<UUID> members = new ArrayList<>();
    private final List<UUID> alive = new ArrayList<>();
    private boolean bedAlive = true;
    private Location bedLocation;
    private Location spawnLocation;
    private TeamArea area;

    public BedWarsTeam(TeamColor color) {
        this.color = color;
    }

    public TeamColor getColor() { return color; }

    public List<UUID> getMembers() { return Collections.unmodifiableList(members); }

    public void addMember(UUID uuid) {
        if (!members.contains(uuid)) members.add(uuid);
        if (!alive.contains(uuid)) alive.add(uuid);
    }

    public void removeMember(UUID uuid) {
        members.remove(uuid);
        alive.remove(uuid);
    }

    public boolean hasMember(UUID uuid) { return members.contains(uuid); }

    public boolean isAlive(UUID uuid) { return alive.contains(uuid); }

    public void setDead(UUID uuid) { alive.remove(uuid); }

    public void setAlive(UUID uuid) {
        if (members.contains(uuid) && !alive.contains(uuid)) alive.add(uuid);
    }

    public List<UUID> getAliveMembers() { return Collections.unmodifiableList(alive); }

    public int getAliveCount() { return alive.size(); }

    public boolean isBedAlive() { return bedAlive; }

    public void destroyBed() { this.bedAlive = false; }

    public boolean isEliminated() { return !bedAlive && alive.isEmpty(); }

    public boolean hasAnyAliveOrBed() { return bedAlive || !alive.isEmpty(); }

    public Location getBedLocation() { return bedLocation; }
    public void setBedLocation(Location loc) { this.bedLocation = loc; }

    public Location getSpawnLocation() { return spawnLocation; }
    public void setSpawnLocation(Location loc) { this.spawnLocation = loc; }

    public TeamArea getArea() { return area; }
    public void setArea(TeamArea area) { this.area = area; }

    public void clear() {
        members.clear();
        alive.clear();
        bedAlive = true;
        bedLocation = null;
    }

    public String getDisplayName() { return color.coloredName(); }
}
