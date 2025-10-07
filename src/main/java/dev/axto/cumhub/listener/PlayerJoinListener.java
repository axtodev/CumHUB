package dev.axto.cumhub.listener;

import dev.axto.cumhub.CumHUB;
import dev.axto.cumhub.profile.Profile;
import dev.axto.cumhub.util.LocationUtil;
import org.bukkit.Location;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerJoinEvent;

public class PlayerJoinListener implements Listener {
    
    private final CumHUB plugin;
    
    public PlayerJoinListener(CumHUB plugin) {
        this.plugin = plugin;
    }
    
    @EventHandler
    public void onJoin(PlayerJoinEvent event) {
        Player player = event.getPlayer();
        
        // Load profile
        Profile profile = plugin.getProfileManager().getProfile(player);
        profile.load(plugin);
        
        // Set join message
        if (plugin.getConfigManager().getConfig("config").getBoolean("join.public-message.enabled")) {
            String format = plugin.getConfigManager().getConfig("config").getString("join.public-message.format");
            if (format != null && !format.isEmpty()) {
                String permission = plugin.getConfigManager().getConfig("config").getString("join.public-message.permission");
                if (permission == null || permission.isEmpty() || player.hasPermission(permission)) {
                    event.setJoinMessage(format.replace("&", "§")
                        .replace("%name%", player.getName())
                        .replace("%prefix%", ""));
                } else {
                    event.setJoinMessage(null);
                }
            }
        } else {
            event.setJoinMessage(null);
        }
        
        // Send private message
        for (String line : plugin.getConfigManager().getConfig("config").getStringList("join.private-message.format")) {
            player.sendMessage(line.replace("&", "§").replace("%name%", player.getName()));
        }
        
        // Teleport to spawn
        String spawnString = plugin.getConfigManager().getConfig("locations").getString("locations.spawn");
        if (spawnString != null && !spawnString.isEmpty()) {
            Location spawn = LocationUtil.deserialize(spawnString);
            if (spawn != null) {
                player.teleport(spawn);
            }
        }
        
        // Give hotbar
        int slot = plugin.getConfigManager().getConfig("config").getInt("join.slot-on-join", 4);
        player.getInventory().setHeldItemSlot(slot);
        plugin.getHotbarManager().giveHotbar(player);
        
        // Update scoreboard
        plugin.getScoreboardManager().updateScoreboard(player);
        plugin.getTabManager().updateTab(player);
    }
}

