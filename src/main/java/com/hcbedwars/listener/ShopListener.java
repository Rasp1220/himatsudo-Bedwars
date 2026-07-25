package com.hcbedwars.listener;

import com.hcbedwars.HCBedWars;
import net.kyori.adventure.text.serializer.legacy.LegacyComponentSerializer;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryType;

public class ShopListener implements Listener {

    private final HCBedWars plugin;

    public ShopListener(HCBedWars plugin) {
        this.plugin = plugin;
    }

    @EventHandler(priority = EventPriority.HIGH)
    public void onInventoryClick(InventoryClickEvent event) {
        if (!(event.getWhoClicked() instanceof Player player)) return;
        if (event.getClickedInventory() == null) return;
        if (event.getClickedInventory().getType() == InventoryType.PLAYER) return;

        String title = LegacyComponentSerializer.legacySection()
                .serialize(event.getView().title());

        boolean isShop = title.contains("BedWars Shop") || title.contains("Quick Buy");
        boolean isUpgrade = title.contains("Team Upgrades");

        if (!isShop && !isUpgrade) return;

        event.setCancelled(true);
        if (event.getCurrentItem() == null) return;

        if (isShop) {
            plugin.getShopManager().handlePurchase(player, event.getClickedInventory(), event.getSlot());
        } else {
            plugin.getTeamUpgradeManager().handleUpgradePurchase(
                    player, event.getClickedInventory(), event.getSlot());
        }
    }
}
