package dev.axto.cumhub.manager;

import dev.axto.cumhub.CumHUB;
import dev.axto.cumhub.profile.Profile;
import org.bukkit.entity.Player;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class ProfileManager {
    
    private final CumHUB plugin;
    private final Map<UUID, Profile> profiles;
    
    public ProfileManager(CumHUB plugin) {
        this.plugin = plugin;
        this.profiles = new HashMap<>();
    }
    
    public Profile getProfile(Player player) {
        return profiles.computeIfAbsent(player.getUniqueId(), uuid -> new Profile(player.getUniqueId()));
    }
    
    public Profile getProfile(UUID uuid) {
        return profiles.get(uuid);
    }
    
    public void removeProfile(UUID uuid) {
        Profile profile = profiles.remove(uuid);
        if (profile != null) {
            profile.save(plugin);
        }
    }
    
    public void saveAll() {
        profiles.values().forEach(profile -> profile.save(plugin));
    }
}

