package dev.axto.cumhub.scoreboard;

import dev.axto.cumhub.CumHUB;
import dev.axto.cumhub.timer.Timer;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.scheduler.BukkitTask;
import org.bukkit.scoreboard.DisplaySlot;
import org.bukkit.scoreboard.Objective;
import org.bukkit.scoreboard.Scoreboard;
import org.bukkit.scoreboard.Team;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class ScoreboardManager {
    
    private final CumHUB plugin;
    private BukkitTask updateTask;
    private final Map<String, Integer> serverPlayerCounts;
    
    public ScoreboardManager(CumHUB plugin) {
        this.plugin = plugin;
        this.serverPlayerCounts = new HashMap<>();
        
        if (plugin.getConfigManager().getConfig("scoreboard").getBoolean("scoreboard.enabled", true)) {
            startUpdateTask();
        }
    }
    
    private void startUpdateTask() {
        int ticks = plugin.getConfigManager().getConfig("scoreboard").getInt("scoreboard.update-ticks", 2);
        updateTask = plugin.getServer().getScheduler().runTaskTimer(plugin, this::updateScoreboards, 0L, ticks);
    }
    
    private void updateScoreboards() {
        for (Player player : Bukkit.getOnlinePlayers()) {
            updateScoreboard(player);
        }
    }
    
    public void updateScoreboard(Player player) {
        Scoreboard scoreboard = Bukkit.getScoreboardManager().getNewScoreboard();
        Objective objective = scoreboard.registerNewObjective("cumhub", "dummy");
        
        String title = plugin.getConfigManager().getConfig("scoreboard").getString("scoreboard.title", "&e&lCumHUB");
        objective.setDisplayName(title.replace("&", "§"));
        objective.setDisplaySlot(DisplaySlot.SIDEBAR);
        
        List<String> lines = plugin.getConfigManager().getConfig("scoreboard").getStringList("scoreboard.lines");
        List<String> processedLines = new ArrayList<>();
        
        // Process lines with display conditions and timer lines
        for (String line : lines) {
            if (line.contains("%timer_lines%")) {
                // Replace with actual timer lines
                List<Timer> timers = plugin.getTimerManager().getTimers();
                if (!timers.isEmpty()) {
                    String timerFormat = plugin.getConfigManager().getConfig("scoreboard").getString("scoreboard.timer.line", "%text%&7: &f%timer%");
                    for (Timer timer : timers) {
                        String timerLine = timerFormat
                            .replace("%text%", timer.getText())
                            .replace("%timer%", timer.getFormattedTime());
                        processedLines.add(timerLine);
                    }
                }
            } else {
                // Check for display conditions
                if (line.contains("<display=")) {
                    String[] parts = line.split("<display=");
                    String content = parts[0];
                    String condition = parts[1].replace(">", "");
                    
                    // Evaluate condition
                    boolean shouldDisplay = evaluateCondition(player, condition);
                    if (shouldDisplay) {
                        processedLines.add(content);
                    }
                } else {
                    processedLines.add(line);
                }
            }
        }
        
        // Replace placeholders and set scores
        // Start from processedLines.size() to show lines from bottom to top
        int score = processedLines.size() - 1;
        int lineNum = 0;
        
        for (String line : processedLines) {
            line = replacePlaceholders(player, line);
            line = line.replace("&", "§");
            
            // Split line into prefix, entry, and suffix (respecting 16 char limits for 1.8)
            String prefix = "";
            String entry;
            String suffix = "";
            
            if (line.length() <= 16) {
                // Line fits in entry alone
                entry = line;
            } else if (line.length() <= 32) {
                // Line fits in prefix + entry
                prefix = line.substring(0, 16);
                entry = line.substring(16);
            } else {
                // Line needs prefix + entry + suffix
                prefix = line.substring(0, 16);
                int suffixStart = Math.min(line.length(), 32);
                entry = line.substring(16, suffixStart);
                if (line.length() > 32) {
                    suffix = line.substring(32, Math.min(line.length(), 48));
                }
            }
            
            // Create unique entry name that won't conflict
            String entryName;
            if (entry.length() > 0) {
                entryName = entry;
            } else {
                // Fallback to color codes for unique entries
                entryName = "§" + Integer.toHexString(lineNum) + "§r";
            }
            
            // Ensure entry name is max 16 chars
            if (entryName.length() > 16) {
                entryName = entryName.substring(0, 16);
            }
            
            Team team = scoreboard.registerNewTeam("team_" + lineNum);
            team.addEntry(entryName);
            
            if (prefix.length() > 0) {
                team.setPrefix(prefix);
            }
            if (suffix.length() > 0) {
                team.setSuffix(suffix);
            }
            
            objective.getScore(entryName).setScore(score--);
            lineNum++;
        }
        
        player.setScoreboard(scoreboard);
    }
    
    private boolean evaluateCondition(Player player, String condition) {
        // Remove ! for negation
        boolean negate = condition.startsWith("!");
        if (negate) {
            condition = condition.substring(1);
        }
        
        boolean result = false;
        
        if (condition.equals("%is_queued%")) {
            result = plugin.getQueueManager().isInQueue(player);
        } else if (condition.equals("%is_any_timer%")) {
            result = !plugin.getTimerManager().getTimers().isEmpty();
        }
        
        return negate ? !result : result;
    }
    
    private String replacePlaceholders(Player player, String text) {
        text = text.replace("%player%", player.getName());
        
        // Bungee placeholders
        text = text.replace("%bungee_total%", String.valueOf(Bukkit.getOnlinePlayers().size()));
        text = text.replace("%bungee_Lobby%", String.valueOf(Bukkit.getOnlinePlayers().size()));
        text = text.replace("%bungee_Practice%", getServerCount("Practice"));
        text = text.replace("%bungee_KitPvP%", getServerCount("KitPvP"));
        text = text.replace("%bungee_Survival%", getServerCount("Survival"));
        text = text.replace("%in_queues%", String.valueOf(plugin.getQueueManager().getTotalInQueues()));
        
        // Queue placeholders
        if (plugin.getQueueManager().isInQueue(player)) {
            dev.axto.cumhub.queue.Queue queue = plugin.getQueueManager().getPlayerQueue(player);
            text = text.replace("%queue_server%", queue.getServerName());
            text = text.replace("%queue_position%", String.valueOf(queue.getPosition(player)));
            text = text.replace("%queue_total%", String.valueOf(queue.size()));
            text = text.replace("%is_queued%", "true");
        } else {
            text = text.replace("%queue_server%", "");
            text = text.replace("%queue_position%", "0");
            text = text.replace("%queue_total%", "0");
            text = text.replace("%is_queued%", "false");
        }
        
        // Parkour placeholders
        dev.axto.cumhub.profile.Profile profile = plugin.getProfileManager().getProfile(player);
        if (profile != null) {
            if (profile.isInParkour()) {
                long time = System.currentTimeMillis() - profile.getParkourStartTime();
                text = text.replace("%parkour_time%", formatTime(time));
            } else {
                text = text.replace("%parkour_time%", plugin.getConfigManager().getConfig("messages")
                    .getString("parkour.placeholders.not-started", "&fNon iniziato").replace("&", "§"));
            }
            
            if (profile.getParkourBestTime() > 0) {
                text = text.replace("%parkour_besttime%", formatTime(profile.getParkourBestTime()));
            } else {
                text = text.replace("%parkour_besttime%", "N/A");
            }
        }
        
        return text;
    }
    
    private String getServerCount(String server) {
        return serverPlayerCounts.getOrDefault(server, 0).toString();
    }
    
    public void setServerCount(String server, int count) {
        serverPlayerCounts.put(server, count);
    }
    
    private String formatTime(long millis) {
        long seconds = millis / 1000;
        long minutes = seconds / 60;
        long hours = minutes / 60;
        
        return String.format("%02d:%02d:%02d", hours, minutes % 60, seconds % 60);
    }
    
    public void shutdown() {
        if (updateTask != null) {
            updateTask.cancel();
        }
    }
}

