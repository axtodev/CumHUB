package dev.axto.cumhub;

import dev.axto.cumhub.command.*;
import dev.axto.cumhub.config.ConfigManager;
import dev.axto.cumhub.listener.*;
import dev.axto.cumhub.manager.*;
import dev.axto.cumhub.scoreboard.ScoreboardManager;
import dev.axto.cumhub.tab.TabManager;
import org.bukkit.Bukkit;
import org.bukkit.plugin.java.JavaPlugin;

public class CumHUB extends JavaPlugin {
    
    private static CumHUB instance;
    
    private ConfigManager configManager;
    private ScoreboardManager scoreboardManager;
    private TabManager tabManager;
    private QueueManager queueManager;
    private TimerManager timerManager;
    private ParkourManager parkourManager;
    private ProfileManager profileManager;
    private HotbarManager hotbarManager;
    private MenuManager menuManager;
    
    @Override
    public void onEnable() {
        instance = this;
        
        // Register BungeeCord channel
        getServer().getMessenger().registerOutgoingPluginChannel(this, "BungeeCord");
        
        // Initialize config manager
        configManager = new ConfigManager(this);
        configManager.loadConfigs();
        
        // Initialize managers
        profileManager = new ProfileManager(this);
        queueManager = new QueueManager(this);
        timerManager = new TimerManager(this);
        parkourManager = new ParkourManager(this);
        hotbarManager = new HotbarManager(this);
        menuManager = new MenuManager(this);
        scoreboardManager = new ScoreboardManager(this);
        tabManager = new TabManager(this);
        
        // Register commands
        registerCommands();
        
        // Register listeners
        registerListeners();
        
        getLogger().info("CumHUB by axtodev abilitato!");
    }
    
    @Override
    public void onDisable() {
        // Unregister BungeeCord channel
        getServer().getMessenger().unregisterOutgoingPluginChannel(this);
        
        if (queueManager != null) {
            queueManager.shutdown();
        }
        if (timerManager != null) {
            timerManager.shutdown();
        }
        if (scoreboardManager != null) {
            scoreboardManager.shutdown();
        }
        if (tabManager != null) {
            tabManager.shutdown();
        }
        
        getLogger().info("CumHUB by axtodev disabilitato!");
    }
    
    private void registerCommands() {
        getCommand("hub").setExecutor(new HubCommand(this));
        getCommand("setspawn").setExecutor(new SetSpawnCommand(this));
        getCommand("fly").setExecutor(new FlyCommand(this));
        getCommand("hideplayers").setExecutor(new HidePlayersCommand(this));
        getCommand("queue").setExecutor(new QueueCommand(this));
        getCommand("timer").setExecutor(new TimerCommand(this));
        getCommand("parkour").setExecutor(new ParkourCommand(this));
        getCommand("parkouradmin").setExecutor(new ParkourAdminCommand(this));
    }
    
    private void registerListeners() {
        Bukkit.getPluginManager().registerEvents(new PlayerJoinListener(this), this);
        Bukkit.getPluginManager().registerEvents(new PlayerQuitListener(this), this);
        Bukkit.getPluginManager().registerEvents(new ChatListener(this), this);
        Bukkit.getPluginManager().registerEvents(new DamageListener(this), this);
        Bukkit.getPluginManager().registerEvents(new InteractListener(this), this);
        Bukkit.getPluginManager().registerEvents(new InventoryListener(this), this);
        Bukkit.getPluginManager().registerEvents(new ParkourListener(this), this);
    }
    
    public static CumHUB getInstance() {
        return instance;
    }
    
    public ConfigManager getConfigManager() {
        return configManager;
    }
    
    public ScoreboardManager getScoreboardManager() {
        return scoreboardManager;
    }
    
    public TabManager getTabManager() {
        return tabManager;
    }
    
    public QueueManager getQueueManager() {
        return queueManager;
    }
    
    public TimerManager getTimerManager() {
        return timerManager;
    }
    
    public ParkourManager getParkourManager() {
        return parkourManager;
    }
    
    public ProfileManager getProfileManager() {
        return profileManager;
    }
    
    public HotbarManager getHotbarManager() {
        return hotbarManager;
    }
    
    public MenuManager getMenuManager() {
        return menuManager;
    }
}

