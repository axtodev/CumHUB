package dev.axto.cumhub.listener;

import dev.axto.cumhub.CumHUB;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.AsyncPlayerChatEvent;

public class ChatListener implements Listener {
    
    private final CumHUB plugin;
    
    public ChatListener(CumHUB plugin) {
        this.plugin = plugin;
    }
    
    @EventHandler
    public void onChat(AsyncPlayerChatEvent event) {
        Player player = event.getPlayer();
        
        if (!plugin.getConfigManager().getConfig("config").getBoolean("chat.enabled")) {
            event.setCancelled(true);
            return;
        }
        
        String permission = plugin.getConfigManager().getConfig("config").getString("chat.permission");
        if (permission != null && !permission.isEmpty() && !player.hasPermission(permission)) {
            event.setCancelled(true);
            String noPermission = plugin.getConfigManager().getConfig("config").getString("chat.no-permission");
            player.sendMessage(noPermission.replace("&", "§"));
            return;
        }
        
        String format = plugin.getConfigManager().getConfig("config").getString("chat.format");
        if (format != null && !format.isEmpty()) {
            event.setFormat(format.replace("&", "§")
                .replace("%name%", player.getName())
                .replace("%prefix%", "")
                .replace("%message%", "%2$s"));
        }
    }
}

