package com.nexthome.util;

import com.nexthome.NextHome;
import org.bukkit.Sound;
import org.bukkit.entity.Player;

/**
 * Utility for playing UI sounds and teleportation feedback.
 */
public class SoundEffectUtil {

    public static void playCountdownTick(NextHome plugin, Player player) {
        if (!plugin.getConfigManager().isSoundsEnabled() || player == null) return;
        playSound(player, Sound.BLOCK_NOTE_BLOCK_PLING, 0.7f, 1.2f);
    }

    public static void playTeleportSuccess(NextHome plugin, Player player) {
        if (!plugin.getConfigManager().isSoundsEnabled() || player == null) return;
        playSound(player, Sound.ENTITY_ENDERMAN_TELEPORT, 1.0f, 1.0f);
    }

    public static void playTeleportCancelled(NextHome plugin, Player player) {
        if (!plugin.getConfigManager().isSoundsEnabled() || player == null) return;
        playSound(player, Sound.ENTITY_VILLAGER_NO, 1.0f, 0.8f);
    }

    public static void playButtonClick(NextHome plugin, Player player) {
        if (!plugin.getConfigManager().isSoundsEnabled() || player == null) return;
        playSound(player, Sound.UI_BUTTON_CLICK, 0.6f, 1.0f);
    }

    public static void playSuccess(NextHome plugin, Player player) {
        if (!plugin.getConfigManager().isSoundsEnabled() || player == null) return;
        playSound(player, Sound.ENTITY_PLAYER_LEVELUP, 0.6f, 1.5f);
    }

    public static void playError(NextHome plugin, Player player) {
        if (!plugin.getConfigManager().isSoundsEnabled() || player == null) return;
        playSound(player, Sound.BLOCK_ANVIL_LAND, 0.4f, 0.7f);
    }

    private static void playSound(Player player, Sound sound, float volume, float pitch) {
        try {
            player.playSound(player.getLocation(), sound, volume, pitch);
        } catch (Throwable ignored) {}
    }
}
