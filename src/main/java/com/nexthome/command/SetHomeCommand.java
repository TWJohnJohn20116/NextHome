package com.nexthome.command;

import com.nexthome.NextHome;
import com.nexthome.i18n.LocaleManager;
import com.nexthome.i18n.MessageKey;
import com.nexthome.model.Home;
import com.nexthome.util.SoundEffectUtil;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.bukkit.entity.Player;

import java.util.Collections;
import java.util.List;

/**
 * Command /sethome [name] - creates or updates a home at player's current location.
 */
public class SetHomeCommand implements CommandExecutor, TabCompleter {

    private final NextHome plugin;

    public SetHomeCommand(NextHome plugin) {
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

        // Bedrock Edition without arguments pops up CustomForm
        if (args.length == 0 && plugin.getFloodgateHook().isBedrockPlayer(player)) {
            plugin.getBedrockFormHandler().openSetHomeForm(player);
            return true;
        }

        String homeName = (args.length > 0) ? args[0].trim() : "home";

        if (!isValidHomeName(homeName)) {
            plugin.getLocaleManager().sendMessage(player, MessageKey.HOME_INVALID_NAME);
            SoundEffectUtil.playError(plugin, player);
            return true;
        }

        int currentCount = plugin.getHomeManager().getHomeCount(player.getUniqueId());
        int maxHomes = plugin.getLimitManager().getMaxHomes(player);
        Home existing = plugin.getHomeManager().getHome(player.getUniqueId(), homeName);

        if (existing == null && currentCount >= maxHomes) {
            plugin.getLocaleManager().sendMessage(player, MessageKey.HOME_LIMIT_REACHED, LocaleManager.p("max", maxHomes));
            SoundEffectUtil.playError(plugin, player);
            return true;
        }

        if (existing != null) {
            // Update existing home coordinates
            plugin.getHomeManager().updateHomeLocation(player.getUniqueId(), homeName, player.getLocation());
            plugin.getLocaleManager().sendMessage(player, MessageKey.HOME_UPDATED, LocaleManager.p("home", homeName));
            SoundEffectUtil.playSuccess(plugin, player);
        } else {
            // Create new home
            Home newHome = Home.fromLocation(player.getUniqueId(), homeName, player.getLocation(), plugin.getConfigManager().getDefaultHomeIcon());
            plugin.getHomeManager().setHome(newHome);
            plugin.getLocaleManager().sendMessage(player, MessageKey.HOME_CREATED, LocaleManager.p("home", homeName));
            SoundEffectUtil.playSuccess(plugin, player);
        }

        return true;
    }

    private boolean isValidHomeName(String name) {
        return name != null && name.matches("^[a-zA-Z0-9_\\u4e00-\\u9fa5]{1,24}$");
    }

    @Override
    public List<String> onTabComplete(CommandSender sender, Command command, String alias, String[] args) {
        return Collections.emptyList();
    }
}
