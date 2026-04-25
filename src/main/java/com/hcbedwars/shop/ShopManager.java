package com.hcbedwars.shop;

import com.hcbedwars.HCBedWars;
import com.hcbedwars.player.BedWarsPlayer;
import com.hcbedwars.special.SpecialItemType;
import com.hcbedwars.util.ItemBuilder;
import com.hcbedwars.util.Messages;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.serializer.legacy.LegacyComponentSerializer;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.PotionMeta;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

public class ShopManager {

    private static final int ROWS = 6;
    private static final int SIZE = ROWS * 9;
    private static final int CATEGORY_ROW_START = 0;
    private static final int ITEM_ROW_START = 18;

    private final HCBedWars plugin;
    private final Map<ShopCategory, List<ShopItem>> itemsByCategory = new EnumMap<>(ShopCategory.class);
    private final List<ShopItem> allItems = new ArrayList<>();

    public ShopManager(HCBedWars plugin) {
        this.plugin = plugin;
        loadShopItems();
    }

    private void loadShopItems() {
        for (ShopCategory cat : ShopCategory.values()) {
            itemsByCategory.put(cat, new ArrayList<>());
        }
        loadCategory(ShopCategory.BLOCKS, "shop.blocks");
        loadCategory(ShopCategory.MELEE, "shop.melee");
        loadCategory(ShopCategory.ARMOR, "shop.armor");
        loadCategory(ShopCategory.TOOLS, "shop.tools");
        loadCategory(ShopCategory.RANGED, "shop.ranged");
        loadCategory(ShopCategory.POTIONS, "shop.potions");
        loadCategory(ShopCategory.UTILITY, "shop.utility");

        int idx = 0;
        for (ShopItem item : allItems) item.setGlobalIndex(idx++);
    }

    private void loadCategory(ShopCategory category, String configPath) {
        List<?> list = plugin.getConfig().getList(configPath);
        if (list == null) return;
        for (Object obj : list) {
            if (!(obj instanceof Map<?, ?> map)) continue;
            try {
                String name = (String) map.get("name");
                String matName = (String) map.get("material");
                int amount = map.containsKey("amount") ? ((Number) map.get("amount")).intValue() : 1;
                int price = ((Number) map.get("price")).intValue();
                String currName = (String) map.get("currency");
                String specialStr = map.containsKey("special") ? (String) map.get("special") : null;

                Material mat = Material.getMaterial(matName);
                Material currency = Material.getMaterial(currName);
                if (mat == null || currency == null) continue;

                SpecialItemType special = specialStr != null ? SpecialItemType.fromString(specialStr) : null;
                ShopItem item = new ShopItem(name, mat, amount, price, currency, category, special);
                itemsByCategory.get(category).add(item);
                allItems.add(item);
            } catch (Exception e) {
                plugin.getLogger().warning("Failed to load shop item in " + configPath + ": " + e.getMessage());
            }
        }
    }

    public void openShop(Player player, ShopCategory category) {
        String title = plugin.getConfig().getString("shop.title", "&8Shop");
        Inventory inv = Bukkit.createInventory(null, SIZE,
                LegacyComponentSerializer.legacyAmpersand().deserialize(title));

        fillCategoryBar(inv, category);
        fillItems(inv, player, category);
        fillBorder(inv);

        player.openInventory(inv);
    }

    public void openQuickBuy(Player player) {
        String title = plugin.getConfig().getString("shop.quickbuy-title", "&8Quick Buy");
        Inventory inv = Bukkit.createInventory(null, SIZE,
                LegacyComponentSerializer.legacyAmpersand().deserialize(title));

        fillCategoryBar(inv, ShopCategory.QUICK_BUY);

        BedWarsPlayer bwPlayer = plugin.getPlayerManager().getOrCreate(player);
        List<Integer> quickBuy = bwPlayer.getQuickBuySlots();

        for (int i = 0; i < 9 && i < quickBuy.size(); i++) {
            int itemIdx = quickBuy.get(i);
            if (itemIdx >= 0 && itemIdx < allItems.size()) {
                ShopItem shopItem = allItems.get(itemIdx);
                inv.setItem(ITEM_ROW_START + i, buildShopItemStack(shopItem));
            } else {
                inv.setItem(ITEM_ROW_START + i, buildEmptyQuickBuySlot());
            }
        }

        fillBorder(inv);
        player.openInventory(inv);
    }

    private void fillCategoryBar(Inventory inv, ShopCategory active) {
        for (ShopCategory cat : ShopCategory.values()) {
            boolean isActive = cat == active;
            String name = (isActive ? "§e§l" : "§7") + cat.getDisplayName();
            ItemStack icon = new ItemBuilder(cat.getIcon())
                    .name(name)
                    .hideAll()
                    .build();
            inv.setItem(cat.getSlot(), icon);
        }
    }

    private void fillItems(Inventory inv, Player player, ShopCategory category) {
        List<ShopItem> items = itemsByCategory.getOrDefault(category, List.of());
        for (int i = 0; i < items.size() && i < 36; i++) {
            inv.setItem(ITEM_ROW_START + i, buildShopItemStack(items.get(i)));
        }
    }

