package com.hcbedwars.util;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.serializer.legacy.LegacyComponentSerializer;
import org.bukkit.Bukkit;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.entity.Player;

public final class Messages {

    private static FileConfiguration config;
    private static final String PREFIX = "&8[&6BedWars&8] &r";

    public static void init(FileConfiguration cfg) {
        config = cfg;
    }

    public static Component get(String key, Object... placeholders) {
        String raw = config.getString("messages." + key, "&cMissing message: " + key);
        raw = PREFIX + raw;
        for (int i = 0; i + 1 < placeholders.length; i += 2) {
            raw = raw.replace("{" + placeholders[i] + "}", String.valueOf(placeholders[i + 1]));
        }
        return LegacyComponentSerializer.legacyAmpersand().deserialize(raw);
    }

    public static Component raw(String key, Object... placeholders) {
        String raw = config.getString("messages." + key, "&cMissing message: " + key);
        for (int i = 0; i + 1 < placeholders.length; i += 2) {
            raw = raw.replace("{" + placeholders[i] + "}", String.valueOf(placeholders[i + 1]));
        }
        return LegacyComponentSerializer.legacyAmpersand().deserialize(raw);
    }

    public static void send(Player player, String key, Object... placeholders) {
        player.sendMessage(get(key, placeholders));
    }

    public static void broadcast(String key, Object... placeholders) {
        Component msg = get(key, placeholders);
        Bukkit.getServer().sendMessage(msg);
    }

    public static Component color(String s) {
        return LegacyComponentSerializer.legacyAmpersand().deserialize(s);
    }
}
