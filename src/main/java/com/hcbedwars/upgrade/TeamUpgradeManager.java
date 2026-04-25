package com.hcbedwars.upgrade;

import com.hcbedwars.HCBedWars;
import com.hcbedwars.team.BedWarsTeam;
import com.hcbedwars.team.TeamColor;
import com.hcbedwars.util.ItemBuilder;
import com.hcbedwars.util.Messages;
import net.kyori.adventure.text.serializer.legacy.LegacyComponentSerializer;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

public class TeamUpgradeManager {

    private static final int SIZE = 54;

    private final HCBedWars plugin;
    private final Map<TeamColor, Map<String, TeamUpgrade>> teamUpgrades = new EnumMap<>(TeamColor.class);
    private final List<TeamUpgrade> upgradeTemplates = new ArrayList<>();

    public TeamUpgradeManager(HCBedWars plugin) {
        this.plugin = plugin;
        loadTemplates();
        for (TeamColor color : TeamColor.values()) {
            teamUpgrades.put(color, new LinkedHashMap<>());
        }
    }

    private void loadTemplates() {
        ConfigurationSection sec = plugin.getConfig().getConfigurationSection("upgrades");
        if (sec == null) return;
        for (String key : sec.getKeys(false)) {
            ConfigurationSection upgSec = sec.getConfigurationSection(key);
            if (upgSec == null) continue;
            String name = upgSec.getString("name", key);
            String desc = upgSec.getString("description", "");
            int price = upgSec.getInt("price", 2);
            String currStr = upgSec.getString("currency", "DIAMOND");
            int levels = upgSec.getInt("levels", 1);
            Material currency = Material.getMaterial(currStr);
            if (currency == null) currency = Material.DIAMOND;
            upgradeTemplates.add(new TeamUpgrade(key, name, desc, price, currency, levels));
        }
    }

    private Map<String, TeamUpgrade> getUpgradesFor(TeamColor color) {
        Map<String, TeamUpgrade> upgrades = teamUpgrades.computeIfAbsent(color, c -> new LinkedHashMap<>());
        if (upgrades.isEmpty()) {
            for (TeamUpgrade template : upgradeTemplates) {
                upgrades.put(template.getId(),
                        new TeamUpgrade(template.getId(), template.getDisplayName(), template.getDescription(),
                                template.getPrice(), template.getCurrency(), template.getMaxLevel()));
            }
        }
        return upgrades;
    }

    public void openUpgradeShop(Player player) {
        BedWarsTeam team = plugin.getTeamManager().getTeamOf(player);
        if (team == null) {
            Messages.send(player, "not-in-game");
            return;
        }

        String title = plugin.getConfig().getString("shop.upgrade-title", "&8Team Upgrades");
        Inventory inv = Bukkit.createInventory(null, SIZE,
                LegacyComponentSerializer.legacyAmpersand().deserialize(title));

        Map<String, TeamUpgrade> upgrades = getUpgradesFor(team.getColor());
        int slot = 10;
        for (TeamUpgrade upgrade : upgrades.values()) {
            inv.setItem(slot, buildUpgradeItem(upgrade));
            slot++;
            if ((slot % 9) == 8) slot += 2;
        }

        fillBorder(inv);
        player.openInventory(inv);
    }

    private ItemStack buildUpgradeItem(TeamUpgrade upgrade) {
        String currencyColor = switch (upgrade.getCurrency()) {
            case IRON_INGOT -> "§f";
            case GOLD_INGOT -> "§6";
            case DIAMOND -> "§b";
            case EMERALD -> "§a";
            default -> "§7";
        };

        String currencyName = switch (upgrade.getCurrency()) {
            case IRON_INGOT -> "Iron";
            case GOLD_INGOT -> "Gold";
            case DIAMOND -> "Diamond";
            case EMERALD -> "Emerald";
            default -> upgrade.getCurrency().name();
        };

        String levelStr = upgrade.getMaxLevel() > 1
                ? " §7(Level " + upgrade.getCurrentLevel() + "/" + upgrade.getMaxLevel() + ")"
                : (upgrade.getCurrentLevel() > 0 ? " §a✓" : "");

        Material icon = upgrade.isMaxed() ? Material.LIME_DYE : upgrade.getCurrency();
        String statusColor = upgrade.isMaxed() ? "§a" : "§e";

        return new ItemBuilder(icon)
                .name(upgrade.getDisplayName() + levelStr)
                .lore(
                        "§7" + upgrade.getDescription(),
                        "",
                        upgrade.isMaxed()
                                ? "§aMAXED OUT"
                                : "§7Cost: " + currencyColor + upgrade.getPrice() + " " + currencyName,
                        "",
                        upgrade.isMaxed() ? "" : "§eClick to purchase"
                )
                .hideAll()
                .build();
    }

