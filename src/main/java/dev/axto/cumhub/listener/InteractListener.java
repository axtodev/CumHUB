package dev.axto.cumhub.listener;

import dev.axto.cumhub.CumHUB;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.entity.FoodLevelChangeEvent;
import org.bukkit.event.player.*;
import org.bukkit.event.weather.WeatherChangeEvent;

public class InteractListener implements Listener {
    
    private final CumHUB plugin;
    
    public InteractListener(CumHUB plugin) {
        this.plugin = plugin;
    }
    
    @EventHandler
    public void onInteract(PlayerInteractEvent event) {
        if (event.getAction() == Action.PHYSICAL) {
            if (plugin.getConfigManager().getConfig("config").getBoolean("settings.block-physical-interactions")) {
                event.setCancelled(true);
            }
        }
        
        // Handle hotbar item clicks
        if (event.getItem() != null && event.getItem().hasItemMeta()) {
            Player player = event.getPlayer();
            String itemName = event.getItem().getItemMeta().getDisplayName();
            
            // Check for selector
            String selectorName = plugin.getConfigManager().getConfig("hotbar")
                .getString("hotbar.items.selector.name", "").replace("&", "§");
            if (itemName.equals(selectorName)) {
                plugin.getMenuManager().openMenu(player, "selector");
                event.setCancelled(true);
            }
            
            // Check for hide players
            String hidePlayersName = plugin.getConfigManager().getConfig("hotbar")
                .getString("hotbar.items.hideplayers.name", "").replace("&", "§");
            if (itemName.equals(hidePlayersName) || itemName.equals(plugin.getConfigManager().getConfig("hotbar")
                .getString("hotbar.items.hideplayers.hidden-name", "").replace("&", "§"))) {
                player.performCommand("hideplayers");
                event.setCancelled(true);
            }
        }
    }
    
    @EventHandler
    public void onHunger(FoodLevelChangeEvent event) {
        if (plugin.getConfigManager().getConfig("config").getBoolean("settings.block-hunger")) {
            event.setCancelled(true);
        }
    }
    
    @EventHandler
    public void onItemDrop(PlayerDropItemEvent event) {
        if (plugin.getConfigManager().getConfig("config").getBoolean("settings.block-item-drop")) {
            event.setCancelled(true);
        }
    }
    
    @EventHandler
    public void onItemPickup(PlayerPickupItemEvent event) {
        if (plugin.getConfigManager().getConfig("config").getBoolean("settings.block-item-pickup")) {
            event.setCancelled(true);
        }
    }
    
    @EventHandler
    public void onWeatherChange(WeatherChangeEvent event) {
        if (plugin.getConfigManager().getConfig("config").getBoolean("settings.hide-rain")) {
            if (event.toWeatherState()) {
                event.setCancelled(true);
            }
        }
    }
}

