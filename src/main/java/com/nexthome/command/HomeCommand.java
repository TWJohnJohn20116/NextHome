package com.nexthome.command;

import com.nexthome.NextHome;
import com.nexthome.i18n.LocaleManager;
import com.nexthome.i18n.MessageKey;
import com.nexthome.model.Home;
import com.nexthome.platform.java.HomeListGui;
import com.nexthome.util.SoundEffectUtil;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.bukkit.entity.Player;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.List;

/**
 * Command /home [name] - opens visual home GUI or teleports to home.
 */
public class HomeCommand implements CommandExecutor, TabCompleter {

    private final NextHome plugin;

    public HomeCommand(NextHome plugin) {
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

        Collection<Home> playerHomes = plugin.getHomeManager().getHomes(player.getUniqueId());

        // 1. No arguments given
        if (args.length == 0) {
            if (playerHomes.isEmpty()) {
                // If Bedrock, open set home form; if Java with Dialog, open dialog, else notify
                if (plugin.getFloodgateHook().isBedrockPlayer(player)) {
                    plugin.getBedrockFormHandler().openSetHomeForm(player);
                } else if (plugin.getJavaDialogHandler() != null && plugin.getJavaDialogHandler().isNativeDialogSupported()) {
                    plugin.getJavaDialogHandler().openHomeListDialog(player);
                } else {
                    plugin.getLocaleManager().sendMessage(player, MessageKey.NO_HOMES_SET);
                    SoundEffectUtil.playError(plugin, player);
                }
                return true;
            }

            // Single home direct teleport check
            if (playerHomes.size() == 1 && !plugin.getConfigManager().isOpenGuiOnSingleHome()) {
                Home singleHome = playerHomes.iterator().next();
                plugin.getTeleportEngine().teleportToHome(player, singleHome, null);
                return true;
            }

            // Open dual-platform UI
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

        // 2. Argument given: /home <name>
        String homeName = args[0];
        Home targetHome = plugin.getHomeManager().getHome(player.getUniqueId(), homeName);
        if (targetHome == null) {
            plugin.getLocaleManager().sendMessage(player, MessageKey.HOME_NOT_FOUND, LocaleManager.p("home", homeName));
            SoundEffectUtil.playError(plugin, player);
            return true;
        }

        plugin.getTeleportEngine().teleportToHome(player, targetHome, null);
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
