package com.hcbedwars.special;

import com.hcbedwars.HCBedWars;
import com.hcbedwars.team.BedWarsTeam;
import com.hcbedwars.team.TeamColor;
import com.hcbedwars.util.ItemBuilder;
import org.bukkit.Color;
import org.bukkit.FireworkEffect;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.World;
import org.bukkit.block.Block;
import org.bukkit.block.BlockFace;
import org.bukkit.entity.Entity;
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

        Fireball fireball = (Fireball) player.getWorld().spawnEntity(
                eyeLoc.add(direction.clone().multiply(2)), EntityType.FIREBALL);
        fireball.setDirection(direction.multiply(2));
        fireball.setYield(1.5f);
        fireball.setIsIncendiary(false);
        fireball.setShooter(player);
        fireball.setBounce(false);

        projectileOwners.put(fireball.getUniqueId(), player.getUniqueId());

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
        Location to = hitLoc;

        if (from.getWorld() == null || !from.getWorld().equals(to.getWorld())) return;

        Vector path = to.toVector().subtract(from.toVector());
        double length = path.length();
        if (length > 30) return;

        Vector step = path.normalize();
        Location current = from.clone();

        for (double d = 0; d <= length; d += 0.5) {
            Block block = current.getBlock();
            Block below = block.getRelative(BlockFace.DOWN);

            if (below.getType() == Material.AIR || below.getType() == Material.VOID_AIR) {
                if (isPlaceable(below)) {
                    below.setType(wool);
                }
            }
            current.add(step.clone().multiply(0.5));
        }
    }

    private boolean isPlaceable(Block block) {
        return block.getType() == Material.AIR || block.getType() == Material.VOID_AIR;
    }

    public void handleDreamDefender(Player player) {
        BedWarsTeam team = plugin.getTeamManager().getTeamOf(player);
        if (team == null) return;

        Location spawnLoc = player.getLocation();
        IronGolem golem = (IronGolem) player.getWorld().spawnEntity(spawnLoc, EntityType.IRON_GOLEM);
        golem.setPlayerCreated(true);
        golem.customName(net.kyori.adventure.text.Component.text(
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
