package com.nexthome.command;

import com.nexthome.NextHome;
import com.nexthome.i18n.LocaleManager;
import com.nexthome.i18n.MessageKey;
import com.nexthome.model.Home;
import com.nexthome.platform.java.ConfirmDeleteGui;
import com.nexthome.platform.java.HomeListGui;
import com.nexthome.util.SoundEffectUtil;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.bukkit.entity.Player;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Command /delhome [name] - deletes an existing home.
 */
public class DelHomeCommand implements CommandExecutor, TabCompleter {

    private final NextHome plugin;

    public DelHomeCommand(NextHome plugin) {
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

        if (args.length == 0) {
            // Open GUI or Bedrock Form
            if (plugin.getFloodgateHook().isBedrockPlayer(player)) {
                plugin.getBedrockFormHandler().openHomesForm(player);
            } else {
                new HomeListGui(plugin, player, 0).open();
            }
            return true;
        }

        String homeName = args[0];
        Home home = plugin.getHomeManager().getHome(player.getUniqueId(), homeName);
        if (home == null) {
            plugin.getLocaleManager().sendMessage(player, MessageKey.HOME_NOT_FOUND, LocaleManager.p("home", homeName));
            SoundEffectUtil.playError(plugin, player);
            return true;
        }

        plugin.getHomeManager().deleteHome(player.getUniqueId(), homeName);
        plugin.getLocaleManager().sendMessage(player, MessageKey.HOME_DELETED, LocaleManager.p("home", homeName));
        SoundEffectUtil.playSuccess(plugin, player);
        return true;
    }

    @Override
    public List<String> onTabComplete(CommandSender sender, Command command, String alias, String[] args) {
        if (!(sender instanceof Player player) || args.length != 1) {
            return Collections.emptyList();
        }

        List<String> results = new ArrayList<>();
        String current = args[0].toLowerCase();
        for (Home home : plugin.getHomeManager().getHomes(player.getUniqueId())) {
            if (home.getName().toLowerCase().startsWith(current)) {
                results.add(home.getName());
            }
        }
        return results;
    }
}
