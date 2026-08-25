package com.nexthome.listener;

import com.nexthome.NextHome;
import org.bukkit.Location;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.event.player.PlayerMoveEvent;

/**
 * Listens for player movement and damage to cancel or restart teleport warmups.
 */
public class WarmupProtectionListener implements Listener {

    private final NextHome plugin;

    public WarmupProtectionListener(NextHome plugin) {
        this.plugin = plugin;
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onPlayerMove(PlayerMoveEvent event) {
        Location from = event.getFrom();
        Location to = event.getTo();

        // Skip head rotation only
        if (to == null || (from.getX() == to.getX() && from.getY() == to.getY() && from.getZ() == to.getZ())) {
            return;
        }

        Player player = event.getPlayer();
        if (plugin.getWarmupManager().isWarmingUp(player.getUniqueId())) {
            plugin.getWarmupManager().checkMovement(player, to);
        }
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onEntityDamage(EntityDamageEvent event) {
        if (event.getEntity() instanceof Player player) {
            if (plugin.getWarmupManager().isWarmingUp(player.getUniqueId())) {
                plugin.getWarmupManager().handleDamage(player);
            }
        }
    }
}
