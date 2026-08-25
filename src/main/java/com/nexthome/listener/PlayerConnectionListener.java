package com.nexthome.listener;

import com.nexthome.NextHome;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerQuitEvent;

/**
 * Handles asynchronous data loading on player join and cache cleanup on player quit.
 */
public class PlayerConnectionListener implements Listener {

    private final NextHome plugin;

    public PlayerConnectionListener(NextHome plugin) {
        this.plugin = plugin;
    }

    @EventHandler(priority = EventPriority.MONITOR)
    public void onPlayerJoin(PlayerJoinEvent event) {
        Player player = event.getPlayer();
        plugin.getHomeManager().loadPlayerHomes(player.getUniqueId());
    }

    @EventHandler(priority = EventPriority.MONITOR)
    public void onPlayerQuit(PlayerQuitEvent event) {
        Player player = event.getPlayer();
        plugin.getWarmupManager().cancelWarmup(player.getUniqueId(), false);
        plugin.getHomeManager().unloadPlayerHomes(player.getUniqueId());
        plugin.getCooldownManager().clearCooldown(player.getUniqueId());
    }
}
