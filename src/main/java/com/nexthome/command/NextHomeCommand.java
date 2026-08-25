package com.nexthome.command;

import com.nexthome.NextHome;
import com.nexthome.i18n.LocaleManager;
import com.nexthome.i18n.MessageKey;
import com.nexthome.model.Home;
import com.nexthome.util.SoundEffectUtil;
import org.bukkit.Bukkit;
import org.bukkit.OfflinePlayer;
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
 * Admin management command /nexthome [reload|list|delete|tp].
 */
public class NextHomeCommand implements CommandExecutor, TabCompleter {

    private final NextHome plugin;

    public NextHomeCommand(NextHome plugin) {
        this.plugin = plugin;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        // Player Dialog bridge handler (requires nexthome.use)
        if (args.length >= 1 && "dialog".equalsIgnoreCase(args[0])) {
            if (!(sender instanceof Player player)) {
                plugin.getLocaleManager().sendMessage(sender, MessageKey.ONLY_PLAYER);
                return true;
            }
            if (!player.hasPermission("nexthome.use")) {
                plugin.getLocaleManager().sendMessage(player, MessageKey.NO_PERMISSION);
                return true;
            }
            handleDialogSubcommand(player, args);
            return true;
        }

        if (!sender.hasPermission("nexthome.admin")) {
            plugin.getLocaleManager().sendMessage(sender, MessageKey.NO_PERMISSION);
            return true;
        }

        if (args.length == 0 || "help".equalsIgnoreCase(args[0])) {
            sender.sendMessage("§8§m----------------§r §a§lNextHome Admin§r §8§m----------------");
            sender.sendMessage("§e/nexthome reload §7- 重新載入設定與語言檔");
            sender.sendMessage("§e/nexthome import huskhomes [檔案路徑] §7- 從 HuskHomes 匯入家園數據");
            sender.sendMessage("§e/nexthome list <玩家> §7- 查詢指定玩家的家園列表");
            sender.sendMessage("§e/nexthome delete <玩家> <家園名> §7- 強制刪除玩家家園");
            sender.sendMessage("§e/nexthome tp <玩家> <家園名> §7- 強制傳送至玩家家園");
            sender.sendMessage("§8§m------------------------------------------------");
            return true;
        }

        String sub = args[0].toLowerCase();

        // 1. /nexthome reload
        if ("reload".equals(sub)) {
            plugin.reloadAll();
            plugin.getLocaleManager().sendMessage(sender, MessageKey.RELOAD_SUCCESS);
            if (sender instanceof Player player) {
                SoundEffectUtil.playSuccess(plugin, player);
            }
            return true;
        }

        // 1.5 /nexthome import huskhomes [path]
        if ("import".equals(sub)) {
            if (args.length < 2 || !"huskhomes".equalsIgnoreCase(args[1])) {
                sender.sendMessage("§c用法: /nexthome import huskhomes [檔案路徑]");
                return true;
            }

            java.io.File file = null;
            if (args.length >= 3) {
                StringBuilder sb = new StringBuilder();
                for (int i = 2; i < args.length; i++) {
                    if (i > 2) sb.append(" ");
                    sb.append(args[i]);
                }
                String path = sb.toString().replace("\"", "");
                file = new java.io.File(path);
            } else {
                // Try default locations
                java.io.File f1 = new java.io.File(plugin.getDataFolder(), "HuskHomesData.db");
                java.io.File f2 = new java.io.File(plugin.getDataFolder().getParentFile(), "HuskHomes/HuskHomesData.db");
                java.io.File f3 = new java.io.File("HuskHomesData.db");
                if (f1.exists()) {
                    file = f1;
                } else if (f2.exists()) {
                    file = f2;
                } else if (f3.exists()) {
                    file = f3;
                } else {
                    file = f1; // Fallback to inform not found
                }
            }

            if (!file.exists()) {
                sender.sendMessage("§c找不到檔案: " + file.getAbsolutePath());
                sender.sendMessage("§7請將 HuskHomesData.db 放入 plugins/NextHome/ 或直接指定完整路徑！");
                return true;
            }

            sender.sendMessage("§e[NextHome] 正在從 §f" + file.getName() + " §e匯入家園數據，請稍候...");
            final java.io.File targetFile = file;

            plugin.getHuskHomesMigrator().importFromHuskHomes(targetFile).thenAccept(result -> {
                if (result.success()) {
                    sender.sendMessage("§a[NextHome] 成功匯入 §e" + result.totalImported() + " §a個家園 (共 §e" + result.totalPlayers() + " §a位玩家)！");
                    if (sender instanceof Player p) {
                        SoundEffectUtil.playSuccess(plugin, p);
                    }
                } else {
                    sender.sendMessage("§c[NextHome] 匯入失敗: " + result.errorMessage());
                    if (sender instanceof Player p) {
                        SoundEffectUtil.playError(plugin, p);
                    }
                }
            });

            return true;
        }

        // 2. /nexthome list <player>
        if ("list".equals(sub)) {
            if (args.length < 2) {
                sender.sendMessage("§c用法: /nexthome list <玩家>");
                return true;
            }
            String targetName = args[1];
            OfflinePlayer target = Bukkit.getOfflinePlayer(targetName);
            if (target == null || target.getUniqueId() == null) {
                plugin.getLocaleManager().sendMessage(sender, MessageKey.PLAYER_OFFLINE, LocaleManager.p("player", targetName));
                return true;
            }

            Collection<Home> homes = plugin.getHomeManager().getHomes(target.getUniqueId());
            if (homes.isEmpty()) {
                plugin.getLocaleManager().sendMessage(sender, MessageKey.ADMIN_PLAYER_NO_HOMES, LocaleManager.p("player", targetName));
                return true;
            }

            sender.sendMessage("§a玩家 §e" + targetName + " §a的家園列表 (" + homes.size() + "):");
            for (Home h : homes) {
                sender.sendMessage(" §7- §6" + h.getName() + " §8[§f" + h.getWorldName() + "§8, §f" +
                        String.format("%.1f, %.1f, %.1f", h.getX(), h.getY(), h.getZ()) + "§8]");
            }
            return true;
        }

        // 3. /nexthome delete <player> <home>
        if ("delete".equals(sub)) {
            if (args.length < 3) {
                sender.sendMessage("§c用法: /nexthome delete <玩家> <家園名>");
                return true;
            }
            String targetName = args[1];
            String homeName = args[2];
            OfflinePlayer target = Bukkit.getOfflinePlayer(targetName);

            Home home = plugin.getHomeManager().getHome(target.getUniqueId(), homeName);
            if (home == null) {
                plugin.getLocaleManager().sendMessage(sender, MessageKey.HOME_NOT_FOUND, LocaleManager.p("home", homeName));
                return true;
            }

            plugin.getHomeManager().deleteHome(target.getUniqueId(), homeName);
            plugin.getLocaleManager().sendMessage(sender, MessageKey.ADMIN_HOME_DELETED,
                    LocaleManager.p("player", targetName),
                    LocaleManager.p("home", homeName));
            if (sender instanceof Player p) {
                SoundEffectUtil.playSuccess(plugin, p);
            }
            return true;
        }

        // 4. /nexthome tp <player> <home>
        if ("tp".equals(sub)) {
            if (!(sender instanceof Player player)) {
                plugin.getLocaleManager().sendMessage(sender, MessageKey.ONLY_PLAYER);
                return true;
            }
            if (args.length < 3) {
                player.sendMessage("§c用法: /nexthome tp <玩家> <家園名>");
                return true;
            }
            String targetName = args[1];
            String homeName = args[2];
            OfflinePlayer target = Bukkit.getOfflinePlayer(targetName);

            Home home = plugin.getHomeManager().getHome(target.getUniqueId(), homeName);
            if (home == null) {
                plugin.getLocaleManager().sendMessage(player, MessageKey.HOME_NOT_FOUND, LocaleManager.p("home", homeName));
                SoundEffectUtil.playError(plugin, player);
                return true;
            }

            plugin.getTeleportEngine().teleportToHome(player, home, null);
            return true;
        }

        sender.sendMessage("§c未知指令，請使用 /nexthome help 查詢指令。");
        return true;
    }

