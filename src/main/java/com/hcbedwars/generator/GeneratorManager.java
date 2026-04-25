package com.hcbedwars.generator;

import com.hcbedwars.HCBedWars;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.entity.Item;
import org.bukkit.inventory.ItemStack;
import org.bukkit.scheduler.BukkitRunnable;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class GeneratorManager {

    private final HCBedWars plugin;
    private final List<Generator> generators = new ArrayList<>();

    public GeneratorManager(HCBedWars plugin) {
        this.plugin = plugin;
        loadGenerators();
    }

    public Generator createGenerator(GeneratorType type, Location location, String teamName) {
        Generator gen = new Generator(type, location, teamName);
        generators.add(gen);
        saveGenerators();
        return gen;
    }

    public Generator createGenerator(GeneratorType type, Location location) {
        return createGenerator(type, location, null);
    }

    public boolean setTeamName(Location location, String teamName) {
        Generator gen = findNearest(location, 3.0);
        if (gen == null) return false;
        gen.setTeamName(teamName);
        saveGenerators();
        return true;
    }

    public boolean deleteNearest(Location location) {
        Generator gen = findNearest(location, 3.0);
        if (gen == null) return false;
        stopGenerator(gen);
        generators.remove(gen);
        saveGenerators();
        return true;
    }

    public boolean upgradeGenerator(Location location) {
        Generator gen = findNearest(location, 3.0);
        if (gen == null) return false;
        if (gen.getTier() >= 4) return false;
        gen.upgradeTier();
        if (gen.isRunning()) {
            stopGenerator(gen);
        }
        if (plugin.getGameManager().isRunning()) {
            scheduleGenerator(gen);
        }
        saveGenerators();
        return true;
    }

    public Generator findNearest(Location loc, double radius) {
        Generator nearest = null;
        double nearestDist = radius * radius;
        for (Generator gen : generators) {
            if (!isSameWorld(gen.getLocation(), loc)) continue;
            double dist = gen.getLocation().distanceSquared(loc);
            if (dist <= nearestDist) {
                nearest = gen;
                nearestDist = dist;
            }
        }
        return nearest;
    }

    private boolean isSameWorld(Location a, Location b) {
        return a.getWorld() != null && a.getWorld().equals(b.getWorld());
    }

    public void startAll() {
        for (Generator gen : generators) {
            if (!gen.isRunning()) scheduleGenerator(gen);
        }
    }

    public void stopAll() {
        for (Generator gen : generators) stopGenerator(gen);
    }

    private void stopGenerator(Generator gen) {
        if (gen.getIronTaskId() != -1) {
            plugin.getServer().getScheduler().cancelTask(gen.getIronTaskId());
            gen.setIronTaskId(-1);
        }
        if (gen.getGoldTaskId() != -1) {
            plugin.getServer().getScheduler().cancelTask(gen.getGoldTaskId());
            gen.setGoldTaskId(-1);
        }
    }

    private void scheduleGenerator(Generator gen) {
        if (gen.getType().isCompound()) {
            scheduleTask(gen, Material.IRON_INGOT, "iron", true);
            scheduleTask(gen, Material.GOLD_INGOT, "gold", false);
        } else {
            scheduleTask(gen, gen.getType().getMaterial(), gen.getType().getConfigKey(), true);
        }
    }

    private void scheduleTask(Generator gen, Material material, String configKey, boolean isIron) {
        long interval = getIntervalTicks(configKey, gen.getTier());
        BukkitRunnable task = new BukkitRunnable() {
            @Override
            public void run() {
                Location loc = gen.getLocation();
                if (loc.getWorld() == null) return;
                Item dropped = loc.getWorld().dropItem(
                        loc.clone().add(0.5, 0.5, 0.5), new ItemStack(material));
                dropped.setPickupDelay(0);
            }
        };
        int taskId = task.runTaskTimer(plugin, isIron ? 0L : 20L, interval).getTaskId();
        if (isIron) gen.setIronTaskId(taskId);
        else gen.setGoldTaskId(taskId);
    }

    private long getIntervalTicks(String configKey, int tier) {
        return plugin.getConfig().getLong("generators." + configKey + ".tier" + tier + "-interval", 20L);
    }

    public List<Generator> getGenerators() { return Collections.unmodifiableList(generators); }

    private void loadGenerators() {
        File file = new File(plugin.getDataFolder(), "generators.yml");
        if (!file.exists()) return;
        YamlConfiguration cfg = YamlConfiguration.loadConfiguration(file);
        List<?> list = cfg.getList("generators");
        if (list == null) return;
        for (Object obj : list) {
            if (!(obj instanceof java.util.Map<?, ?> map)) continue;
            try {
                String typeName = (String) map.get("type");
                GeneratorType type = GeneratorType.fromString(typeName);
                Location loc = (Location) map.get("location");
                int tier = map.containsKey("tier") ? ((Number) map.get("tier")).intValue() : 1;
                String teamName = map.containsKey("team") ? (String) map.get("team") : null;
                if (type != null && loc != null) {
                    Generator gen = new Generator(type, loc, teamName);
                    for (int i = 1; i < tier; i++) gen.upgradeTier();
                    generators.add(gen);
                }
            } catch (Exception ignored) {}
        }
    }

    private void saveGenerators() {
        File file = new File(plugin.getDataFolder(), "generators.yml");
        YamlConfiguration cfg = new YamlConfiguration();
        List<java.util.Map<String, Object>> list = new ArrayList<>();
        for (Generator gen : generators) {
            java.util.Map<String, Object> map = new java.util.LinkedHashMap<>();
            map.put("type", gen.getType().name());
            map.put("location", gen.getLocation());
            map.put("tier", gen.getTier());
            if (gen.getTeamName() != null) map.put("team", gen.getTeamName());
            list.add(map);
        }
        cfg.set("generators", list);
        try {
            cfg.save(file);
        } catch (IOException e) {
            plugin.getLogger().severe("Failed to save generators.yml: " + e.getMessage());
        }
    }
}
