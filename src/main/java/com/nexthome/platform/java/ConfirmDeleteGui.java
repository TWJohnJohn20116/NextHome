package com.nexthome.platform.java;

import com.nexthome.NextHome;
import com.nexthome.i18n.LocaleManager;
import com.nexthome.i18n.MessageKey;
import com.nexthome.model.Home;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.format.TextDecoration;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.InventoryHolder;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

import java.util.List;

/**
 * 27-slot confirmation GUI to prevent accidental home deletions.
 */
public class ConfirmDeleteGui implements InventoryHolder {

    private final NextHome plugin;
    private final Player player;
    private final Home home;
    private final Inventory inventory;

    public ConfirmDeleteGui(NextHome plugin, Player player, Home home) {
        this.plugin = plugin;
        this.player = player;
        this.home = home;

        Component title = plugin.getLocaleManager().getComponentWithoutPrefix(player, MessageKey.GUI_CONFIRM_DELETE_TITLE, LocaleManager.p("home", home.getName()));
        this.inventory = Bukkit.createInventory(this, 27, title);

        buildGui();
    }

    private void buildGui() {
        ItemStack border = createItem(Material.GRAY_STAINED_GLASS_PANE, Component.text(" "));
        for (int i = 0; i < 27; i++) {
            inventory.setItem(i, border);
        }

        // Slot 4: Home preview
        ItemStack preview = new ItemStack(home.getIconMaterial());
        ItemMeta pMeta = preview.getItemMeta();
        if (pMeta != null) {
            pMeta.displayName(Component.text("確認刪除家園: " + home.getName() + " ?", NamedTextColor.RED, TextDecoration.BOLD));
            pMeta.lore(List.of(
                    Component.text("此操作無法還原！", NamedTextColor.DARK_RED)
            ));
            preview.setItemMeta(pMeta);
        }
        inventory.setItem(4, preview);

        // Slots 9..12: Confirm Delete (Red side)
        ItemStack confirm = createItem(Material.RED_CONCRETE, plugin.getLocaleManager().getComponentWithoutPrefix(player, MessageKey.GUI_CONFIRM_DELETE_CONFIRM));
        for (int i = 9; i <= 12; i++) {
            inventory.setItem(i, confirm);
        }

        // Slots 14..17: Cancel (Green side)
        ItemStack cancel = createItem(Material.LIME_CONCRETE, plugin.getLocaleManager().getComponentWithoutPrefix(player, MessageKey.GUI_CONFIRM_DELETE_CANCEL));
        for (int i = 14; i <= 17; i++) {
            inventory.setItem(i, cancel);
        }
    }

    private ItemStack createItem(Material material, Component name) {
        ItemStack item = new ItemStack(material);
        ItemMeta meta = item.getItemMeta();
        if (meta != null) {
            meta.displayName(name);
            item.setItemMeta(meta);
        }
        return item;
    }

    public void open() {
        player.openInventory(inventory);
    }

    public Player getPlayer() {
        return player;
    }

    public Home getHome() {
        return home;
    }

    @Override
    public Inventory getInventory() {
        return inventory;
    }
}
