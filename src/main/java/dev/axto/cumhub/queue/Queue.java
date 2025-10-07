package dev.axto.cumhub.queue;

import dev.axto.cumhub.CumHUB;
import org.bukkit.entity.Player;

import java.util.LinkedList;
import java.util.UUID;

public class Queue {
    
    private final String serverName;
    private final LinkedList<UUID> players;
    private boolean paused;
    
    public Queue(String serverName) {
        this.serverName = serverName;
        this.players = new LinkedList<>();
        this.paused = false;
    }
    
    public void add(Player player) {
        if (!players.contains(player.getUniqueId())) {
            players.add(player.getUniqueId());
        }
    }
    
    public void remove(Player player) {
        players.remove(player.getUniqueId());
    }
    
    public int getPosition(Player player) {
        return players.indexOf(player.getUniqueId()) + 1;
    }
    
    public int size() {
        return players.size();
    }
    
    public String getServerName() {
        return serverName;
    }
    
    public boolean isPaused() {
        return paused;
    }
    
    public void setPaused(boolean paused) {
        this.paused = paused;
    }
    
    public void process(CumHUB plugin) {
        if (paused || players.isEmpty()) {
            return;
        }
        
        // Queue processing logic here
        // This would typically send players to the target server
    }
}

