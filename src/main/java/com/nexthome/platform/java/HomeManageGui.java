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

import java.util.ArrayList;
import java.util.List;

/**
 * 27-slot sub-menu for managing a specific home (Teleport, Rename, Change Icon, Overwrite, Delete).
 */
public class HomeManageGui implements InventoryHolder {

    private final NextHome plugin;
    private final Player player;
    private final Home home;
    private final Inventory inventory;

    public HomeManageGui(NextHome plugin, Player player, Home home) {
        this.plugin = plugin;
        this.player = player;
        this.home = home;

        Component title = plugin.getLocaleManager().getComponentWithoutPrefix(player, MessageKey.GUI_HOME_MANAGE_TITLE, LocaleManager.p("home", home.getName()));
        this.inventory = Bukkit.createInventory(this, 27, title);

        buildGui();
    }

    private void buildGui() {
        ItemStack border = createItem(Material.GRAY_STAINED_GLASS_PANE, Component.text(" "));
        for (int i = 0; i < 27; i++) {
            inventory.setItem(i, border);
        }

        // Slot 4: Home preview info
        ItemStack preview = new ItemStack(home.getIconMaterial());
        ItemMeta pMeta = preview.getItemMeta();
        if (pMeta != null) {
            pMeta.displayName(Component.text(home.getName(), NamedTextColor.GOLD, TextDecoration.BOLD));
            List<Component> lore = new ArrayList<>();
            lore.add(Component.text("世界 / World: ", NamedTextColor.GRAY).append(Component.text(home.getWorldName(), NamedTextColor.WHITE)));
            lore.add(Component.text("座標 / Coords: ", NamedTextColor.GRAY).append(Component.text(
                    String.format("%.1f, %.1f, %.1f", home.getX(), home.getY(), home.getZ()), NamedTextColor.WHITE)));
            pMeta.lore(lore);
            preview.setItemMeta(pMeta);
        }
        inventory.setItem(4, preview);

        // Slot 10: Teleport Now
        ItemStack teleportBtn = createItem(Material.ENDER_PEARL, plugin.getLocaleManager().getComponentWithoutPrefix(player, MessageKey.GUI_MANAGE_TELEPORT));
        inventory.setItem(10, teleportBtn);

        // Slot 12: Change Icon
        ItemStack iconBtn = createItem(Material.ITEM_FRAME, plugin.getLocaleManager().getComponentWithoutPrefix(player, MessageKey.GUI_MANAGE_CHANGE_ICON));
        inventory.setItem(12, iconBtn);

        // Slot 13: Rename Home
        ItemStack renameBtn = createItem(Material.NAME_TAG, plugin.getLocaleManager().getComponentWithoutPrefix(player, MessageKey.GUI_MANAGE_RENAME));
        inventory.setItem(13, renameBtn);

        // Slot 14: Overwrite Coordinates
        ItemStack overwriteBtn = createItem(Material.LODESTONE, plugin.getLocaleManager().getComponentWithoutPrefix(player, MessageKey.GUI_MANAGE_OVERWRITE));
        inventory.setItem(14, overwriteBtn);

        // Slot 16: Delete Home
        ItemStack deleteBtn = createItem(Material.TNT, plugin.getLocaleManager().getComponentWithoutPrefix(player, MessageKey.GUI_MANAGE_DELETE));
        inventory.setItem(16, deleteBtn);

        // Slot 22: Back
        ItemStack backBtn = createItem(Material.ARROW, plugin.getLocaleManager().getComponentWithoutPrefix(player, MessageKey.GUI_BACK));
        inventory.setItem(22, backBtn);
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
