package dev.axto.cumhub.manager;

import dev.axto.cumhub.CumHUB;
import dev.axto.cumhub.timer.Timer;
import org.bukkit.scheduler.BukkitTask;

import java.util.ArrayList;
import java.util.List;

public class TimerManager {
    
    private final CumHUB plugin;
    private final List<Timer> timers;
    private BukkitTask updateTask;
    
    public TimerManager(CumHUB plugin) {
        this.plugin = plugin;
        this.timers = new ArrayList<>();
        
        loadTimers();
        startUpdateTask();
    }
    
    private void loadTimers() {
        // Load timers from config
    }
    
    private void startUpdateTask() {
        updateTask = plugin.getServer().getScheduler().runTaskTimer(plugin, this::updateTimers, 0L, 20L);
    }
    
    private void updateTimers() {
        timers.removeIf(Timer::isFinished);
    }
    
    public void addTimer(Timer timer) {
        timers.add(timer);
        saveTimers();
    }
    
    public void removeTimer(String text) {
        timers.removeIf(timer -> timer.getText().contains(text));
        saveTimers();
    }
    
    public void removeAllTimers() {
        timers.clear();
        saveTimers();
    }
    
    public void pauseTimer(String text, boolean paused) {
        timers.stream()
            .filter(timer -> timer.getText().contains(text))
            .forEach(timer -> timer.setPaused(paused));
    }
    
    public List<Timer> getTimers() {
        return new ArrayList<>(timers);
    }
    
    private void saveTimers() {
        // Save timers to config
    }
    
    public void shutdown() {
        if (updateTask != null) {
            updateTask.cancel();
        }
        saveTimers();
    }
}

