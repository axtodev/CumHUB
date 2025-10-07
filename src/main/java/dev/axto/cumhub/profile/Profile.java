package dev.axto.cumhub.profile;

import dev.axto.cumhub.CumHUB;
import org.bukkit.Location;
import org.bukkit.configuration.file.FileConfiguration;

import java.util.UUID;

public class Profile {
    
    private final UUID uuid;
    private boolean playersHidden;
    private boolean flying;
    private Location lastCheckpoint;
    private long parkourStartTime;
    private long parkourBestTime;
    
    public Profile(UUID uuid) {
        this.uuid = uuid;
        this.playersHidden = false;
        this.flying = false;
        this.parkourStartTime = 0;
        this.parkourBestTime = 0;
    }
    
    public UUID getUuid() {
        return uuid;
    }
    
    public boolean isPlayersHidden() {
        return playersHidden;
    }
    
    public void setPlayersHidden(boolean playersHidden) {
        this.playersHidden = playersHidden;
    }
    
    public boolean isFlying() {
        return flying;
    }
    
    public void setFlying(boolean flying) {
        this.flying = flying;
    }
    
    public Location getLastCheckpoint() {
        return lastCheckpoint;
    }
    
    public void setLastCheckpoint(Location lastCheckpoint) {
        this.lastCheckpoint = lastCheckpoint;
    }
    
    public long getParkourStartTime() {
        return parkourStartTime;
    }
    
    public void setParkourStartTime(long parkourStartTime) {
        this.parkourStartTime = parkourStartTime;
    }
    
    public long getParkourBestTime() {
        return parkourBestTime;
    }
    
    public void setParkourBestTime(long parkourBestTime) {
        this.parkourBestTime = parkourBestTime;
    }
    
    public boolean isInParkour() {
        return parkourStartTime > 0;
    }
    
    public void save(CumHUB plugin) {
        FileConfiguration config = plugin.getConfigManager().getConfig("profiles");
        String path = uuid.toString() + ".";
        
        config.set(path + "parkour-best-time", parkourBestTime);
        
        plugin.getConfigManager().saveConfig("profiles", config);
    }
    
    public void load(CumHUB plugin) {
        FileConfiguration config = plugin.getConfigManager().getConfig("profiles");
        String path = uuid.toString() + ".";
        
        this.parkourBestTime = config.getLong(path + "parkour-best-time", 0);
    }
}

