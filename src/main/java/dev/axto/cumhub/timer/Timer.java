package dev.axto.cumhub.timer;

public class Timer {
    
    private final String text;
    private final long endTime;
    private boolean paused;
    private long pausedTime;
    
    public Timer(String text, long duration) {
        this.text = text;
        this.endTime = System.currentTimeMillis() + duration;
        this.paused = false;
    }
    
    public String getText() {
        return text;
    }
    
    public long getEndTime() {
        return endTime;
    }
    
    public boolean isPaused() {
        return paused;
    }
    
    public void setPaused(boolean paused) {
        this.paused = paused;
        if (paused) {
            pausedTime = System.currentTimeMillis();
        }
    }
    
    public boolean isFinished() {
        return !paused && System.currentTimeMillis() >= endTime;
    }
    
    public String getFormattedTime() {
        if (paused) {
            return "PAUSED";
        }
        
        long remaining = endTime - System.currentTimeMillis();
        if (remaining <= 0) {
            return "00:00:00";
        }
        
        long hours = remaining / 3600000;
        long minutes = (remaining % 3600000) / 60000;
        long seconds = (remaining % 60000) / 1000;
        
        return String.format("%02d:%02d:%02d", hours, minutes, seconds);
    }
}

