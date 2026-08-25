package com.nexthome.platform.java;

import com.nexthome.NextHome;
import com.nexthome.i18n.LocaleManager;
import com.nexthome.i18n.MessageKey;
import com.nexthome.model.Home;
import com.nexthome.model.PendingChatInput;
import com.nexthome.util.SoundEffectUtil;
import io.papermc.paper.dialog.Dialog;
import io.papermc.paper.registry.data.dialog.ActionButton;
import io.papermc.paper.registry.data.dialog.DialogBase;
import io.papermc.paper.registry.data.dialog.action.DialogAction;
import io.papermc.paper.registry.data.dialog.body.DialogBody;
import io.papermc.paper.registry.data.dialog.type.DialogType;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.event.ClickCallback;
import net.kyori.adventure.text.event.ClickEvent;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.format.TextDecoration;
import org.bukkit.entity.Player;

import java.text.SimpleDateFormat;
import java.time.Duration;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

/**
 * Handles modern Minecraft 1.21.7+ / 26.2 Paper Native Client Dialog Screens for NextHome.
 * All client buttons use native command actions for 100% reliable execution.
 */
public class JavaDialogHandler {

    private static final SimpleDateFormat DATE_FORMAT = new SimpleDateFormat("yyyy-MM-dd HH:mm");
    private final NextHome plugin;
    private final boolean nativeDialogSupported;

    private static final ClickCallback.Options CALLBACK_OPTIONS = ClickCallback.Options.builder()
            .uses(1)
            .lifetime(Duration.ofMinutes(5))
            .build();

    public JavaDialogHandler(NextHome plugin) {
        this.plugin = plugin;
        boolean supported = false;
        try {
            Class.forName("io.papermc.paper.dialog.Dialog");
            supported = true;
        } catch (Throwable ignored) {
            supported = false;
        }
        this.nativeDialogSupported = supported;
    }

    public boolean isNativeDialogSupported() {
        return nativeDialogSupported && plugin.getConfigManager().isPreferNativeDialog();
    }

