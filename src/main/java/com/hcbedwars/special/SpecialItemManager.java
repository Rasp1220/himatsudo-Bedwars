package com.hcbedwars.special;

import com.hcbedwars.HCBedWars;
import com.hcbedwars.team.BedWarsTeam;
import net.kyori.adventure.text.Component;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.Sound;
import org.bukkit.block.Block;
import org.bukkit.block.BlockFace;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.Fireball;
import org.bukkit.entity.IronGolem;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.util.Vector;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class SpecialItemManager {

    private final HCBedWars plugin;
    private final Map<UUID, UUID> projectileOwners = new HashMap<>();

    public SpecialItemManager(HCBedWars plugin) {
        this.plugin = plugin;
    }

    public void handleFireball(Player player) {
        Location eyeLoc = player.getEyeLocation();
        Vector direction = eyeLoc.getDirection().normalize();

        Location spawnLoc = eyeLoc.clone().add(direction.clone().multiply(1.5));

        Fireball fireball = player.getWorld().spawn(spawnLoc, Fireball.class);
        fireball.setDirection(direction.multiply(1.5));
        fireball.setYield(2.0f);
        fireball.setIsIncendiary(false);
        fireball.setShooter(player);

        projectileOwners.put(fireball.getUniqueId(), player.getUniqueId());

        player.getWorld().playSound(spawnLoc, Sound.ENTITY_BLAZE_SHOOT, 1.0f, 0.8f);

        ItemStack hand = player.getInventory().getItemInMainHand();
        if (hand.getAmount() > 1) {
            hand.setAmount(hand.getAmount() - 1);
        } else {
            player.getInventory().setItemInMainHand(null);
        }
    }

    public void handleBridgeEgg(Player thrower, Location hitLoc, Vector direction) {
        BedWarsTeam team = plugin.getTeamManager().getTeamOf(thrower);
        if (team == null) return;

        Material wool = team.getColor().getWoolMaterial();
        Location from = thrower.getLocation();

        if (from.getWorld() == null || !from.getWorld().equals(hitLoc.getWorld())) return;

        Vector path = hitLoc.toVector().subtract(from.toVector());
        double length = Math.min(path.length(), 30.0);
        Vector step = path.normalize();
        Location current = from.clone();

        for (double d = 0; d <= length; d += 0.5) {
            Block block = current.getBlock();
            Block below = block.getRelative(BlockFace.DOWN);
            if (below.getType() == Material.AIR || below.getType() == Material.VOID_AIR) {
                below.setType(wool);
            }
            current.add(step.clone().multiply(0.5));
        }
    }

    public void handleDreamDefender(Player player) {
        BedWarsTeam team = plugin.getTeamManager().getTeamOf(player);
        if (team == null) return;

        IronGolem golem = player.getWorld().spawn(player.getLocation(), IronGolem.class);
        golem.setPlayerCreated(true);
        golem.customName(Component.text(
                team.getColor().getDisplayName() + " Defender",
                team.getColor().getTextColor()));
        golem.setCustomNameVisible(true);

        ItemStack hand = player.getInventory().getItemInMainHand();
        if (hand.getAmount() > 1) {
            hand.setAmount(hand.getAmount() - 1);
        } else {
            player.getInventory().setItemInMainHand(null);
        }
    }

    public Player getProjectileOwner(UUID projectileId) {
        UUID ownerId = projectileOwners.remove(projectileId);
        if (ownerId == null) return null;
        return plugin.getServer().getPlayer(ownerId);
    }

    public void cleanup() {
        projectileOwners.clear();
    }
}
