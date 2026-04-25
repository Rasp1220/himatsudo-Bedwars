package com.hcbedwars.generator;

import com.hcbedwars.HCBedWars;
import org.bukkit.Location;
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

    public Generator createGenerator(GeneratorType type, Location location) {
        Generator gen = new Generator(type, location);
        generators.add(gen);
        saveGenerators();
        return gen;
    }

    public boolean upgradeGenerator(Location location) {
        Generator gen = findNearest(location, 2.0);
        if (gen == null) return false;
        gen.upgradeTier();
        if (gen.isRunning()) {
            plugin.getServer().getScheduler().cancelTask(gen.getTaskId());
            gen.setTaskId(-1);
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
            double dist = gen.getLocation().distanceSquared(loc);
            if (dist <= nearestDist) {
                nearest = gen;
                nearestDist = dist;
            }
        }
        return nearest;
    }

    public void startAll() {
        for (Generator gen : generators) {
            if (!gen.isRunning()) scheduleGenerator(gen);
        }
    }

    public void stopAll() {
        for (Generator gen : generators) {
            if (gen.isRunning()) {
                plugin.getServer().getScheduler().cancelTask(gen.getTaskId());
                gen.setTaskId(-1);
            }
        }
    }

    private void scheduleGenerator(Generator gen) {
        long intervalTicks = getIntervalTicks(gen.getType(), gen.getTier());
        BukkitRunnable task = new BukkitRunnable() {
            @Override
            public void run() {
                Location loc = gen.getLocation();
                if (loc.getWorld() == null) return;
                ItemStack item = new ItemStack(gen.getType().getMaterial());
                Item dropped = loc.getWorld().dropItem(loc.add(0.5, 0.5, 0.5), item);
                dropped.setPickupDelay(0);
            }
        };
        int taskId = task.runTaskTimer(plugin, 0L, intervalTicks).getTaskId();
        gen.setTaskId(taskId);
    }

    private long getIntervalTicks(GeneratorType type, int tier) {
        String key = "generators." + type.getConfigKey() + ".tier" + tier + "-interval";
        return plugin.getConfig().getLong(key, 20L);
    }

    public List<Generator> getGenerators() { return Collections.unmodifiableList(generators); }

    private void loadGenerators() {
        File file = new File(plugin.getDataFolder(), "generators.yml");
        if (!file.exists()) return;
        YamlConfiguration cfg = YamlConfiguration.loadConfiguration(file);
        if (!cfg.contains("generators")) return;
        List<?> list = cfg.getList("generators");
        if (list == null) return;
        for (Object obj : list) {
            if (!(obj instanceof java.util.Map<?, ?> map)) continue;
            try {
                String typeName = (String) map.get("type");
                GeneratorType type = GeneratorType.fromString(typeName);
                Location loc = (Location) map.get("location");
                int tier = map.containsKey("tier") ? (int) map.get("tier") : 1;
                if (type != null && loc != null) {
                    Generator gen = new Generator(type, loc);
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
