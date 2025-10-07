package dev.axto.cumhub.command;

import dev.axto.cumhub.CumHUB;
import dev.axto.cumhub.util.LocationUtil;
import org.bukkit.Location;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

public class HubCommand implements CommandExecutor {
    
    private final CumHUB plugin;
    
    public HubCommand(CumHUB plugin) {
        this.plugin = plugin;
    }
    
    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!(sender instanceof Player)) {
            return true;
        }
        
        Player player = (Player) sender;
        
        if (args.length > 0 && args[0].equalsIgnoreCase("reload")) {
            if (!player.hasPermission("cumhub.reload")) {
                return true;
            }
            
            long start = System.currentTimeMillis();
            plugin.getConfigManager().reloadConfigs();
            long time = System.currentTimeMillis() - start;
            
            String message = plugin.getConfigManager().getConfig("messages")
                .getString("essentials.reload", "&e&lCumHUB &fricaricato in %time%ms");
            player.sendMessage(message.replace("&", "§").replace("%time%", String.valueOf(time)));
            
            return true;
        }
        
        // Teleport to spawn
        String spawnString = plugin.getConfigManager().getConfig("locations").getString("locations.spawn");
        if (spawnString != null && !spawnString.isEmpty()) {
            Location spawn = LocationUtil.deserialize(spawnString);
            if (spawn != null) {
                player.teleport(spawn);
                String message = plugin.getConfigManager().getConfig("messages")
                    .getString("essentials.spawn-teleport", "&aTeletrasportato allo spawn!");
                player.sendMessage(message.replace("&", "§"));
            } else {
                String message = plugin.getConfigManager().getConfig("messages")
                    .getString("essentials.spawn-not-set", "&cLo spawn non è stato ancora impostato!");
                player.sendMessage(message.replace("&", "§"));
            }
        } else {
            // Show info if no spawn is set
            showInfo(player);
        }
        
        return true;
    }
    
    private void showInfo(Player player) {
        player.sendMessage("");
        player.sendMessage("§6    ██╗  ██╗");
        player.sendMessage("§6    ██║  ██║");
        player.sendMessage("§6    ███████║");
        player.sendMessage("§6    ██╔══██║              §e§lCumHUB");
        player.sendMessage("§6    ██║  ██║");
        player.sendMessage("§6    ╚═╝  ╚═╝              §fMade by §eaxto §fwith §clove §c❤");
        player.sendMessage("");
        player.sendMessage("§7    • §fVersione: §e1.0");
        player.sendMessage("§7    • §fComandi: §e/hub, /setspawn, /hub reload");
        player.sendMessage("");
    }
}

