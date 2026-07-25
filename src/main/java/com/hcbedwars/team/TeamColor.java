package com.hcbedwars.team;

import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.ChatColor;
import org.bukkit.DyeColor;
import org.bukkit.Material;

import java.util.EnumSet;
import java.util.Set;

public enum TeamColor {
    RED("Red", ChatColor.RED, NamedTextColor.RED, DyeColor.RED, Material.RED_BED, Material.RED_WOOL),
    BLUE("Blue", ChatColor.BLUE, NamedTextColor.BLUE, DyeColor.BLUE, Material.BLUE_BED, Material.BLUE_WOOL),
    GREEN("Green", ChatColor.GREEN, NamedTextColor.GREEN, DyeColor.GREEN, Material.GREEN_BED, Material.GREEN_WOOL),
    YELLOW("Yellow", ChatColor.YELLOW, NamedTextColor.YELLOW, DyeColor.YELLOW, Material.YELLOW_BED, Material.YELLOW_WOOL);

    private final String displayName;
    private final ChatColor chatColor;
    private final NamedTextColor textColor;
    private final DyeColor dyeColor;
    private final Material bedMaterial;
    private final Material woolMaterial;

    TeamColor(String displayName, ChatColor chatColor, NamedTextColor textColor,
              DyeColor dyeColor, Material bedMaterial, Material woolMaterial) {
        this.displayName = displayName;
        this.chatColor = chatColor;
        this.textColor = textColor;
        this.dyeColor = dyeColor;
        this.bedMaterial = bedMaterial;
        this.woolMaterial = woolMaterial;
    }

    public String getDisplayName() { return displayName; }
    public ChatColor getChatColor() { return chatColor; }
    public NamedTextColor getTextColor() { return textColor; }
    public DyeColor getDyeColor() { return dyeColor; }
    public Material getBedMaterial() { return bedMaterial; }
    public Material getWoolMaterial() { return woolMaterial; }

    public String coloredName() { return chatColor + displayName; }

    public static Set<TeamColor> forTeamCount(int count) {
        return switch (count) {
            case 2 -> EnumSet.of(RED, BLUE);
            case 3 -> EnumSet.of(RED, BLUE, GREEN);
            default -> EnumSet.allOf(TeamColor.class);
        };
    }

    public static TeamColor fromString(String s) {
        for (TeamColor c : values()) {
            if (c.name().equalsIgnoreCase(s) || c.displayName.equalsIgnoreCase(s)) return c;
        }
        return null;
    }
}
