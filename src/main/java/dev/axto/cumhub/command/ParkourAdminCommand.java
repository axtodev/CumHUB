package dev.axto.cumhub.command;

import dev.axto.cumhub.CumHUB;
import dev.axto.cumhub.util.LocationUtil;
import org.bukkit.Location;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.entity.Player;

import java.io.File;

public class ParkourAdminCommand implements CommandExecutor {
    
    private final CumHUB plugin;
    
    public ParkourAdminCommand(CumHUB plugin) {
        this.plugin = plugin;
    }
    
    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!(sender instanceof Player)) {
            return true;
        }
        
        Player player = (Player) sender;
        
        if (!player.hasPermission("cumhub.parkour.admin")) {
            player.sendMessage("§cNon hai il permesso per usare questo comando!");
            return true;
        }
        
        if (args.length < 2) {
            sendHelp(player);
            return true;
        }
        
        String parkourName = args[0];
        String action = args[1].toLowerCase();
        
        switch (action) {
            case "start":
                setStart(player, parkourName);
                break;
                
            case "end":
            case "finish":
                setEnd(player, parkourName);
                break;
                
            case "checkpoint":
                if (args.length < 3) {
                    player.sendMessage("§cUsa: /parkouradmin <nome> checkpoint <numero>");
                    return true;
                }
                try {
                    int checkpointNum = Integer.parseInt(args[2]);
                    setCheckpoint(player, parkourName, checkpointNum);
                } catch (NumberFormatException e) {
                    player.sendMessage("§cIl numero del checkpoint deve essere un numero!");
                }
                break;
                
            case "delete":
            case "remove":
                deleteParkour(player, parkourName);
                break;
                
            case "info":
                showInfo(player, parkourName);
                break;
                
            default:
                sendHelp(player);
                break;
        }
        
        return true;
    }
    
    private void setStart(Player player, String parkourName) {
        Location loc = player.getLocation();
        String path = "parkours." + parkourName + ".start";
        
        FileConfiguration config = plugin.getConfigManager().getConfig("locations");
        config.set(path, LocationUtil.serialize(loc));
        saveConfig(config);
        
        player.sendMessage("§aStart del parkour §e" + parkourName + " §aimpostato!");
    }
    
    private void setEnd(Player player, String parkourName) {
        Location loc = player.getLocation();
        String path = "parkours." + parkourName + ".end";
        
        FileConfiguration config = plugin.getConfigManager().getConfig("locations");
        config.set(path, LocationUtil.serialize(loc));
        saveConfig(config);
        
        player.sendMessage("§aEnd del parkour §e" + parkourName + " §aimpostato!");
    }
    
    private void setCheckpoint(Player player, String parkourName, int checkpointNum) {
        Location loc = player.getLocation();
        String path = "parkours." + parkourName + ".checkpoints." + checkpointNum;
        
        FileConfiguration config = plugin.getConfigManager().getConfig("locations");
        config.set(path, LocationUtil.serialize(loc));
        saveConfig(config);
        
        player.sendMessage("§aCheckpoint §e#" + checkpointNum + " §adel parkour §e" + parkourName + " §aimpostato!");
    }
    
    private void deleteParkour(Player player, String parkourName) {
        String path = "parkours." + parkourName;
        
        FileConfiguration config = plugin.getConfigManager().getConfig("locations");
        config.set(path, null);
        saveConfig(config);
        
        player.sendMessage("§aParkour §e" + parkourName + " §aeliminato!");
    }
    
    private void showInfo(Player player, String parkourName) {
        String path = "parkours." + parkourName;
        FileConfiguration config = plugin.getConfigManager().getConfig("locations");
        
        if (!config.contains(path)) {
            player.sendMessage("§cIl parkour §e" + parkourName + " §cnon esiste!");
            return;
        }
        
        player.sendMessage("§e§l" + parkourName + " §fInfo:");
        player.sendMessage("§7  Start: " + (config.contains(path + ".start") ? "§a✓" : "§c✗"));
        player.sendMessage("§7  End: " + (config.contains(path + ".end") ? "§a✓" : "§c✗"));
        
        if (config.contains(path + ".checkpoints")) {
            int checkpoints = config.getConfigurationSection(path + ".checkpoints").getKeys(false).size();
            player.sendMessage("§7  Checkpoints: §e" + checkpoints);
        } else {
            player.sendMessage("§7  Checkpoints: §e0");
        }
    }
    
    private void saveConfig(FileConfiguration config) {
        try {
            File file = new File(plugin.getDataFolder(), "locations.yml");
            config.save(file);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
    
    private void sendHelp(Player player) {
        player.sendMessage("§e§lParkour Admin Commands:");
        player.sendMessage("§7  /parkouradmin <nome> start §f- Imposta lo start");
        player.sendMessage("§7  /parkouradmin <nome> end §f- Imposta l'end");
        player.sendMessage("§7  /parkouradmin <nome> checkpoint <num> §f- Imposta checkpoint");
        player.sendMessage("§7  /parkouradmin <nome> delete §f- Elimina parkour");
        player.sendMessage("§7  /parkouradmin <nome> info §f- Mostra info");
    }
}

