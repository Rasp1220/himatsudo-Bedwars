package com.hcbedwars.generator;

import org.bukkit.Location;

public class Generator {

    private final GeneratorType type;
    private final Location location;
    private String teamName;
    private int tier;
    private int ironTaskId = -1;
    private int goldTaskId = -1;

    public Generator(GeneratorType type, Location location) {
        this.type = type;
        this.location = location.clone();
        this.tier = 1;
    }

    public Generator(GeneratorType type, Location location, String teamName) {
        this(type, location);
        this.teamName = teamName;
    }

    public GeneratorType getType() { return type; }
    public Location getLocation() { return location.clone(); }

    public String getTeamName() { return teamName; }
    public void setTeamName(String teamName) { this.teamName = teamName; }
    public boolean hasTeam() { return teamName != null && !teamName.isEmpty(); }

    public int getTier() { return tier; }
    public void upgradeTier() { if (tier < 4) tier++; }

    public int getIronTaskId() { return ironTaskId; }
    public void setIronTaskId(int id) { this.ironTaskId = id; }

    public int getGoldTaskId() { return goldTaskId; }
    public void setGoldTaskId(int id) { this.goldTaskId = id; }

    public boolean isRunning() { return ironTaskId != -1 || goldTaskId != -1; }

    public String getDisplayLabel() {
        String label = type.getDisplayName();
        if (teamName != null && !teamName.isEmpty()) label += " [" + teamName + "]";
        return label;
    }
}
