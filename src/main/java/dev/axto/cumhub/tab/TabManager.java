package dev.axto.cumhub.tab;

import dev.axto.cumhub.CumHUB;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.scheduler.BukkitTask;

public class TabManager {
    
    private final CumHUB plugin;
    private BukkitTask updateTask;
    
    public TabManager(CumHUB plugin) {
        this.plugin = plugin;
        
        if (plugin.getConfigManager().getConfig("tab").getBoolean("tab.enabled", true)) {
            startUpdateTask();
        }
    }
    
    private void startUpdateTask() {
        updateTask = plugin.getServer().getScheduler().runTaskTimer(plugin, this::updateTabs, 0L, 20L);
    }
    
    private void updateTabs() {
        for (Player player : Bukkit.getOnlinePlayers()) {
            updateTab(player);
        }
    }
    
    public void updateTab(Player player) {
        // Tab header/footer requires 1.13+ or reflection/packets for 1.8
        // For 1.8 compatibility, we would need to use NMS packets
        // This is a simplified version that works for 1.13+
        
        try {
            String header = plugin.getConfigManager().getConfig("tab").getString("tab.header", "");
            String footer = plugin.getConfigManager().getConfig("tab").getString("tab.footer", "");
            
            header = header.replace("&", "§");
            footer = footer.replace("&", "§");
            
            // Use reflection for compatibility
            java.lang.reflect.Method setHeaderFooter = player.getClass().getMethod("setPlayerListHeaderFooter", String.class, String.class);
            setHeaderFooter.invoke(player, header, footer);
        } catch (Exception e) {
            // Method not available in this version, skip tab update
        }
    }
    
    public void shutdown() {
        if (updateTask != null) {
            updateTask.cancel();
        }
    }
}

