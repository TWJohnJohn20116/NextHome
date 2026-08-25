package com.nexthome.teleport;

import com.nexthome.NextHome;
import com.nexthome.i18n.LocaleManager;
import com.nexthome.i18n.MessageKey;
import com.nexthome.model.Home;
import com.nexthome.util.SoundEffectUtil;
import org.bukkit.Location;
import org.bukkit.Particle;
import org.bukkit.entity.Player;

import java.util.Optional;

/**
 * Handles safe, asynchronous Folia / Paper teleportation to homes.
 */
public class TeleportEngine {

    private final NextHome plugin;

    public TeleportEngine(NextHome plugin) {
        this.plugin = plugin;
    }

    /**
     * Initiates a safe, warm-up controlled asynchronous teleportation to a home.
     *
     * @param player the player who will be teleported
     * @param home the target home
     * @param onFinish optional callback on finish
     */
    public void teleportToHome(Player player, Home home, Runnable onFinish) {
        if (player == null || home == null || !player.isOnline()) {
            return;
        }

        // 1. Check Cooldown
        if (plugin.getCooldownManager().isOnCooldown(player)) {
            long remaining = plugin.getCooldownManager().getRemainingSeconds(player);
            plugin.getLocaleManager().sendMessage(player, MessageKey.COOLDOWN_ACTIVE, LocaleManager.p("seconds", remaining));
            SoundEffectUtil.playError(plugin, player);
            return;
        }

        Location targetLocation = home.toLocation();
        if (targetLocation == null || targetLocation.getWorld() == null) {
            plugin.getLocaleManager().sendMessage(player, MessageKey.HOME_INVALID_WORLD, LocaleManager.p("world", home.getWorldName()));
            SoundEffectUtil.playError(plugin, player);
            return;
        }

        Location destinationLoc = targetLocation.clone();

        // 2. Destination Safety Check & Execution
        boolean bypassSafety = (player.isOp() || player.hasPermission("nexthome.bypass.safety") || player.hasPermission("nexthome.admin"));
        boolean needSafetyCheck = (plugin.getConfigManager().isCheckDestination() && !bypassSafety);

        java.util.function.Consumer<Location> proceedWithDestination = finalDestination -> {
            int warmupSeconds = plugin.getConfigManager().getWarmupSeconds();
            boolean bypassWarmup = (warmupSeconds <= 0 || player.isOp() 
                    || player.hasPermission("nexthome.bypass.warmup") 
                    || player.hasPermission("nexthome.admin"));

            Runnable doTeleport = () -> {
                if (!player.isOnline()) {
                    return;
                }

                // Cross-region safe Folia async teleport
                player.teleportAsync(finalDestination).thenAccept(success -> {
                    if (Boolean.TRUE.equals(success)) {
                        plugin.getTaskScheduler().runEntity(player, taskWrapper -> {
                            // Sound effect
                            SoundEffectUtil.playTeleportSuccess(plugin, player);

                            // Particle effects
                            if (plugin.getConfigManager().isParticlesEnabled()) {
                                try {
                                    Particle particle = Particle.valueOf(plugin.getConfigManager().getTeleportParticle().toUpperCase());
                                    int count = plugin.getConfigManager().getParticleCount();
                                    player.getWorld().spawnParticle(particle, player.getLocation().add(0, 1, 0), count, 0.5, 0.8, 0.5, 0.1);
                                } catch (IllegalArgumentException ignored) {}
                            }

                            // Cooldown (OP bypasses automatically)
                            plugin.getCooldownManager().applyCooldown(player);

                            // Message
                            plugin.getLocaleManager().sendMessage(player, MessageKey.HOME_TELEPORT_SUCCESS, LocaleManager.p("home", home.getName()));

                            if (onFinish != null) {
                                onFinish.run();
                            }
                        });
                    }
                });
            };

            // 3. Warmup or Instant Teleportation
            if (bypassWarmup) {
                doTeleport.run();
            } else {
                plugin.getWarmupManager().startWarmup(player, warmupSeconds, doTeleport);
            }
        };

        if (needSafetyCheck) {
            plugin.getSafeLocationFinder().findSafeLocationAsync(destinationLoc).thenAccept(safeOpt -> {
                plugin.getTaskScheduler().runEntity(player, taskWrapper -> {
                    if (!player.isOnline()) return;

                    Location finalLoc = destinationLoc;
                    if (safeOpt.isEmpty()) {
                        if (plugin.getConfigManager().isPreventUnsafeTeleport()) {
                            plugin.getLocaleManager().sendMessage(player, MessageKey.UNSAFE_LOCATION_CANCELLED);
                            SoundEffectUtil.playTeleportCancelled(plugin, player);
                            return;
                        }
                    } else {
                        Location safeLoc = safeOpt.get();
                        if (!safeLoc.equals(destinationLoc)) {
                            finalLoc = safeLoc;
                            plugin.getLocaleManager().sendMessage(player, MessageKey.UNSAFE_LOCATION_WARNING);
                        }
                    }

                    proceedWithDestination.accept(finalLoc);
                });
            });
        } else {
            proceedWithDestination.accept(destinationLoc);
        }
    }
}
