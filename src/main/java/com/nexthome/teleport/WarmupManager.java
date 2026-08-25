package com.nexthome.teleport;

import com.nexthome.NextHome;
import com.nexthome.i18n.LocaleManager;
import com.nexthome.i18n.MessageKey;
import com.nexthome.scheduler.ScheduledTaskWrapper;
import com.nexthome.util.SoundEffectUtil;
import org.bukkit.Location;
import org.bukkit.Particle;
import org.bukkit.entity.Player;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * Manages player teleportation warmup countdowns, movement checks, OP bypasses, and countdown restarts.
 */
public class WarmupManager {

    private final NextHome plugin;
    private final Map<UUID, WarmupSession> activeSessions = new ConcurrentHashMap<>();

    public WarmupManager(NextHome plugin) {
        this.plugin = plugin;
    }

    /**
     * Starts a warmup session for a teleporting player.
     *
     * @param player the player
     * @param warmupSeconds duration in seconds
     * @param onComplete action to execute on completion
     */
    public void startWarmup(Player player, int warmupSeconds, Runnable onComplete) {
        if (player == null) return;
        UUID uuid = player.getUniqueId();

        cancelWarmup(uuid, false);

        // OP or bypass permission skips warmup completely (0s instant teleport)
        if (warmupSeconds <= 0 || player.isOp() || player.hasPermission("nexthome.bypass.warmup") || player.hasPermission("nexthome.admin")) {
            onComplete.run();
            return;
        }

        Location startLoc = player.getLocation().clone();
        AtomicInteger remaining = new AtomicInteger(warmupSeconds);

        plugin.getLocaleManager().sendMessage(player, MessageKey.WARMUP_COUNTDOWN, LocaleManager.p("seconds", warmupSeconds));
        SoundEffectUtil.playCountdownTick(plugin, player);

        ScheduledTaskWrapper task = plugin.getTaskScheduler().runEntityRepeating(player, taskWrapper -> {
            if (!player.isOnline()) {
                cancelWarmup(uuid, false);
                return;
            }

            int sec = remaining.decrementAndGet();
            if (sec > 0) {
                plugin.getLocaleManager().sendActionBar(player, MessageKey.WARMUP_ACTIONBAR, LocaleManager.p("seconds", sec));
                SoundEffectUtil.playCountdownTick(plugin, player);

                if (plugin.getConfigManager().isParticlesEnabled()) {
                    try {
                        Particle particle = Particle.valueOf(plugin.getConfigManager().getWarmupParticle().toUpperCase());
                        player.getWorld().spawnParticle(particle, player.getLocation().add(0, 1, 0), 10, 0.3, 0.5, 0.3, 0.05);
                    } catch (IllegalArgumentException ignored) {}
                }
            } else {
                taskWrapper.cancel();
                activeSessions.remove(uuid);
                onComplete.run();
            }
        }, 20L, 20L);

        activeSessions.put(uuid, new WarmupSession(startLoc, task, remaining));
    }

    /**
     * Checks if the player has moved beyond threshold.
     */
    public void checkMovement(Player player, Location to) {
        if (player == null || to == null) return;
        if (!plugin.getConfigManager().isCancelOnMove()) return;

        WarmupSession session = activeSessions.get(player.getUniqueId());
        if (session == null) return;

        double distanceSq;
        if (session.startLocation.getWorld().equals(to.getWorld())) {
            distanceSq = session.startLocation.distanceSquared(to);
        } else {
            distanceSq = Double.MAX_VALUE;
        }

        double threshold = plugin.getConfigManager().getMoveThreshold();
        if (distanceSq > (threshold * threshold)) {
            if (plugin.getConfigManager().isRestartWarmupOnMove()) {
                int resetSeconds = plugin.getConfigManager().getWarmupSeconds();
                session.remaining.set(resetSeconds);
                session.startLocation = to.clone();
                plugin.getLocaleManager().sendMessage(player, MessageKey.WARMUP_RESTARTED_MOVE, LocaleManager.p("seconds", resetSeconds));
                SoundEffectUtil.playCountdownTick(plugin, player);
            } else {
                cancelWarmup(player.getUniqueId(), true);
                plugin.getLocaleManager().sendMessage(player, MessageKey.WARMUP_CANCELLED_MOVE);
                SoundEffectUtil.playTeleportCancelled(plugin, player);
            }
        }
    }

    /**
     * Checks if player takes damage and cancels warmup if configured.
     */
    public void handleDamage(Player player) {
        if (player == null) return;
        if (!plugin.getConfigManager().isCancelOnDamage()) return;

        WarmupSession session = activeSessions.get(player.getUniqueId());
        if (session != null) {
            cancelWarmup(player.getUniqueId(), true);
            plugin.getLocaleManager().sendMessage(player, MessageKey.WARMUP_CANCELLED_DAMAGE);
            SoundEffectUtil.playTeleportCancelled(plugin, player);
        }
    }

    /**
     * Cancels an active warmup session.
     */
    public void cancelWarmup(UUID uuid, boolean notify) {
        WarmupSession session = activeSessions.remove(uuid);
        if (session != null) {
            session.task.cancel();
        }
    }

    public boolean isWarmingUp(UUID uuid) {
        return activeSessions.containsKey(uuid);
    }

    private static class WarmupSession {
        volatile Location startLocation;
        final ScheduledTaskWrapper task;
        final AtomicInteger remaining;

        WarmupSession(Location startLocation, ScheduledTaskWrapper task, AtomicInteger remaining) {
            this.startLocation = startLocation;
            this.task = task;
            this.remaining = remaining;
        }
    }
}
