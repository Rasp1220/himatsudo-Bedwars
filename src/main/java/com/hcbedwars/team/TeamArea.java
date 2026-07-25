package com.hcbedwars.team;

import org.bukkit.Location;
import org.bukkit.World;

public class TeamArea {

    private final TeamColor color;
    private Location pos1;
    private Location pos2;

    public TeamArea(TeamColor color) {
        this.color = color;
    }

    public TeamColor getColor() { return color; }
    public Location getPos1() { return pos1; }
    public Location getPos2() { return pos2; }

    public void setPos1(Location pos1) { this.pos1 = pos1; }
    public void setPos2(Location pos2) { this.pos2 = pos2; }

    public boolean isComplete() { return pos1 != null && pos2 != null; }

    public boolean contains(Location loc) {
        if (!isComplete()) return false;
        World w = pos1.getWorld();
        if (w == null || !w.equals(loc.getWorld())) return false;

        double minX = Math.min(pos1.getX(), pos2.getX());
        double maxX = Math.max(pos1.getX(), pos2.getX());
        double minY = Math.min(pos1.getY(), pos2.getY());
        double maxY = Math.max(pos1.getY(), pos2.getY());
        double minZ = Math.min(pos1.getZ(), pos2.getZ());
        double maxZ = Math.max(pos1.getZ(), pos2.getZ());

        double x = loc.getX();
        double y = loc.getY();
        double z = loc.getZ();

        return x >= minX && x <= maxX
                && y >= minY && y <= maxY
                && z >= minZ && z <= maxZ;
    }
}
