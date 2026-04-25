package com.hcbedwars.shop;

import org.bukkit.Material;

public enum ShopCategory {
    QUICK_BUY("Quick Buy", Material.NETHER_STAR, 0),
    BLOCKS("Blocks", Material.TERRACOTTA, 1),
    MELEE("Melee", Material.IRON_SWORD, 2),
    ARMOR("Armor", Material.IRON_CHESTPLATE, 3),
    TOOLS("Tools", Material.IRON_PICKAXE, 4),
    RANGED("Ranged", Material.BOW, 5),
    POTIONS("Potions", Material.POTION, 6),
    UTILITY("Utility", Material.FIRE_CHARGE, 7);

    private final String displayName;
    private final Material icon;
    private final int slot;

    ShopCategory(String displayName, Material icon, int slot) {
        this.displayName = displayName;
        this.icon = icon;
        this.slot = slot;
    }

    public String getDisplayName() { return displayName; }
    public Material getIcon() { return icon; }
    public int getSlot() { return slot; }

    public static ShopCategory fromSlot(int slot) {
        for (ShopCategory c : values()) {
            if (c.slot == slot) return c;
        }
        return null;
    }
}
