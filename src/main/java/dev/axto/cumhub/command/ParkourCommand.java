package dev.axto.cumhub.command;

import dev.axto.cumhub.CumHUB;
import org.bukkit.Location;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

public class ParkourCommand implements CommandExecutor {
    
    private final CumHUB plugin;
    
    public ParkourCommand(CumHUB plugin) {
        this.plugin = plugin;
    }
    
    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!(sender instanceof Player)) {
            return true;
        }
        
        Player player = (Player) sender;
        
        if (args.length == 0) {
            return true;
        }
        
        switch (args[0].toLowerCase()) {
            case "cancel":
                cancelParkour(player);
                break;
                
            case "checkpoint":
                teleportToCheckpoint(player);
                break;
                
            default:
                break;
        }
        
        return true;
    }
    
    private void cancelParkour(Player player) {
        plugin.getParkourManager().cancelParkour(player);
        for (String line : plugin.getConfigManager().getConfig("messages").getStringList("parkour.cancel")) {
            player.sendMessage(line.replace("&", "§"));
        }
    }
    
    private void teleportToCheckpoint(Player player) {
        Location checkpoint = plugin.getParkourManager().getCheckpoint(player);
        if (checkpoint != null) {
            player.teleport(checkpoint);
            for (String line : plugin.getConfigManager().getConfig("messages").getStringList("parkour.checkpoint")) {
                player.sendMessage(line.replace("&", "§"));
            }
        }
    }
}