    /**
     * Opens the native home list dialog for a Java Edition player.
     */
    public void openHomeListDialog(Player player) {
        if (player == null || !player.isOnline()) return;

        if (!nativeDialogSupported) {
            new HomeListGui(plugin, player, 0).open();
            return;
        }

        try {
            List<Home> homes = new ArrayList<>(plugin.getHomeManager().getHomes(player.getUniqueId()));
            int maxHomes = plugin.getLimitManager().getMaxHomes(player);
            int count = homes.size();
            String maxStr = maxHomes == Integer.MAX_VALUE ? "∞" : String.valueOf(maxHomes);

            // If player has no homes at all
            if (homes.isEmpty()) {
                ActionButton createFirstBtn = ActionButton.builder(Component.text("+ 立即建立第一座家園", NamedTextColor.GREEN, TextDecoration.BOLD))
                        .action(DialogAction.staticAction(ClickEvent.runCommand("/nexthome dialog create")))
                        .tooltip(Component.text("在當前位置建立家園", NamedTextColor.GREEN))
                        .width(160)
                        .build();

                org.bukkit.inventory.ItemStack compassItem = new org.bukkit.inventory.ItemStack(org.bukkit.Material.COMPASS);
                Component title = plugin.getLocaleManager().getComponentWithoutPrefix(player, MessageKey.GUI_HOME_LIST_TITLE);
                DialogBase base = DialogBase.builder(title)
                        .canCloseWithEscape(true)
                        .body(List.of(
                                DialogBody.item(compassItem)
                                        .description(DialogBody.plainMessage(Component.text("您目前尚未設定任何家園！\n點擊下方按鈕以在當前位置建立家園。", NamedTextColor.GRAY)))
                                        .build()
                        ))
                        .build();

                Dialog dialog = Dialog.create(factory -> factory.empty()
                        .base(base)
                        .type(DialogType.notice(createFirstBtn))
                );

                player.showDialog(dialog);
                return;
            }

            List<ActionButton> actions = new ArrayList<>();

            // 1. Add 3 buttons per home (Col 1: Teleport, Col 2: Manage, Col 3: Delete)
            for (Home home : homes) {
                String locInfo = String.format("%s (%.1f, %.1f, %.1f)", home.getWorldName(), home.getX(), home.getY(), home.getZ());
                
                // Teleport button
                ActionButton tpBtn = ActionButton.builder(Component.text("⌂ " + home.getName(), NamedTextColor.GOLD, TextDecoration.BOLD))
                        .action(DialogAction.staticAction(ClickEvent.runCommand("/home " + home.getName())))
                        .tooltip(Component.text("點擊傳送至 " + home.getName() + "\n" + locInfo, NamedTextColor.YELLOW))
                        .width(110)
                        .build();
                actions.add(tpBtn);

                // Manage / Edit button
                ActionButton manageBtn = ActionButton.builder(Component.text("⚙ 管理", NamedTextColor.AQUA, TextDecoration.BOLD))
                        .action(DialogAction.staticAction(ClickEvent.runCommand("/nexthome dialog action " + home.getName())))
                        .tooltip(Component.text("管理家園 " + home.getName() + " (改名/更換圖標/覆蓋座標)", NamedTextColor.AQUA))
                        .width(60)
                        .build();
                actions.add(manageBtn);

                // Direct Delete button
                ActionButton delBtn = ActionButton.builder(Component.text("🗑 刪除", NamedTextColor.RED, TextDecoration.BOLD))
                        .action(DialogAction.staticAction(ClickEvent.runCommand("/nexthome dialog delete " + home.getName())))
                        .tooltip(Component.text("刪除家園 " + home.getName(), NamedTextColor.RED))
                        .width(60)
                        .build();
                actions.add(delBtn);
            }

            // 2. Add "+ Add Home" button at the end
            if (count < maxHomes) {
                ActionButton addBtn = ActionButton.builder(Component.text("+ 新增家園", NamedTextColor.GREEN, TextDecoration.BOLD))
                        .action(DialogAction.staticAction(ClickEvent.runCommand("/nexthome dialog create")))
                        .tooltip(Component.text("在當前位置建立新家園", NamedTextColor.GREEN))
                        .width(110)
                        .build();
                actions.add(addBtn);
            }

            ActionButton exitBtn = ActionButton.builder(Component.text("✕ 關閉", NamedTextColor.RED))
                    .action(DialogAction.customClick((view, audience) -> {}, CALLBACK_OPTIONS))
                    .width(90)
                    .build();

            Component title = plugin.getLocaleManager().getComponentWithoutPrefix(player, MessageKey.GUI_HOME_LIST_TITLE);
            Component bodyText = Component.text("請點選要前往、管理或刪除的家園 (數量: ", NamedTextColor.GRAY)
                    .append(Component.text(count + " / " + maxStr, NamedTextColor.GREEN, TextDecoration.BOLD))
                    .append(Component.text(")：", NamedTextColor.GRAY));

            // Player 3D Head Icon
            org.bukkit.inventory.ItemStack headItem = new org.bukkit.inventory.ItemStack(org.bukkit.Material.PLAYER_HEAD);
            org.bukkit.inventory.meta.SkullMeta skullMeta = (org.bukkit.inventory.meta.SkullMeta) headItem.getItemMeta();
            if (skullMeta != null) {
                skullMeta.setOwningPlayer(player);
                headItem.setItemMeta(skullMeta);
            }

            DialogBase base = DialogBase.builder(title)
                    .canCloseWithEscape(true)
                    .body(List.of(
                            DialogBody.item(headItem)
                                    .description(DialogBody.plainMessage(bodyText))
                                    .build()
                    ))
                    .build();

            Dialog dialog = Dialog.create(factory -> factory.empty()
                    .base(base)
                    .type(DialogType.multiAction(actions, exitBtn, 3))
            );

            player.showDialog(dialog);
        } catch (Throwable e) {
            plugin.getLogger().warning("Error displaying Native Home List Dialog: " + e.getMessage());
            new HomeListGui(plugin, player, 0).open();
        }
    }