    private ItemStack buildShopItemStack(ShopItem shopItem) {
        String currencyColor = switch (shopItem.getCurrency()) {
            case IRON_INGOT -> "§f";
            case GOLD_INGOT -> "§6";
            case DIAMOND -> "§b";
            case EMERALD -> "§a";
            default -> "§7";
        };

        return new ItemBuilder(shopItem.getMaterial(), shopItem.getAmount())
                .name(shopItem.getDisplayName())
                .lore(
                        "§7Cost: " + currencyColor + shopItem.getPrice() + " " + shopItem.getCurrencyName(),
                        "",
                        "§eClick to purchase"
                )
                .hideAll()
                .build();
    }

    private ItemStack buildEmptyQuickBuySlot() {
        return new ItemBuilder(Material.LIGHT_GRAY_STAINED_GLASS_PANE)
                .name("§7Empty Quick Buy Slot")
                .lore("§7Click an item in the shop", "§7to add it here")
                .build();
    }

    private void fillBorder(Inventory inv) {
        ItemStack border = new ItemBuilder(Material.BLACK_STAINED_GLASS_PANE)
                .name("§r")
                .build();
        for (int i = 9; i < 18; i++) {
            if (inv.getItem(i) == null) inv.setItem(i, border);
        }
    }

    public boolean handlePurchase(Player player, Inventory inv, int slot) {
        if (slot < ITEM_ROW_START) {
            ShopCategory cat = ShopCategory.fromSlot(slot);
            if (cat == null) return false;
            if (cat == ShopCategory.QUICK_BUY) {
                openQuickBuy(player);
            } else {
                openShop(player, cat);
            }
            return true;
        }

        ItemStack clicked = inv.getItem(slot);
        if (clicked == null || clicked.getType() == Material.AIR) return false;
        if (clicked.getType() == Material.BLACK_STAINED_GLASS_PANE) return false;
        if (clicked.getType() == Material.LIGHT_GRAY_STAINED_GLASS_PANE) return false;

        ShopItem shopItem = findShopItem(clicked);
        if (shopItem == null) return false;

        return processPurchase(player, shopItem);
    }

    public boolean processPurchase(Player player, ShopItem shopItem) {
        int priceTotal = shopItem.getPrice();
        Material currency = shopItem.getCurrency();

        int playerHas = countCurrency(player, currency);
        if (playerHas < priceTotal) {
            player.sendMessage(Messages.color("&cNot enough " + shopItem.getCurrencyName() + "!"));
            return false;
        }

        removeCurrency(player, currency, priceTotal);

        ItemStack item = buildPurchasedItem(shopItem);
        player.getInventory().addItem(item);
        player.sendMessage(Messages.color("&aPurchased: " + shopItem.getDisplayName()));
        return true;
    }

    private ItemStack buildPurchasedItem(ShopItem shopItem) {
        ItemBuilder builder = new ItemBuilder(shopItem.getMaterial(), shopItem.getAmount())
                .name(shopItem.getDisplayName())
                .hideAll();

        if (shopItem.isSpecial()) {
            builder.specialType(shopItem.getSpecialType());
        }

        applyPotionEffects(builder, shopItem);

        return builder.build();
    }

    private void applyPotionEffects(ItemBuilder builder, ShopItem shopItem) {
        if (shopItem.getMaterial() != Material.POTION) return;
        ItemStack temp = builder.build();
        if (!(temp.getItemMeta() instanceof PotionMeta potionMeta)) return;

        String name = shopItem.getDisplayName().toLowerCase();
        if (name.contains("speed ii")) {
            potionMeta.addCustomEffect(new PotionEffect(PotionEffectType.SPEED, 6000, 1), true);
        } else if (name.contains("speed")) {
            potionMeta.addCustomEffect(new PotionEffect(PotionEffectType.SPEED, 6000, 0), true);
        } else if (name.contains("jump")) {
            potionMeta.addCustomEffect(new PotionEffect(PotionEffectType.JUMP_BOOST, 6000, 4), true);
        } else if (name.contains("invis")) {
            potionMeta.addCustomEffect(new PotionEffect(PotionEffectType.INVISIBILITY, 3600, 0), true);
        }
        temp.setItemMeta(potionMeta);
    }

    private ShopItem findShopItem(ItemStack clicked) {
        for (ShopItem item : allItems) {
            if (item.getMaterial() == clicked.getType()) {
                Component displayName = clicked.getItemMeta() != null ? clicked.getItemMeta().displayName() : null;
                if (displayName != null) {
                    String plain = LegacyComponentSerializer.legacySection().serialize(displayName);
                    if (plain.contains(stripColor(item.getDisplayName()))) return item;
                }
            }
        }
        return null;
    }

    private String stripColor(String s) {
        return s.replaceAll("&[0-9a-fA-Fk-oK-OrR]", "");
    }

    private int countCurrency(Player player, Material currency) {
        int count = 0;
        for (ItemStack item : player.getInventory().getContents()) {
            if (item != null && item.getType() == currency) count += item.getAmount();
        }
        return count;
    }

    private void removeCurrency(Player player, Material currency, int amount) {
        int remaining = amount;
        ItemStack[] contents = player.getInventory().getContents();
        for (int i = 0; i < contents.length && remaining > 0; i++) {
            ItemStack item = contents[i];
            if (item == null || item.getType() != currency) continue;
            if (item.getAmount() <= remaining) {
                remaining -= item.getAmount();
                contents[i] = null;
            } else {
                item.setAmount(item.getAmount() - remaining);
                remaining = 0;
            }
        }
        player.getInventory().setContents(contents);
    }

    public List<ShopItem> getAllItems() { return allItems; }
}
