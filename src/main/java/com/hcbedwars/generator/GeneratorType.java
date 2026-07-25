package com.hcbedwars.generator;

import org.bukkit.Material;

public enum GeneratorType {
    IRON(Material.IRON_INGOT, "Iron", "iron"),
    GOLD(Material.GOLD_INGOT, "Gold", "gold"),
    DIAMOND(Material.DIAMOND, "Diamond", "diamond"),
    EMERALD(Material.EMERALD, "Emerald", "emerald"),
    TEAM(null, "Team Island", "iron");

    private final Material material;
    private final String displayName;
    private final String configKey;

    GeneratorType(Material material, String displayName, String configKey) {
        this.material = material;
        this.displayName = displayName;
        this.configKey = configKey;
    }

    public Material getMaterial() { return material; }
    public String getDisplayName() { return displayName; }
    public String getConfigKey() { return configKey; }

    public boolean isCompound() { return this == TEAM; }

    public static GeneratorType fromString(String s) {
        for (GeneratorType t : values()) {
            if (t.name().equalsIgnoreCase(s) || t.displayName.equalsIgnoreCase(s)) return t;
        }
        return null;
    }
}