    @Override
    public List<String> onTabComplete(CommandSender sender, Command command, String alias, String[] args) {
        if (!sender.hasPermission("nexthome.admin")) {
            return Collections.emptyList();
        }

        if (args.length == 1) {
            return List.of("reload", "import", "list", "delete", "tp", "help");
        }

        if (args.length == 2 && "import".equalsIgnoreCase(args[0])) {
            return List.of("huskhomes");
        }

        if (args.length == 2 && ("list".equalsIgnoreCase(args[0]) || "delete".equalsIgnoreCase(args[0]) || "tp".equalsIgnoreCase(args[0]))) {
            List<String> list = new ArrayList<>();
            for (Player p : Bukkit.getOnlinePlayers()) {
                list.add(p.getName());
            }
            return list;
        }

        if (args.length == 3 && ("delete".equalsIgnoreCase(args[0]) || "tp".equalsIgnoreCase(args[0]))) {
            OfflinePlayer target = Bukkit.getOfflinePlayer(args[1]);
            if (target != null && target.getUniqueId() != null) {
                List<String> list = new ArrayList<>();
                for (Home h : plugin.getHomeManager().getHomes(target.getUniqueId())) {
                    list.add(h.getName());
                }
                return list;
            }
        }

        return Collections.emptyList();
    }

