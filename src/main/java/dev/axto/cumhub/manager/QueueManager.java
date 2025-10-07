package dev.axto.cumhub.manager;

import dev.axto.cumhub.CumHUB;
import dev.axto.cumhub.queue.Queue;
import org.bukkit.entity.Player;
import org.bukkit.scheduler.BukkitTask;

import java.util.*;

public class QueueManager {
    
    private final CumHUB plugin;
    private final Map<String, Queue> queues;
    private final Map<UUID, Queue> playerQueues;
    private BukkitTask updateTask;
    
    public QueueManager(CumHUB plugin) {
        this.plugin = plugin;
        this.queues = new HashMap<>();
        this.playerQueues = new HashMap<>();
        
        loadQueues();
        startUpdateTask();
    }
    
    private void loadQueues() {
        List<String> servers = plugin.getConfigManager().getConfig("config").getStringList("queue.servers");
        for (String server : servers) {
            queues.put(server, new Queue(server));
        }
    }
    
    private void startUpdateTask() {
        int interval = plugin.getConfigManager().getConfig("config").getInt("queue.status-update", 5);
        if (interval > 0) {
            updateTask = plugin.getServer().getScheduler().runTaskTimer(plugin, this::processQueues, 0L, interval * 20L);
        }
    }
    
    private void processQueues() {
        for (Queue queue : queues.values()) {
            queue.process(plugin);
        }
    }
    
    public void joinQueue(Player player, String serverName) {
        Queue queue = queues.get(serverName);
        if (queue == null) {
            return;
        }
        
        leaveQueue(player);
        queue.add(player);
        playerQueues.put(player.getUniqueId(), queue);
    }
    
    public void leaveQueue(Player player) {
        Queue queue = playerQueues.remove(player.getUniqueId());
        if (queue != null) {
            queue.remove(player);
        }
    }
    
    public Queue getPlayerQueue(Player player) {
        return playerQueues.get(player.getUniqueId());
    }
    
    public boolean isInQueue(Player player) {
        return playerQueues.containsKey(player.getUniqueId());
    }
    
    public Queue getQueue(String serverName) {
        return queues.get(serverName);
    }
    
    public int getTotalInQueues() {
        return queues.values().stream().mapToInt(Queue::size).sum();
    }
    
    public void shutdown() {
        if (updateTask != null) {
            updateTask.cancel();
        }
    }
}

