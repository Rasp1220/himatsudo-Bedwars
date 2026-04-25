package com.hcbedwars.listener;

import com.hcbedwars.HCBedWars;
import com.hcbedwars.special.SpecialItemType;
import com.hcbedwars.util.ItemBuilder;
import org.bukkit.Material;
import org.bukkit.entity.Egg;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.entity.ProjectileHitEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.inventory.ItemStack;

public class SpecialItemListener implements Listener {

    private final HCBedWars plugin;

    public SpecialItemListener(HCBedWars plugin) {
        this.plugin = plugin;
    }

    @EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
    public void onPlayerInteract(PlayerInteractEvent event) {
        if (!plugin.getGameManager().isRunning()) return;
        if (event.getHand() != EquipmentSlot.HAND) return;

        Action action = event.getAction();
        if (action != Action.RIGHT_CLICK_AIR && action != Action.RIGHT_CLICK_BLOCK) return;

        Player player = event.getPlayer();
        ItemStack item = player.getInventory().getItemInMainHand();
        if (item == null || item.getType() == Material.AIR) return;

        SpecialItemType type = ItemBuilder.getSpecialType(item);
        if (type == null) return;

        switch (type) {
            case FIREBALL -> {
                event.setCancelled(true);
                plugin.getSpecialItemManager().handleFireball(player);
            }
            case DREAM_DEFENDER -> {
                event.setCancelled(true);
                plugin.getSpecialItemManager().handleDreamDefender(player);
            }
            default -> {}
        }
    }

    @EventHandler(priority = EventPriority.MONITOR)
    public void onProjectileHit(ProjectileHitEvent event) {
        if (!plugin.getGameManager().isRunning()) return;

        if (!(event.getEntity() instanceof Egg egg)) return;
        if (!(egg.getShooter() instanceof Player thrower)) return;

        ItemStack inFlight = egg.getItem();
        if (inFlight == null) return;

        SpecialItemType type = ItemBuilder.getSpecialType(inFlight);
        if (type != SpecialItemType.BRIDGE_EGG) return;

        plugin.getSpecialItemManager().handleBridgeEgg(
                thrower, egg.getLocation(), egg.getVelocity());
    }
}
