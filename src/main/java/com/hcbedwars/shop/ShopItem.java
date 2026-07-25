package com.hcbedwars.shop;

import com.hcbedwars.special.SpecialItemType;
import org.bukkit.Material;

public class ShopItem {

    private final String displayName;
    private final Material material;
    private final int amount;
    private final int price;
    private final Material currency;
    private final ShopCategory category;
    private final SpecialItemType specialType;
    private int globalIndex;

    public ShopItem(String displayName, Material material, int amount, int price,
                    Material currency, ShopCategory category, SpecialItemType specialType) {
        this.displayName = displayName;
        this.material = material;
        this.amount = amount;
        this.price = price;
        this.currency = currency;
        this.category = category;
        this.specialType = specialType;
    }

    public ShopItem(String displayName, Material material, int amount, int price,
                    Material currency, ShopCategory category) {
        this(displayName, material, amount, price, currency, category, null);
    }

    public String getDisplayName() { return displayName; }
    public Material getMaterial() { return material; }
    public int getAmount() { return amount; }
    public int getPrice() { return price; }
    public Material getCurrency() { return currency; }
    public ShopCategory getCategory() { return category; }
    public SpecialItemType getSpecialType() { return specialType; }
    public boolean isSpecial() { return specialType != null; }

    public int getGlobalIndex() { return globalIndex; }
    public void setGlobalIndex(int globalIndex) { this.globalIndex = globalIndex; }

    public String getCurrencyName() {
        return switch (currency) {
            case IRON_INGOT -> "Iron";
            case GOLD_INGOT -> "Gold";
            case DIAMOND -> "Diamond";
            case EMERALD -> "Emerald";
            default -> currency.name();
        };
    }
}
