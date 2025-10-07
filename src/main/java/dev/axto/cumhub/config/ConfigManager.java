package dev.axto.cumhub.config;

import dev.axto.cumhub.CumHUB;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.configuration.file.YamlConfiguration;

import java.io.File;
import java.util.HashMap;
import java.util.Map;

public class ConfigManager {
    
    private final CumHUB plugin;
    private final Map<String, FileConfiguration> configs;
    
    public ConfigManager(CumHUB plugin) {
        this.plugin = plugin;
        this.configs = new HashMap<>();
    }
    
    public void loadConfigs() {
        saveDefaultConfig("config.yml");
        saveDefaultConfig("messaggi.yml");
        saveDefaultConfig("backend.yml");
        saveDefaultConfig("scoreboard.yml");
        saveDefaultConfig("tab.yml");
        saveDefaultConfig("locations.yml");
        saveDefaultConfig("profiles.yml");
        saveDefaultConfig("timers.yml");
        saveDefaultConfig("hotbar.yml");
        saveDefaultConfig("menus/selector.yml");
        
        configs.put("config", loadConfig("config.yml"));
        configs.put("messages", loadConfig("messaggi.yml"));
        configs.put("backend", loadConfig("backend.yml"));
        configs.put("scoreboard", loadConfig("scoreboard.yml"));
        configs.put("tab", loadConfig("tab.yml"));
        configs.put("locations", loadConfig("locations.yml"));
        configs.put("profiles", loadConfig("profiles.yml"));
        configs.put("timers", loadConfig("timers.yml"));
        configs.put("hotbar", loadConfig("hotbar.yml"));
        configs.put("selector", loadConfig("menus/selector.yml"));
    }
    
    private void saveDefaultConfig(String path) {
        File file = new File(plugin.getDataFolder(), path);
        if (!file.exists()) {
            plugin.saveResource(path, false);
        }
    }
    
    private FileConfiguration loadConfig(String path) {
        File file = new File(plugin.getDataFolder(), path);
        return YamlConfiguration.loadConfiguration(file);
    }
    
    public FileConfiguration getConfig(String name) {
        return configs.getOrDefault(name, plugin.getConfig());
    }
    
    public void reloadConfigs() {
        configs.clear();
        loadConfigs();
    }
    
    public void saveConfig(String name, FileConfiguration config) {
        try {
            File file = new File(plugin.getDataFolder(), name + ".yml");
            config.save(file);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}

