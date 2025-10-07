package dev.axto.cumhub.menu;

import dev.axto.cumhub.CumHUB;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

import java.util.List;
import java.util.stream.Collectors;

public class Menu {
    
    private final CumHUB plugin;
    private final String name;
    private final FileConfiguration config;
    
    public Menu(CumHUB plugin, String name) {
        this.plugin = plugin;
        this.name = name;
        this.config = plugin.getConfigManager().getConfig(name);
    }
    
    public void open(Player player) {
        String title = config.getString("title", "Menu").replace("&", "§");
        int size = config.getInt("size", 27);
        
        Inventory inventory = Bukkit.createInventory(null, size, title);
        
        ConfigurationSection items = config.getConfigurationSection("items");
        if (items != null) {
            for (String key : items.getKeys(false)) {
                ConfigurationSection item = items.getConfigurationSection(key);
                if (item == null) continue;
                
                int slot = item.getInt("slot", 0);
                Material material = Material.getMaterial(item.getString("material", "STONE"));
                int amount = item.getInt("amount", 1);
                String itemName = item.getString("name", "");
                List<String> lore = item.getStringList("lore");
                
                ItemStack itemStack = new ItemStack(material, amount);
                ItemMeta meta = itemStack.getItemMeta();
                if (meta != null) {
                    meta.setDisplayName(itemName.replace("&", "§"));
                    meta.setLore(lore.stream().map(s -> s.replace("&", "§")).collect(Collectors.toList()));
                    itemStack.setItemMeta(meta);
                }
                
                inventory.setItem(slot, itemStack);
            }
        }
        
        player.openInventory(inventory);
    }
    
    public String getName() {
        return name;
    }
    
    public FileConfiguration getConfig() {
        return config;
    }
    
    public List<String> getActions(String itemKey) {
        return config.getStringList("items." + itemKey + ".actions");
    }
}

