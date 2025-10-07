package dev.axto.cumhub.manager;

import dev.axto.cumhub.CumHUB;
import dev.axto.cumhub.menu.Menu;
import org.bukkit.entity.Player;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class MenuManager {
    
    private final CumHUB plugin;
    private final Map<String, Menu> menus;
    
    public MenuManager(CumHUB plugin) {
        this.plugin = plugin;
        this.menus = new HashMap<>();
        
        loadMenus();
    }
    
    private void loadMenus() {
        List<String> menuList = plugin.getConfigManager().getConfig("config").getStringList("menus.list");
        for (String menuName : menuList) {
            menus.put(menuName, new Menu(plugin, menuName));
        }
    }
    
    public void openMenu(Player player, String menuName) {
        Menu menu = menus.get(menuName);
        if (menu != null) {
            menu.open(player);
        }
    }
    
    public Menu getMenu(String name) {
        return menus.get(name);
    }
}

