package com.nexthome.manager;

import com.nexthome.NextHome;
import org.bukkit.entity.Player;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Manages player teleportation cooldown timers and bypass permissions.
 */
public class CooldownManager {

    private final NextHome plugin;
    private final Map<UUID, Long> cooldowns = new ConcurrentHashMap<>();

    public CooldownManager(NextHome plugin) {
        this.plugin = plugin;
    }

    public boolean isOnCooldown(Player player) {
        if (player == null || player.isOp() || player.hasPermission("nexthome.bypass.cooldown") || player.hasPermission("nexthome.admin")) {
            return false;
        }

        Long expireTime = cooldowns.get(player.getUniqueId());
        if (expireTime == null) {
            return false;
        }

        if (System.currentTimeMillis() >= expireTime) {
            cooldowns.remove(player.getUniqueId());
            return false;
        }

        return true;
    }

    public long getRemainingSeconds(Player player) {
        if (player == null) return 0;
        Long expireTime = cooldowns.get(player.getUniqueId());
        if (expireTime == null) return 0;

        long remaining = (expireTime - System.currentTimeMillis() + 999) / 1000L;
        return Math.max(0, remaining);
    }

    public void applyCooldown(Player player) {
        if (player == null || player.isOp() || player.hasPermission("nexthome.bypass.cooldown") || player.hasPermission("nexthome.admin")) {
            return;
        }

        int seconds = plugin.getConfigManager().getCooldownSeconds();
        if (seconds > 0) {
            cooldowns.put(player.getUniqueId(), System.currentTimeMillis() + (seconds * 1000L));
        }
    }

    public void clearCooldown(UUID uuid) {
        if (uuid != null) {
            cooldowns.remove(uuid);
        }
    }
}
