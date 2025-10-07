package dev.axto.cumhub.listener;

import dev.axto.cumhub.CumHUB;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerQuitEvent;

public class PlayerQuitListener implements Listener {
    
    private final CumHUB plugin;
    
    public PlayerQuitListener(CumHUB plugin) {
        this.plugin = plugin;
    }
    
    @EventHandler
    public void onQuit(PlayerQuitEvent event) {
        Player player = event.getPlayer();
        
        // Set quit message
        if (plugin.getConfigManager().getConfig("config").getBoolean("leave.public-message.enabled")) {
            String format = plugin.getConfigManager().getConfig("config").getString("leave.public-message.format");
            if (format != null && !format.isEmpty()) {
                String permission = plugin.getConfigManager().getConfig("config").getString("leave.public-message.permission");
                if (permission == null || permission.isEmpty() || player.hasPermission(permission)) {
                    event.setQuitMessage(format.replace("&", "§")
                        .replace("%name%", player.getName())
                        .replace("%prefix%", ""));
                } else {
                    event.setQuitMessage(null);
                }
            }
        } else {
            event.setQuitMessage(null);
        }
        
        // Remove from queue
        plugin.getQueueManager().leaveQueue(player);
        
        // Save and remove profile
        plugin.getProfileManager().removeProfile(player.getUniqueId());
    }
}

