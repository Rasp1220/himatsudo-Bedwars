package com.hcbedwars.bed;

import com.hcbedwars.HCBedWars;
import com.hcbedwars.team.BedWarsTeam;
import com.hcbedwars.team.TeamColor;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.block.data.type.Bed;
import org.bukkit.configuration.file.YamlConfiguration;

import java.io.File;
import java.io.IOException;
import java.util.EnumMap;
import java.util.Map;
import java.util.Objects;

public class BedManager {

    private final HCBedWars plugin;
    private final Map<TeamColor, Location> bedLocations = new EnumMap<>(TeamColor.class);

    public BedManager(HCBedWars plugin) {
        this.plugin = plugin;
        loadBeds();
    }

    public void registerBed(TeamColor color, Location location) {
        bedLocations.put(color, location.clone());
        BedWarsTeam team = plugin.getTeamManager().getTeam(color);
        if (team != null) team.setBedLocation(location.clone());
        saveBeds();
    }

    public Location getBedLocation(TeamColor color) {
        return bedLocations.getOrDefault(color, null);
    }

    public TeamColor getTeamForBed(Block block) {
        for (Map.Entry<TeamColor, Location> entry : bedLocations.entrySet()) {
            Location loc = entry.getValue();
            if (isSameBedBlock(loc, block.getLocation())) {
                return entry.getKey();
            }
        }
        return null;
    }

    private boolean isSameBedBlock(Location registered, Location broken) {
        if (!Objects.equals(registered.getWorld(), broken.getWorld())) return false;
        Block regBlock = registered.getBlock();
        Block brokenBlock = broken.getBlock();

        if (regBlock.equals(brokenBlock)) return true;

        if (!(regBlock.getBlockData() instanceof Bed regBed)) return false;
        if (!(brokenBlock.getBlockData() instanceof Bed brokenBed)) return false;

        Block regOther = getOtherBedBlock(regBlock);
        return regOther != null && regOther.equals(brokenBlock);
    }

    private Block getOtherBedBlock(Block bed) {
        if (!(bed.getBlockData() instanceof Bed bedData)) return null;
        Bed.Part part = bedData.getPart();
        org.bukkit.block.BlockFace facing = bedData.getFacing();

        if (part == Bed.Part.FOOT) {
            return bed.getRelative(facing);
        } else {
            return bed.getRelative(facing.getOppositeFace());
        }
    }

    public void removeBed(TeamColor color) {
        bedLocations.remove(color);
        saveBeds();
    }

    public boolean isBedBlock(Block block) {
        Material mat = block.getType();
        return mat.name().endsWith("_BED");
    }

    private void loadBeds() {
        File file = new File(plugin.getDataFolder(), "beds.yml");
        if (!file.exists()) return;
        YamlConfiguration cfg = YamlConfiguration.loadConfiguration(file);
        for (TeamColor color : TeamColor.values()) {
            if (cfg.contains(color.name())) {
                Location loc = (Location) cfg.get(color.name());
                if (loc != null) bedLocations.put(color, loc);
            }
        }
        for (Map.Entry<TeamColor, Location> entry : bedLocations.entrySet()) {
            BedWarsTeam team = plugin.getTeamManager().getTeam(entry.getKey());
            if (team != null) team.setBedLocation(entry.getValue());
        }
    }

    private void saveBeds() {
        File file = new File(plugin.getDataFolder(), "beds.yml");
        YamlConfiguration cfg = new YamlConfiguration();
        for (Map.Entry<TeamColor, Location> entry : bedLocations.entrySet()) {
            cfg.set(entry.getKey().name(), entry.getValue());
        }
        try {
            cfg.save(file);
        } catch (IOException e) {
            plugin.getLogger().severe("Failed to save beds.yml: " + e.getMessage());
        }
    }
}
