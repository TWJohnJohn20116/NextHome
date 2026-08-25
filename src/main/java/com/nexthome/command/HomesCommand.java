package com.nexthome.command;

import com.nexthome.NextHome;
import com.nexthome.i18n.MessageKey;
import com.nexthome.platform.java.HomeListGui;
import com.nexthome.util.SoundEffectUtil;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.bukkit.entity.Player;

import java.util.Collections;
import java.util.List;

/**
 * Command /homes - opens home list GUI or Bedrock Form.
 */
public class HomesCommand implements CommandExecutor, TabCompleter {

    private final NextHome plugin;

    public HomesCommand(NextHome plugin) {
        this.plugin = plugin;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!(sender instanceof Player player)) {
            plugin.getLocaleManager().sendMessage(sender, MessageKey.ONLY_PLAYER);
            return true;
        }

        if (!player.hasPermission("nexthome.use")) {
            plugin.getLocaleManager().sendMessage(player, MessageKey.NO_PERMISSION);
            SoundEffectUtil.playError(plugin, player);
            return true;
        }

        if (plugin.getFloodgateHook().isBedrockPlayer(player)) {
            plugin.getBedrockFormHandler().openHomesForm(player);
        } else if (plugin.getJavaDialogHandler() != null && plugin.getJavaDialogHandler().isNativeDialogSupported()) {
            plugin.getJavaDialogHandler().openHomeListDialog(player);
            SoundEffectUtil.playButtonClick(plugin, player);
        } else {
            new HomeListGui(plugin, player, 0).open();
            SoundEffectUtil.playButtonClick(plugin, player);
        }
        return true;
    }

    @Override
    public List<String> onTabComplete(CommandSender sender, Command command, String alias, String[] args) {
        return Collections.emptyList();
    }
}
