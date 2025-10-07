package dev.axto.cumhub.command;

import dev.axto.cumhub.CumHUB;
import dev.axto.cumhub.queue.Queue;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

public class QueueCommand implements CommandExecutor {
    
    private final CumHUB plugin;
    
    public QueueCommand(CumHUB plugin) {
        this.plugin = plugin;
    }
    
    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!(sender instanceof Player)) {
            return true;
        }
        
        Player player = (Player) sender;
        
        if (args.length == 0) {
            sendHelp(player);
            return true;
        }
        
        switch (args[0].toLowerCase()) {
            case "join":
                if (args.length < 2) {
                    sendHelp(player);
                    return true;
                }
                joinQueue(player, args[1]);
                break;
                
            case "leave":
                leaveQueue(player);
                break;
                
            case "status":
                showStatus(player);
                break;
                
            default:
                sendHelp(player);
                break;
        }
        
        return true;
    }
    
    private void joinQueue(Player player, String serverName) {
        Queue queue = plugin.getQueueManager().getQueue(serverName);
        if (queue == null) {
            String message = plugin.getConfigManager().getConfig("messages").getString("queue.not-found");
            player.sendMessage(message.replace("&", "§"));
            return;
        }
        
        plugin.getQueueManager().joinQueue(player, serverName);
        String message = plugin.getConfigManager().getConfig("messages").getString("queue.joined");
        player.sendMessage(message.replace("&", "§").replace("%queue%", serverName));
    }
    
    private void leaveQueue(Player player) {
        if (!plugin.getQueueManager().isInQueue(player)) {
            String message = plugin.getConfigManager().getConfig("messages").getString("queue.none");
            player.sendMessage(message.replace("&", "§"));
            return;
        }
        
        plugin.getQueueManager().leaveQueue(player);
        String message = plugin.getConfigManager().getConfig("messages").getString("queue.left");
        player.sendMessage(message.replace("&", "§"));
    }
    
    private void showStatus(Player player) {
        Queue queue = plugin.getQueueManager().getPlayerQueue(player);
        if (queue == null) {
            String message = plugin.getConfigManager().getConfig("messages").getString("queue.none");
            player.sendMessage(message.replace("&", "§"));
            return;
        }
        
        String message = plugin.getConfigManager().getConfig("messages").getString("queue.status");
        message = message.replace("&", "§")
            .replace("%queue_server%", queue.getServerName())
            .replace("%queue_position%", String.valueOf(queue.getPosition(player)))
            .replace("%queue_total%", String.valueOf(queue.size()));
        player.sendMessage(message);
    }
    
    private void sendHelp(Player player) {
        for (String line : plugin.getConfigManager().getConfig("messages").getStringList("queue.help")) {
            player.sendMessage(line.replace("&", "§"));
        }
    }
}

