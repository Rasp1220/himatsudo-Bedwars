package com.hcbedwars.util;

import com.hcbedwars.special.SpecialItemType;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.serializer.legacy.LegacyComponentSerializer;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.inventory.ItemFlag;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.plugin.Plugin;

import java.util.Arrays;
import java.util.List;

public final class ItemBuilder {

    private static Plugin plugin;
    private static NamespacedKey SPECIAL_ITEM_KEY;

    public static void init(Plugin p) {
        plugin = p;
        SPECIAL_ITEM_KEY = new NamespacedKey(p, "special_item");
    }

    private final ItemStack item;
    private final ItemMeta meta;

    public ItemBuilder(Material material) {
        this.item = new ItemStack(material);
        this.meta = item.getItemMeta();
    }

    public ItemBuilder(Material material, int amount) {
        this.item = new ItemStack(material, amount);
        this.meta = item.getItemMeta();
    }

    public ItemBuilder name(String legacyName) {
        if (meta != null) {
            meta.displayName(LegacyComponentSerializer.legacyAmpersand().deserialize(legacyName)
                    .decoration(net.kyori.adventure.text.format.TextDecoration.ITALIC, false));
        }
        return this;
    }

    public ItemBuilder name(Component component) {
        if (meta != null) meta.displayName(component);
        return this;
    }

    public ItemBuilder lore(String... lines) {
        if (meta != null) {
            List<Component> lore = Arrays.stream(lines)
                    .<Component>map(l -> LegacyComponentSerializer.legacyAmpersand().deserialize(l)
                            .decoration(net.kyori.adventure.text.format.TextDecoration.ITALIC, false))
                    .toList();
            meta.lore(lore);
        }
        return this;
    }

    public ItemBuilder lore(List<Component> lore) {
        if (meta != null) meta.lore(lore);
        return this;
    }

    public ItemBuilder enchant(Enchantment enchantment, int level) {
        if (meta != null) meta.addEnchant(enchantment, level, true);
        return this;
    }

    public ItemBuilder flags(ItemFlag... flags) {
        if (meta != null) meta.addItemFlags(flags);
        return this;
    }

    public ItemBuilder hideAll() {
        if (meta != null) meta.addItemFlags(ItemFlag.values());
        return this;
    }

    public ItemBuilder specialType(SpecialItemType type) {
        if (meta != null) {
            meta.getPersistentDataContainer()
                    .set(SPECIAL_ITEM_KEY, PersistentDataType.STRING, type.name());
        }
        return this;
    }

    public ItemStack build() {
        if (meta != null) item.setItemMeta(meta);
        return item;
    }

    public static SpecialItemType getSpecialType(ItemStack item) {
        if (SPECIAL_ITEM_KEY == null || item == null) return null;
        ItemMeta meta = item.getItemMeta();
        if (meta == null) return null;
        String value = meta.getPersistentDataContainer().get(SPECIAL_ITEM_KEY, PersistentDataType.STRING);
        if (value == null) return null;
        return SpecialItemType.fromString(value);
    }

    public static ItemStack currencyDisplay(Material currency, int price) {
        String currencyName = switch (currency) {
            case IRON_INGOT -> "&fIron";
            case GOLD_INGOT -> "&6Gold";
            case DIAMOND -> "&bDiamond";
            case EMERALD -> "&aEmerald";
            default -> currency.name();
        };
        return new ItemBuilder(currency)
                .name(currencyName)
                .lore("&7Cost: &e" + price + " " + currencyName.replaceAll("&.", ""))
                .hideAll()
                .build();
    }
}
