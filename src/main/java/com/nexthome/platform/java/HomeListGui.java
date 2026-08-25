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

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

/**
 * 54-slot visual chest GUI displaying all player homes with pagination and quick actions.
 */
public class HomeListGui implements InventoryHolder {

    public static final int HOMES_PER_PAGE = 45;
    private static final SimpleDateFormat DATE_FORMAT = new SimpleDateFormat("yyyy-MM-dd HH:mm");

    private final NextHome plugin;
    private final Player player;
    private final int page;
    private final Inventory inventory;
    private final List<Home> homes;

    public HomeListGui(NextHome plugin, Player player, int page) {
        this.plugin = plugin;
        this.player = player;
        this.page = page;

        this.homes = new ArrayList<>(plugin.getHomeManager().getHomes(player.getUniqueId()));

        Component title = plugin.getLocaleManager().getComponentWithoutPrefix(player, MessageKey.GUI_HOME_LIST_TITLE);
        this.inventory = Bukkit.createInventory(this, 54, title);

        buildGui();
    }

    private void buildGui() {
        int startIndex = page * HOMES_PER_PAGE;
        int endIndex = Math.min(startIndex + HOMES_PER_PAGE, homes.size());

        int slot = 0;
        for (int i = startIndex; i < endIndex; i++) {
            Home home = homes.get(i);
            inventory.setItem(slot++, createHomeItem(home));
        }

        // Fill empty home slots with quick create or decorative glass
        int maxHomes = plugin.getLimitManager().getMaxHomes(player);
        int currentCount = homes.size();

        ItemStack emptySlot = createItem(Material.LIGHT_GRAY_STAINED_GLASS_PANE, Component.text(" "));
        ItemStack addSlot = createItem(Material.LIME_STAINED_GLASS_PANE,
                plugin.getLocaleManager().getComponentWithoutPrefix(player, MessageKey.GUI_QUICK_CREATE));

        for (int s = slot; s < HOMES_PER_PAGE; s++) {
            if (currentCount < maxHomes && s == slot) {
                inventory.setItem(s, addSlot);
            } else {
                inventory.setItem(s, emptySlot);
            }
        }

        // Bottom control row (slots 45..53)
        ItemStack border = createItem(Material.GRAY_STAINED_GLASS_PANE, Component.text(" "));
        for (int b = 45; b < 54; b++) {
            inventory.setItem(b, border);
        }

        // Slot 45: Previous Page
        if (page > 0) {
            ItemStack prev = createItem(Material.ARROW, plugin.getLocaleManager().getComponentWithoutPrefix(player, MessageKey.GUI_PREVIOUS_PAGE));
            inventory.setItem(45, prev);
        }

        // Slot 48: Info item showing total homes & limits
        String maxStr = maxHomes == Integer.MAX_VALUE ? "∞" : String.valueOf(maxHomes);
        ItemStack info = createItem(Material.BEACON, Component.text("家園數量 / Homes: ", NamedTextColor.GOLD)
                .append(Component.text(currentCount + " / " + maxStr, NamedTextColor.GREEN, TextDecoration.BOLD)));
        inventory.setItem(48, info);

        // Slot 49: Add Home button
        ItemStack createBtn = createItem(Material.NETHER_STAR, plugin.getLocaleManager().getComponentWithoutPrefix(player, MessageKey.GUI_QUICK_CREATE));
        inventory.setItem(49, createBtn);

        // Slot 50: Next Page
        if (endIndex < homes.size()) {
            ItemStack next = createItem(Material.ARROW, plugin.getLocaleManager().getComponentWithoutPrefix(player, MessageKey.GUI_NEXT_PAGE));
            inventory.setItem(50, next);
        }

        // Slot 53: Close button
        ItemStack close = createItem(Material.BARRIER, plugin.getLocaleManager().getComponentWithoutPrefix(player, MessageKey.GUI_CLOSE));
        inventory.setItem(53, close);
    }

    private ItemStack createHomeItem(Home home) {
        Material mat = home.getIconMaterial();
        if (mat == null || mat == Material.AIR || !mat.isItem()) {
            mat = Material.RED_BED;
        }

        ItemStack item = new ItemStack(mat);
        ItemMeta meta = item.getItemMeta();
        if (meta != null) {
            meta.displayName(Component.text(home.getName(), NamedTextColor.GOLD, TextDecoration.BOLD));

            List<Component> lore = new ArrayList<>();
            lore.add(Component.text("世界 / World: ", NamedTextColor.GRAY).append(Component.text(home.getWorldName(), NamedTextColor.WHITE)));
            lore.add(Component.text("座標 / Coords: ", NamedTextColor.GRAY).append(Component.text(
                    String.format("%.1f, %.1f, %.1f", home.getX(), home.getY(), home.getZ()), NamedTextColor.WHITE)));
            lore.add(Component.text("建立時間 / Created: ", NamedTextColor.GRAY).append(Component.text(
                    DATE_FORMAT.format(new Date(home.getCreatedAt())), NamedTextColor.DARK_GRAY)));
            lore.add(Component.empty());
            lore.add(Component.text("▶ 左鍵點擊: 立即傳送", NamedTextColor.GREEN));
            lore.add(Component.text("▶ 右鍵點擊: 管理家園", NamedTextColor.YELLOW));
            lore.add(Component.text("▶ Shift + 點擊 / 按 Q: 刪除家園", NamedTextColor.RED));

            meta.lore(lore);
            item.setItemMeta(meta);
        }
        return item;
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

    public int getPage() {
        return page;
    }

    public List<Home> getHomes() {
        return homes;
    }

    @Override
    public Inventory getInventory() {
        return inventory;
    }
}
