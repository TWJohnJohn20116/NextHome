package com.nexthome.listener;

import com.nexthome.NextHome;
import com.nexthome.i18n.LocaleManager;
import com.nexthome.i18n.MessageKey;
import com.nexthome.model.Home;
import com.nexthome.model.PendingChatInput;
import com.nexthome.platform.java.ConfirmDeleteGui;
import com.nexthome.platform.java.HomeListGui;
import com.nexthome.platform.java.HomeManageGui;
import com.nexthome.platform.java.IconPickerGui;
import com.nexthome.util.SoundEffectUtil;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.ClickType;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryDragEvent;
import org.bukkit.inventory.InventoryHolder;
import org.bukkit.inventory.ItemStack;

/**
 * Event listener for Java Edition custom NextHome GUIs.
 */
public class JavaGuiListener implements Listener {

    private final NextHome plugin;

    public JavaGuiListener(NextHome plugin) {
        this.plugin = plugin;
    }

    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
    public void onInventoryClick(InventoryClickEvent event) {
        if (!(event.getWhoClicked() instanceof Player player)) {
            return;
        }

        InventoryHolder holder = event.getInventory().getHolder();

        // 1. HomeListGui
        if (holder instanceof HomeListGui listGui) {
            event.setCancelled(true);
            int slot = event.getRawSlot();

            if (slot < 0 || slot >= 54) {
                return;
            }

            // Clicked a Home in slots 0..44
            if (slot < HomeListGui.HOMES_PER_PAGE) {
                int index = listGui.getPage() * HomeListGui.HOMES_PER_PAGE + slot;
                if (index < listGui.getHomes().size()) {
                    Home home = listGui.getHomes().get(index);
                    ClickType click = event.getClick();

                    if (click == ClickType.SHIFT_LEFT || click == ClickType.DROP || click == ClickType.CONTROL_DROP || click == ClickType.MIDDLE) {
                        // Quick Delete Confirmation
                        SoundEffectUtil.playButtonClick(plugin, player);
                        new ConfirmDeleteGui(plugin, player, home).open();
                    } else if (click == ClickType.SHIFT_RIGHT || click == ClickType.RIGHT) {
                        // Open Management Submenu
                        SoundEffectUtil.playButtonClick(plugin, player);
                        new HomeManageGui(plugin, player, home).open();
                    } else {
                        // Left click -> Teleport immediately
                        player.closeInventory();
                        plugin.getTeleportEngine().teleportToHome(player, home, null);
                    }
                    return;
                } else if (slot == listGui.getHomes().size() % HomeListGui.HOMES_PER_PAGE) {
                    // Quick add slot clicked
                    handleQuickCreate(player);
                    return;
                }
                return;
            }

            // Bottom control row
            if (slot == 45 && listGui.getPage() > 0) {
                SoundEffectUtil.playButtonClick(plugin, player);
                new HomeListGui(plugin, player, listGui.getPage() - 1).open();
                return;
            }

            if (slot == 49) {
                // Quick create button clicked
                handleQuickCreate(player);
                return;
            }

            if (slot == 50) {
                int total = listGui.getHomes().size();
                if ((listGui.getPage() + 1) * HomeListGui.HOMES_PER_PAGE < total) {
                    SoundEffectUtil.playButtonClick(plugin, player);
                    new HomeListGui(plugin, player, listGui.getPage() + 1).open();
                }
                return;
            }

            if (slot == 53) {
                SoundEffectUtil.playButtonClick(plugin, player);
                player.closeInventory();
            }
            return;
        }

        // 2. HomeManageGui
        if (holder instanceof HomeManageGui manageGui) {
            event.setCancelled(true);
            int slot = event.getRawSlot();
            if (slot < 0 || slot >= 27) {
                return;
            }

            Home home = manageGui.getHome();

            switch (slot) {
                case 10 -> {
                    // Teleport Now
                    player.closeInventory();
                    plugin.getTeleportEngine().teleportToHome(player, home, null);
                }
                case 12 -> {
                    // Change Icon
                    SoundEffectUtil.playButtonClick(plugin, player);
                    new IconPickerGui(plugin, player, home).open();
                }
                case 13 -> {
                    // Rename
                    player.closeInventory();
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
                case 14 -> {
                    // Overwrite / Update Location
                    plugin.getHomeManager().updateHomeLocation(player.getUniqueId(), home.getName(), player.getLocation());
                    plugin.getLocaleManager().sendMessage(player, MessageKey.HOME_UPDATED, LocaleManager.p("home", home.getName()));
                    SoundEffectUtil.playSuccess(plugin, player);
                    new HomeManageGui(plugin, player, home).open();
                }
                case 16 -> {
                    // Delete
                    SoundEffectUtil.playButtonClick(plugin, player);
                    new ConfirmDeleteGui(plugin, player, home).open();
                }
                case 22 -> {
                    // Back
                    SoundEffectUtil.playButtonClick(plugin, player);
                    new HomeListGui(plugin, player, 0).open();
                }
            }
            return;
        }

        // 3. IconPickerGui
        if (holder instanceof IconPickerGui pickerGui) {
            event.setCancelled(true);
            int slot = event.getRawSlot();
            Home home = pickerGui.getHome();

            // Clicked top preset icon (0..44)
            if (slot >= 0 && slot < 45) {
                ItemStack item = event.getCurrentItem();
                if (item != null && item.getType() != Material.AIR && item.getType() != Material.GRAY_STAINED_GLASS_PANE) {
                    plugin.getHomeManager().updateHomeIcon(player.getUniqueId(), home.getName(), item.getType());
                    plugin.getLocaleManager().sendMessage(player, MessageKey.HOME_ICON_CHANGED,
                            LocaleManager.p("home", home.getName()),
                            LocaleManager.p("icon", item.getType().name()));
                    SoundEffectUtil.playSuccess(plugin, player);
                    new HomeManageGui(plugin, player, home).open();
                }
                return;
            }

            // Clicked item in player's inventory (slot >= 54)
            if (slot >= 54) {
                ItemStack item = event.getCurrentItem();
                if (item != null && item.getType() != Material.AIR && item.getType().isItem()) {
                    plugin.getHomeManager().updateHomeIcon(player.getUniqueId(), home.getName(), item.getType());
                    plugin.getLocaleManager().sendMessage(player, MessageKey.HOME_ICON_CHANGED,
                            LocaleManager.p("home", home.getName()),
                            LocaleManager.p("icon", item.getType().name()));
                    SoundEffectUtil.playSuccess(plugin, player);
                    new HomeManageGui(plugin, player, home).open();
                }
                return;
            }

            // Control buttons
            if (slot == 45) {
                SoundEffectUtil.playButtonClick(plugin, player);
                new HomeManageGui(plugin, player, home).open();
                return;
            }

            if (slot == 53) {
                SoundEffectUtil.playButtonClick(plugin, player);
                player.closeInventory();
            }
            return;
        }

        // 4. ConfirmDeleteGui
        if (holder instanceof ConfirmDeleteGui deleteGui) {
            event.setCancelled(true);
            int slot = event.getRawSlot();
            if (slot < 0 || slot >= 27) {
                return;
            }

            Home home = deleteGui.getHome();

            if (slot >= 9 && slot <= 12) {
                // Confirm Delete (Red side)
                plugin.getHomeManager().deleteHome(player.getUniqueId(), home.getName());
                plugin.getLocaleManager().sendMessage(player, MessageKey.HOME_DELETED, LocaleManager.p("home", home.getName()));
                SoundEffectUtil.playSuccess(plugin, player);
                new HomeListGui(plugin, player, 0).open();
                return;
            }

            if (slot >= 14 && slot <= 17) {
                // Cancel (Green side)
                SoundEffectUtil.playButtonClick(plugin, player);
                new HomeManageGui(plugin, player, home).open();
            }
        }
    }

    private void handleQuickCreate(Player player) {
        int current = plugin.getHomeManager().getHomeCount(player.getUniqueId());
        int max = plugin.getLimitManager().getMaxHomes(player);
        if (current >= max) {
            plugin.getLocaleManager().sendMessage(player, MessageKey.HOME_LIMIT_REACHED, LocaleManager.p("max", max));
            SoundEffectUtil.playError(plugin, player);
            return;
        }

        player.closeInventory();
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

    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
    public void onInventoryDrag(InventoryDragEvent event) {
        InventoryHolder holder = event.getInventory().getHolder();
        if (holder instanceof HomeListGui || holder instanceof HomeManageGui || holder instanceof IconPickerGui || holder instanceof ConfirmDeleteGui) {
            event.setCancelled(true);
        }
    }
}