    /**
     * Opens the action menu Dialog for a selected home.
     */
    public void openHomeActionDialog(Player player, Home home) {
        if (player == null || !player.isOnline() || home == null) return;

        if (!nativeDialogSupported) {
            new HomeManageGui(plugin, player, home).open();
            return;
        }

        try {
            List<ActionButton> actions = new ArrayList<>();

            // 1. Teleport
            actions.add(ActionButton.builder(Component.text("⚡ 立即傳送", NamedTextColor.GREEN, TextDecoration.BOLD))
                    .action(DialogAction.staticAction(ClickEvent.runCommand("/home " + home.getName())))
                    .tooltip(Component.text("立即傳送至此家園", NamedTextColor.GREEN))
                    .width(130)
                    .build());

            // 2. Rename
            actions.add(ActionButton.builder(Component.text("✎ 重新命名", NamedTextColor.YELLOW, TextDecoration.BOLD))
                    .action(DialogAction.staticAction(ClickEvent.runCommand("/nexthome dialog rename " + home.getName())))
                    .tooltip(Component.text("在聊天欄輸入新名稱", NamedTextColor.YELLOW))
                    .width(130)
                    .build());

            // 3. Change Icon
            actions.add(ActionButton.builder(Component.text("✦ 更換圖標", NamedTextColor.AQUA, TextDecoration.BOLD))
                    .action(DialogAction.staticAction(ClickEvent.runCommand("/nexthome dialog icon " + home.getName())))
                    .tooltip(Component.text("開啟圖標選擇器選單", NamedTextColor.AQUA))
                    .width(130)
                    .build());

            // 4. Overwrite
            actions.add(ActionButton.builder(Component.text("📍 覆蓋為當前座標", NamedTextColor.GOLD, TextDecoration.BOLD))
                    .action(DialogAction.staticAction(ClickEvent.runCommand("/nexthome dialog overwrite " + home.getName())))
                    .tooltip(Component.text("將此家園位置更新為您目前站立的座標", NamedTextColor.GOLD))
                    .width(130)
                    .build());

            // 5. Delete
            actions.add(ActionButton.builder(Component.text("🗑 刪除家園", NamedTextColor.RED, TextDecoration.BOLD))
                    .action(DialogAction.staticAction(ClickEvent.runCommand("/nexthome dialog delete " + home.getName())))
                    .tooltip(Component.text("開啟刪除二次確認對話框", NamedTextColor.RED))
                    .width(130)
                    .build());

            ActionButton backBtn = ActionButton.builder(Component.text("« 返回清單", NamedTextColor.GRAY))
                    .action(DialogAction.staticAction(ClickEvent.runCommand("/nexthome dialog list")))
                    .tooltip(Component.text("返回家園清單", NamedTextColor.GRAY))
                    .width(90)
                    .build();

            Component title = plugin.getLocaleManager().getComponentWithoutPrefix(player, MessageKey.GUI_HOME_MANAGE_TITLE, LocaleManager.p("home", home.getName()));

            Component bodyText = Component.text("家園名稱: ", NamedTextColor.GRAY)
                    .append(Component.text(home.getName(), NamedTextColor.GOLD, TextDecoration.BOLD))
                    .append(Component.text("\n世界: ", NamedTextColor.GRAY))
                    .append(Component.text(home.getWorldName(), NamedTextColor.WHITE))
                    .append(Component.text("\n座標: ", NamedTextColor.GRAY))
                    .append(Component.text(String.format("%.1f, %.1f, %.1f", home.getX(), home.getY(), home.getZ()), NamedTextColor.WHITE))
                    .append(Component.text("\n建立時間: ", NamedTextColor.GRAY))
                    .append(Component.text(DATE_FORMAT.format(new Date(home.getCreatedAt())), NamedTextColor.DARK_GRAY))
                    .append(Component.text("\n\n請選擇您要執行的操作：", NamedTextColor.YELLOW));

            DialogBase base = DialogBase.builder(title)
                    .canCloseWithEscape(true)
                    .body(List.of(
                            DialogBody.item(new org.bukkit.inventory.ItemStack(home.getIconMaterial()))
                                    .description(DialogBody.plainMessage(bodyText))
                                    .build()
                    ))
                    .build();

            Dialog dialog = Dialog.create(factory -> factory.empty()
                    .base(base)
                    .type(DialogType.multiAction(actions, backBtn, 2))
            );

            player.showDialog(dialog);
        } catch (Throwable e) {
            plugin.getLogger().warning("Error displaying Native Home Action Dialog: " + e.getMessage());
            new HomeManageGui(plugin, player, home).open();
        }
    }

