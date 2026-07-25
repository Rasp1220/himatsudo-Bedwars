package com.hcbedwars.upgrade;

import org.bukkit.Material;

public class TeamUpgrade {

    private final String id;
    private final String displayName;
    private final String description;
    private final int price;
    private final Material currency;
    private final int maxLevel;
    private int currentLevel;

    public TeamUpgrade(String id, String displayName, String description,
                       int price, Material currency, int maxLevel) {
        this.id = id;
        this.displayName = displayName;
        this.description = description;
        this.price = price;
        this.currency = currency;
        this.maxLevel = maxLevel;
        this.currentLevel = 0;
    }

    public String getId() { return id; }
    public String getDisplayName() { return displayName; }
    public String getDescription() { return description; }
    public int getPrice() { return price; }
    public Material getCurrency() { return currency; }
    public int getMaxLevel() { return maxLevel; }
    public int getCurrentLevel() { return currentLevel; }

    public boolean isMaxed() { return currentLevel >= maxLevel; }

    public boolean upgrade() {
        if (isMaxed()) return false;
        currentLevel++;
        return true;
    }

    public void reset() { currentLevel = 0; }
}
