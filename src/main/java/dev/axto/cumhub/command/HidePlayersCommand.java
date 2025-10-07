package dev.axto.cumhub.command;

import dev.axto.cumhub.CumHUB;
import dev.axto.cumhub.profile.Profile;
import org.bukkit.Bukkit;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

public class HidePlayersCommand implements CommandExecutor {
    
    private final CumHUB plugin;
    
    public HidePlayersCommand(CumHUB plugin) {
        this.plugin = plugin;
    }
    
    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!(sender instanceof Player)) {
            return true;
        }
        
        Player player = (Player) sender;
        Profile profile = plugin.getProfileManager().getProfile(player);
        
        boolean hidden = !profile.isPlayersHidden();
        profile.setPlayersHidden(hidden);
        
        if (hidden) {
            for (Player online : Bukkit.getOnlinePlayers()) {
                if (!online.equals(player)) {
                    player.hidePlayer(online);
                }
            }
        } else {
            for (Player online : Bukkit.getOnlinePlayers()) {
                if (!online.equals(player)) {
                    player.showPlayer(online);
                }
            }
        }
        
        String message = plugin.getConfigManager().getConfig("messages")
            .getString("essentials.hide-players." + (hidden ? "enabled" : "disabled"));
        player.sendMessage(message.replace("&", "§"));
        
        return true;
    }
}

