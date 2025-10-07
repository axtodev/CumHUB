package dev.axto.cumhub.manager;

import dev.axto.cumhub.CumHUB;
import org.bukkit.Material;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

import java.util.List;
import java.util.stream.Collectors;

public class HotbarManager {
    
    private final CumHUB plugin;
    
    public HotbarManager(CumHUB plugin) {
        this.plugin = plugin;
    }
    
    public void giveHotbar(Player player) {
        player.getInventory().clear();
        
        ConfigurationSection items = plugin.getConfigManager().getConfig("hotbar").getConfigurationSection("hotbar.items");
        if (items == null) return;
        
        for (String key : items.getKeys(false)) {
            ConfigurationSection item = items.getConfigurationSection(key);
            if (item == null) continue;
            
            int slot = item.getInt("slot", 0);
            String materialName = item.getString("material", "STONE");
            Material material = Material.getMaterial(materialName);
            
            // Skip if material is invalid
            if (material == null) {
                plugin.getLogger().warning("Invalid material '" + materialName + "' in hotbar config for item '" + key + "'");
                continue;
            }
            
            int amount = item.getInt("amount", 1);
            String name = item.getString("name", "");
            List<String> lore = item.getStringList("lore");
            
            ItemStack itemStack = new ItemStack(material, amount);
            ItemMeta meta = itemStack.getItemMeta();
            if (meta != null) {
                meta.setDisplayName(name.replace("&", "§"));
                meta.setLore(lore.stream().map(s -> s.replace("&", "§")).collect(Collectors.toList()));
                itemStack.setItemMeta(meta);
            }
            
            player.getInventory().setItem(slot, itemStack);
        }
        
        player.updateInventory();
    }
}