    public boolean handleUpgradePurchase(Player player, Inventory inv, int slot) {
        ItemStack clicked = inv.getItem(slot);
        if (clicked == null || clicked.getType() == Material.AIR) return false;
        if (clicked.getType() == Material.BLACK_STAINED_GLASS_PANE) return false;

        BedWarsTeam team = plugin.getTeamManager().getTeamOf(player);
        if (team == null) return false;

        Map<String, TeamUpgrade> upgrades = getUpgradesFor(team.getColor());

        int idx = 0;
        for (TeamUpgrade upgrade : upgrades.values()) {
            int expectedSlot = 10 + idx;
            int colOffset = (idx / 7) * 2;
            expectedSlot += colOffset;
            if (expectedSlot == slot) {
                return processPurchase(player, team, upgrade, inv);
            }
            idx++;
        }
        return false;
    }

    private boolean processPurchase(Player player, BedWarsTeam team, TeamUpgrade upgrade, Inventory inv) {
        if (upgrade.isMaxed()) {
            player.sendMessage(Messages.color("&cThis upgrade is already maxed!"));
            return false;
        }

        int price = upgrade.getPrice();
        Material currency = upgrade.getCurrency();
        int playerHas = countCurrency(player, currency);

        if (playerHas < price) {
            player.sendMessage(Messages.color("&cNot enough resources!"));
            return false;
        }

        removeCurrency(player, currency, price);
        upgrade.upgrade();
        applyUpgradeEffect(team, upgrade);

        String currencyName = switch (currency) {
            case IRON_INGOT -> "Iron";
            case GOLD_INGOT -> "Gold";
            case DIAMOND -> "Diamond";
            case EMERALD -> "Emerald";
            default -> currency.name();
        };

        player.sendMessage(Messages.color("&aPurchased: " + upgrade.getDisplayName() + "!"));

        for (UUID memberId : team.getMembers()) {
            Player member = Bukkit.getPlayer(memberId);
            if (member != null && !member.equals(player)) {
                member.sendMessage(Messages.color("&6" + player.getName() + " &apurchased &6"
                        + upgrade.getDisplayName() + "§a!"));
            }
        }

        openUpgradeShop(player);
        return true;
    }

    private void applyUpgradeEffect(BedWarsTeam team, TeamUpgrade upgrade) {
        switch (upgrade.getId()) {
            case "sharpened-swords" -> applySharpness(team);
            case "reinforced-armor" -> applyProtection(team, upgrade.getCurrentLevel());
            case "maniac-miner" -> applyHaste(team, upgrade.getCurrentLevel());
            case "forge" -> applyForge(team, upgrade.getCurrentLevel());
            case "healing-pool" -> applyHealingPool(team);
        }
    }

    private void applySharpness(BedWarsTeam team) {
        for (UUID memberId : team.getMembers()) {
            Player member = Bukkit.getPlayer(memberId);
            if (member == null) continue;
            for (ItemStack item : member.getInventory().getContents()) {
                if (item == null) continue;
                String name = item.getType().name();
                if (name.endsWith("_SWORD") || name.endsWith("_AXE")) {
                    item.addUnsafeEnchantment(org.bukkit.enchantments.Enchantment.SHARPNESS, 1);
                }
            }
        }
    }

    private void applyProtection(BedWarsTeam team, int level) {
        for (UUID memberId : team.getMembers()) {
            Player member = Bukkit.getPlayer(memberId);
            if (member == null) continue;
            for (ItemStack item : member.getInventory().getArmorContents()) {
                if (item != null && !item.getType().name().equals("AIR")) {
                    item.addUnsafeEnchantment(org.bukkit.enchantments.Enchantment.PROTECTION, level);
                }
            }
        }
    }

    private void applyHaste(BedWarsTeam team, int level) {
        for (UUID memberId : team.getMembers()) {
            Player member = Bukkit.getPlayer(memberId);
            if (member == null) continue;
            member.addPotionEffect(new org.bukkit.potion.PotionEffect(
                    org.bukkit.potion.PotionEffectType.HASTE, Integer.MAX_VALUE, level - 1));
        }
    }

    private void applyForge(BedWarsTeam team, int level) {
        // Upgrade generators for team's island - reduce interval
        // This is handled in GeneratorManager if generators are linked to teams
    }

    private void applyHealingPool(BedWarsTeam team) {
        for (UUID memberId : team.getMembers()) {
            Player member = Bukkit.getPlayer(memberId);
            if (member == null) continue;
            member.addPotionEffect(new org.bukkit.potion.PotionEffect(
                    org.bukkit.potion.PotionEffectType.REGENERATION, Integer.MAX_VALUE, 0));
        }
    }

    private void fillBorder(Inventory inv) {
        ItemStack border = new ItemBuilder(Material.BLACK_STAINED_GLASS_PANE).name("§r").build();
        for (int i = 0; i < inv.getSize(); i++) {
            if (inv.getItem(i) == null) inv.setItem(i, border);
        }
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

    public void resetTeam(TeamColor color) {
        Map<String, TeamUpgrade> upgrades = teamUpgrades.get(color);
        if (upgrades != null) upgrades.values().forEach(TeamUpgrade::reset);
    }

    public TeamUpgrade getUpgrade(TeamColor color, String id) {
        return getUpgradesFor(color).get(id);
    }
}
