package dev.axto.cumhub.listener;

import dev.axto.cumhub.CumHUB;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.entity.EntityDamageEvent;

public class DamageListener implements Listener {
    
    private final CumHUB plugin;
    
    public DamageListener(CumHUB plugin) {
        this.plugin = plugin;
    }
    
    @EventHandler
    public void onDamage(EntityDamageEvent event) {
        if (!(event.getEntity() instanceof Player)) {
            return;
        }
        
        if (plugin.getConfigManager().getConfig("config").getBoolean("settings.block-all-non-pvp-damage")) {
            if (!(event instanceof EntityDamageByEntityEvent)) {
                event.setCancelled(true);
            }
        }
    }
    
    @EventHandler
    public void onPvP(EntityDamageByEntityEvent event) {
        if (!(event.getEntity() instanceof Player)) {
            return;
        }
        
        if (!(event.getDamager() instanceof Player)) {
            return;
        }
        
        if (plugin.getConfigManager().getConfig("config").getBoolean("settings.block-all-pvp-damage")) {
            event.setCancelled(true);
        }
    }
}

