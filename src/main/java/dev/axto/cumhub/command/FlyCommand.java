package dev.axto.cumhub.command;

import dev.axto.cumhub.CumHUB;
import dev.axto.cumhub.profile.Profile;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

public class FlyCommand implements CommandExecutor {
    
    private final CumHUB plugin;
    
    public FlyCommand(CumHUB plugin) {
        this.plugin = plugin;
    }
    
    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!(sender instanceof Player)) {
            return true;
        }
        
        Player player = (Player) sender;
        
        if (!player.hasPermission("cumhub.fly")) {
            return true;
        }
        
        Profile profile = plugin.getProfileManager().getProfile(player);
        boolean flying = !profile.isFlying();
        profile.setFlying(flying);
        
        player.setAllowFlight(flying);
        player.setFlying(flying);
        
        String message = plugin.getConfigManager().getConfig("messages")
            .getString("essentials.fly." + (flying ? "enabled" : "disabled"));
        player.sendMessage(message.replace("&", "§"));
        
        return true;
    }
}

