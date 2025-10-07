package dev.axto.cumhub.command;

import dev.axto.cumhub.CumHUB;
import dev.axto.cumhub.timer.Timer;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

public class TimerCommand implements CommandExecutor {
    
    private final CumHUB plugin;
    
    public TimerCommand(CumHUB plugin) {
        this.plugin = plugin;
    }
    
    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!(sender instanceof Player)) {
            return true;
        }
        
        Player player = (Player) sender;
        
        if (!player.hasPermission("cumhub.timer")) {
            return true;
        }
        
        if (args.length == 0) {
            sendHelp(player);
            return true;
        }
        
        switch (args[0].toLowerCase()) {
            case "add":
                if (args.length < 3) {
                    sendHelp(player);
                    return true;
                }
                addTimer(player, args);
                break;
                
            case "remove":
            case "cancel":
                if (args.length < 2) {
                    sendHelp(player);
                    return true;
                }
                removeTimer(player, args[1]);
                break;
                
            case "removeall":
            case "cancelall":
                removeAllTimers(player);
                break;
                
            case "pause":
                if (args.length < 2) {
                    sendHelp(player);
                    return true;
                }
                pauseTimer(player, args[1]);
                break;
                
            default:
                sendHelp(player);
                break;
        }
        
        return true;
    }
    
    private void addTimer(Player player, String[] args) {
        try {
            long duration = Long.parseLong(args[1]) * 1000;
            String text = String.join(" ", java.util.Arrays.copyOfRange(args, 2, args.length));
            
            Timer timer = new Timer(text, duration);
            plugin.getTimerManager().addTimer(timer);
            
            // Send started message
            for (String line : plugin.getConfigManager().getConfig("messages").getStringList("timer.started")) {
                player.sendMessage(line.replace("&", "§").replace("%timer%", text));
            }
        } catch (NumberFormatException e) {
            sendHelp(player);
        }
    }
    
    private void removeTimer(Player player, String text) {
        plugin.getTimerManager().removeTimer(text);
        String message = plugin.getConfigManager().getConfig("messages").getString("timer.removed");
        player.sendMessage(message.replace("&", "§").replace("%timer%", text));
    }
    
    private void removeAllTimers(Player player) {
        plugin.getTimerManager().removeAllTimers();
        String message = plugin.getConfigManager().getConfig("messages").getString("timer.removed-all");
        player.sendMessage(message.replace("&", "§"));
    }
    
    private void pauseTimer(Player player, String text) {
        plugin.getTimerManager().pauseTimer(text, true);
        String message = plugin.getConfigManager().getConfig("messages").getString("timer.paused");
        player.sendMessage(message.replace("&", "§").replace("%timer%", text).replace("%paused%", "pausato"));
    }
    
    private void sendHelp(Player player) {
        for (String line : plugin.getConfigManager().getConfig("messages").getStringList("timer.help")) {
            player.sendMessage(line.replace("&", "§"));
        }
    }
}