    /**
     * Opens the native confirmation dialog for deleting a home.
     */
    public void openConfirmDeleteDialog(Player player, Home home) {
        if (player == null || !player.isOnline() || home == null) return;

        if (!nativeDialogSupported) {
            new ConfirmDeleteGui(plugin, player, home).open();
            return;
        }

        try {
            ActionButton yesBtn = ActionButton.builder(Component.text("✔ 確認刪除", NamedTextColor.RED, TextDecoration.BOLD))
                    .action(DialogAction.staticAction(ClickEvent.runCommand("/delhome " + home.getName())))
                    .tooltip(Component.text("確認永久刪除家園: " + home.getName(), NamedTextColor.RED))
                    .width(120)
                    .build();

            ActionButton noBtn = ActionButton.builder(Component.text("✖ 取消返回", NamedTextColor.GREEN, TextDecoration.BOLD))
                    .action(DialogAction.staticAction(ClickEvent.runCommand("/nexthome dialog list")))
                    .tooltip(Component.text("取消並返回家園列表", NamedTextColor.GREEN))
                    .width(120)
                    .build();

            Component title = plugin.getLocaleManager().getComponentWithoutPrefix(player, MessageKey.GUI_CONFIRM_DELETE_TITLE, LocaleManager.p("home", home.getName()));

            Component bodyText = Component.text("您確定要永久刪除家園 ", NamedTextColor.WHITE)
                    .append(Component.text(home.getName(), NamedTextColor.GOLD, TextDecoration.BOLD))
                    .append(Component.text(" 嗎？\n", NamedTextColor.WHITE))
                    .append(Component.text("此操作無法還原！", NamedTextColor.DARK_RED, TextDecoration.BOLD));

            DialogBase base = DialogBase.builder(title)
                    .canCloseWithEscape(true)
                    .body(List.of(
                            DialogBody.item(new org.bukkit.inventory.ItemStack(org.bukkit.Material.TNT))
                                    .description(DialogBody.plainMessage(bodyText))
                                    .build()
                    ))
                    .build();

            Dialog dialog = Dialog.create(factory -> factory.empty()
                    .base(base)
                    .type(DialogType.confirmation(yesBtn, noBtn))
            );

            player.showDialog(dialog);
        } catch (Throwable e) {
            plugin.getLogger().warning("Error displaying Native Delete Confirmation Dialog: " + e.getMessage());
            new ConfirmDeleteGui(plugin, player, home).open();
        }
    }

    public void handleQuickCreate(Player player) {
        int current = plugin.getHomeManager().getHomeCount(player.getUniqueId());
        int max = plugin.getLimitManager().getMaxHomes(player);
        if (current >= max) {
            plugin.getLocaleManager().sendMessage(player, MessageKey.HOME_LIMIT_REACHED, LocaleManager.p("max", max));
            SoundEffectUtil.playError(plugin, player);
            return;
        }

        String defaultName = "home" + (current + 1);
        plugin.getLocaleManager().sendMessage(player, MessageKey.CHAT_INPUT_CREATE_PROMPT, LocaleManager.p("default", defaultName));
        SoundEffectUtil.playButtonClick(plugin, player);

        plugin.getHomeManager().startChatInput(player, PendingChatInput.InputType.CREATE_HOME, defaultName, inputName -> {
            String homeName = (inputName == null || inputName.trim().isEmpty()) ? defaultName : inputName.trim();
            if (plugin.getHomeManager().getHome(player.getUniqueId(), homeName) != null) {
                plugin.getLocaleManager().sendMessage(player, MessageKey.HOME_ALREADY_EXISTS, LocaleManager.p("home", homeName));
                SoundEffectUtil.playError(plugin, player);
                return;
            }

            Home newHome = Home.fromLocation(player.getUniqueId(), homeName, player.getLocation(), plugin.getConfigManager().getDefaultHomeIcon());
            plugin.getHomeManager().setHome(newHome);
            plugin.getLocaleManager().sendMessage(player, MessageKey.HOME_CREATED, LocaleManager.p("home", homeName));
            SoundEffectUtil.playSuccess(plugin, player);
        }, () -> {
            plugin.getLocaleManager().sendMessage(player, MessageKey.CHAT_INPUT_CANCELLED);
        });
    }

    public void handleRenamePrompt(Player player, Home home) {
        SoundEffectUtil.playButtonClick(plugin, player);
        plugin.getLocaleManager().sendMessage(player, MessageKey.CHAT_INPUT_RENAME_PROMPT, LocaleManager.p("home", home.getName()));
        plugin.getHomeManager().startChatInput(player, PendingChatInput.InputType.RENAME_HOME, home.getName(), newName -> {
            String oldName = home.getName();
            plugin.getHomeManager().renameHome(player.getUniqueId(), oldName, newName);
            plugin.getLocaleManager().sendMessage(player, MessageKey.HOME_RENAMED,
                    LocaleManager.p("old", oldName),
                    LocaleManager.p("new", newName));
            SoundEffectUtil.playSuccess(plugin, player);
        }, () -> {
            plugin.getLocaleManager().sendMessage(player, MessageKey.CHAT_INPUT_CANCELLED);
        });
    }
}