    private void handleDialogSubcommand(Player player, String[] args) {
        if (args.length < 2) {
            if (plugin.getJavaDialogHandler() != null && plugin.getJavaDialogHandler().isNativeDialogSupported()) {
                plugin.getJavaDialogHandler().openHomeListDialog(player);
            } else {
                new com.nexthome.platform.java.HomeListGui(plugin, player, 0).open();
            }
            return;
        }

        String action = args[1].toLowerCase();

        switch (action) {
            case "list" -> {
                if (plugin.getJavaDialogHandler() != null && plugin.getJavaDialogHandler().isNativeDialogSupported()) {
                    plugin.getJavaDialogHandler().openHomeListDialog(player);
                } else {
                    new com.nexthome.platform.java.HomeListGui(plugin, player, 0).open();
                }
            }
            case "create" -> {
                if (plugin.getJavaDialogHandler() != null) {
                    plugin.getJavaDialogHandler().handleQuickCreate(player);
                }
            }
            case "action" -> {
                if (args.length >= 3) {
                    String homeName = args[2];
                    Home home = plugin.getHomeManager().getHome(player.getUniqueId(), homeName);
                    if (home != null && plugin.getJavaDialogHandler() != null) {
                        plugin.getJavaDialogHandler().openHomeActionDialog(player, home);
                    }
                }
            }
            case "delete" -> {
                if (args.length >= 3) {
                    String homeName = args[2];
                    Home home = plugin.getHomeManager().getHome(player.getUniqueId(), homeName);
                    if (home != null && plugin.getJavaDialogHandler() != null) {
                        plugin.getJavaDialogHandler().openConfirmDeleteDialog(player, home);
                    }
                }
            }
            case "rename" -> {
                if (args.length >= 3) {
                    String homeName = args[2];
                    Home home = plugin.getHomeManager().getHome(player.getUniqueId(), homeName);
                    if (home != null && plugin.getJavaDialogHandler() != null) {
                        plugin.getJavaDialogHandler().handleRenamePrompt(player, home);
                    }
                }
            }
            case "icon" -> {
                if (args.length >= 3) {
                    String homeName = args[2];
                    Home home = plugin.getHomeManager().getHome(player.getUniqueId(), homeName);
                    if (home != null) {
                        new com.nexthome.platform.java.IconPickerGui(plugin, player, home).open();
                    }
                }
            }
            case "overwrite" -> {
                if (args.length >= 3) {
                    String homeName = args[2];
                    Home home = plugin.getHomeManager().getHome(player.getUniqueId(), homeName);
                    if (home != null) {
                        plugin.getHomeManager().updateHomeLocation(player.getUniqueId(), home.getName(), player.getLocation());
                        plugin.getLocaleManager().sendMessage(player, MessageKey.HOME_UPDATED, LocaleManager.p("home", home.getName()));
                        SoundEffectUtil.playSuccess(plugin, player);
                        if (plugin.getJavaDialogHandler() != null && plugin.getJavaDialogHandler().isNativeDialogSupported()) {
                            plugin.getJavaDialogHandler().openHomeActionDialog(player, home);
                        }
                    }
                }
            }
        }
    }
}
