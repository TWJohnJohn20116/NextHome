package com.nexthome.listener;

import com.nexthome.NextHome;
import com.nexthome.i18n.MessageKey;
import com.nexthome.model.PendingChatInput;
import com.nexthome.util.SoundEffectUtil;
import io.papermc.paper.event.player.AsyncChatEvent;
import net.kyori.adventure.text.serializer.plain.PlainTextComponentSerializer;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.player.AsyncPlayerChatEvent;

/**
 * Intercepts chat messages when a player is prompted to enter a home name or rename.
 */
public class ChatInputListener implements Listener {

    private final NextHome plugin;

    public ChatInputListener(NextHome plugin) {
        this.plugin = plugin;
    }

    @EventHandler(priority = EventPriority.LOWEST)
    public void onPaperChat(AsyncChatEvent event) {
        Player player = event.getPlayer();
        PendingChatInput session = plugin.getHomeManager().getPendingChatInput(player.getUniqueId());
        if (session != null) {
            event.setCancelled(true);
            String message = PlainTextComponentSerializer.plainText().serialize(event.message()).trim();
            handleInput(player, session, message);
        }
    }

    @EventHandler(priority = EventPriority.LOWEST)
    public void onLegacyChat(AsyncPlayerChatEvent event) {
        Player player = event.getPlayer();
        PendingChatInput session = plugin.getHomeManager().getPendingChatInput(player.getUniqueId());
        if (session != null) {
            event.setCancelled(true);
            String message = event.getMessage().trim();
            handleInput(player, session, message);
        }
    }

    private void handleInput(Player player, PendingChatInput session, String message) {
        plugin.getHomeManager().removePendingChatInput(player.getUniqueId());

        if ("cancel".equalsIgnoreCase(message) || "取消".equalsIgnoreCase(message) || "/cancel".equalsIgnoreCase(message)) {
            session.cancel();
            return;
        }

        if (!isValidHomeName(message)) {
            plugin.getLocaleManager().sendMessage(player, MessageKey.HOME_INVALID_NAME);
            SoundEffectUtil.playError(plugin, player);
            return;
        }

        plugin.getTaskScheduler().runEntity(player, taskWrapper -> {
            session.complete(message);
        });
    }

    private boolean isValidHomeName(String name) {
        return name != null && name.matches("^[a-zA-Z0-9_\\u4e00-\\u9fa5]{1,24}$");
    }
}
