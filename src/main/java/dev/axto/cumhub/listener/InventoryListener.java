package dev.axto.cumhub.listener;

import dev.axto.cumhub.CumHUB;
import dev.axto.cumhub.menu.Menu;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;

import java.io.ByteArrayOutputStream;
import java.io.DataOutputStream;
import java.util.List;

public class InventoryListener implements Listener {
    
    private final CumHUB plugin;
    
    public InventoryListener(CumHUB plugin) {
        this.plugin = plugin;
    }
    
    @EventHandler
    public void onClick(InventoryClickEvent event) {
        if (!(event.getWhoClicked() instanceof Player)) {
            return;
        }
        
        Player player = (Player) event.getWhoClicked();
        String title = event.getView().getTitle();
        
        // Check if it's a menu
        for (String menuName : plugin.getConfigManager().getConfig("config").getStringList("menus.list")) {
            Menu menu = plugin.getMenuManager().getMenu(menuName);
            if (menu != null) {
                String menuTitle = menu.getConfig().getString("title", "").replace("&", "§");
                if (title.equals(menuTitle)) {
                    event.setCancelled(true);
                    
                    if (event.getCurrentItem() == null || !event.getCurrentItem().hasItemMeta()) {
                        return;
                    }
                    
                    // Find clicked item
                    int slot = event.getSlot();
                    for (String key : menu.getConfig().getConfigurationSection("items").getKeys(false)) {
                        int itemSlot = menu.getConfig().getInt("items." + key + ".slot");
                        if (itemSlot == slot) {
                            List<String> actions = menu.getActions(key);
                            for (String action : actions) {
                                executeAction(player, action);
                            }
                            break;
                        }
                    }
                    return;
                }
            }
        }
    }
    
    private void executeAction(Player player, String action) {
        if (action.startsWith("[SERVER] ")) {
            String server = action.substring(9);
            sendToServer(player, server);
        } else if (action.startsWith("[MENU] ")) {
            String menu = action.substring(7);
            plugin.getMenuManager().openMenu(player, menu);
        } else if (action.startsWith("[COMMAND] ")) {
            String command = action.substring(10);
            player.performCommand(command);
        }
    }
    
    private void sendToServer(Player player, String server) {
        try {
            ByteArrayOutputStream b = new ByteArrayOutputStream();
            DataOutputStream out = new DataOutputStream(b);
            out.writeUTF("Connect");
            out.writeUTF(server);
            player.sendPluginMessage(plugin, "BungeeCord", b.toByteArray());
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}

