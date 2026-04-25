package com.hcbedwars.generator;

import org.bukkit.Location;

public class Generator {

    private final GeneratorType type;
    private final Location location;
    private int tier;
    private int taskId = -1;

    public Generator(GeneratorType type, Location location) {
        this.type = type;
        this.location = location;
        this.tier = 1;
    }

    public GeneratorType getType() { return type; }
    public Location getLocation() { return location.clone(); }
    public int getTier() { return tier; }

    public void upgradeTier() {
        if (tier < 4) tier++;
    }

    public int getTaskId() { return taskId; }
    public void setTaskId(int taskId) { this.taskId = taskId; }

    public boolean isRunning() { return taskId != -1; }
}
