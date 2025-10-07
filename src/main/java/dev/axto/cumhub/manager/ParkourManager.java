package dev.axto.cumhub.manager;

import dev.axto.cumhub.CumHUB;
import dev.axto.cumhub.util.LocationUtil;
import org.bukkit.Location;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.entity.Player;

import java.util.HashMap;
import java.util.Map;

public class ParkourManager {
    
    private final CumHUB plugin;
    
    public ParkourManager(CumHUB plugin) {
        this.plugin = plugin;
    }
    
    public Location getParkourStart(String parkourName) {
        FileConfiguration config = plugin.getConfigManager().getConfig("locations");
        String locString = config.getString("parkours." + parkourName + ".start");
        return LocationUtil.deserialize(locString);
    }
    
    public Location getParkourEnd(String parkourName) {
        FileConfiguration config = plugin.getConfigManager().getConfig("locations");
        String locString = config.getString("parkours." + parkourName + ".end");
        return LocationUtil.deserialize(locString);
    }
    
    public Location getParkourCheckpoint(String parkourName, int checkpointNum) {
        FileConfiguration config = plugin.getConfigManager().getConfig("locations");
        String locString = config.getString("parkours." + parkourName + ".checkpoints." + checkpointNum);
        return LocationUtil.deserialize(locString);
    }
    
    public boolean parkourExists(String parkourName) {
        FileConfiguration config = plugin.getConfigManager().getConfig("locations");
        return config.contains("parkours." + parkourName);
    }
    
    public void startParkour(Player player, String parkourName) {
        plugin.getProfileManager().getProfile(player).setParkourStartTime(System.currentTimeMillis());
        plugin.getProfileManager().getProfile(player).setLastCheckpoint(null);
    }
    
    public void finishParkour(Player player, String parkourName) {
        long startTime = plugin.getProfileManager().getProfile(player).getParkourStartTime();
        if (startTime > 0) {
            long time = System.currentTimeMillis() - startTime;
            long bestTime = plugin.getProfileManager().getProfile(player).getParkourBestTime();
            
            if (bestTime == 0 || time < bestTime) {
                plugin.getProfileManager().getProfile(player).setParkourBestTime(time);
            }
            
            plugin.getProfileManager().getProfile(player).setParkourStartTime(0);
        }
    }
    
    public void cancelParkour(Player player) {
        plugin.getProfileManager().getProfile(player).setParkourStartTime(0);
        plugin.getProfileManager().getProfile(player).setLastCheckpoint(null);
    }
    
    public void setCheckpoint(Player player, Location location) {
        plugin.getProfileManager().getProfile(player).setLastCheckpoint(location);
    }
    
    public Location getCheckpoint(Player player) {
        return plugin.getProfileManager().getProfile(player).getLastCheckpoint();
    }
}

