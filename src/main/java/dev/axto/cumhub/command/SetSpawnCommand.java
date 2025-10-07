package dev.axto.cumhub.command;

import dev.axto.cumhub.CumHUB;
import org.bukkit.Location;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.entity.Player;

import java.io.File;

public class SetSpawnCommand implements CommandExecutor {
    
    private final CumHUB plugin;
    
    public SetSpawnCommand(CumHUB plugin) {
        this.plugin = plugin;
    }
    
    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!(sender instanceof Player)) {
            return true;
        }
        
        Player player = (Player) sender;
        
        if (!player.hasPermission("cumhub.setspawn")) {
            return true;
        }
        
        Location loc = player.getLocation();
        String locationString = serializeLocation(loc);
        
        FileConfiguration config = plugin.getConfigManager().getConfig("locations");
        config.set("locations.spawn", locationString);
        
        try {
            File file = new File(plugin.getDataFolder(), "locations.yml");
            config.save(file);
        } catch (Exception e) {
            e.printStackTrace();
        }
        
        String message = plugin.getConfigManager().getConfig("messages")
            .getString("essentials.spawn-set", "&aSpawn impostato con successo!");
        player.sendMessage(message.replace("&", "§"));
        
        return true;
    }
    
    private String serializeLocation(Location loc) {
        return loc.getWorld().getName() + ":" + 
               loc.getX() + ":" + 
               loc.getY() + ":" + 
               loc.getZ() + ":" + 
               loc.getYaw() + ":" + 
               loc.getPitch();
    }
}

