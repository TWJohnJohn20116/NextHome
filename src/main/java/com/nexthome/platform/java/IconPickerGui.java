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
 * 54-slot icon picker allowing selection from curated presets or clicking an item from player's inventory.
 */
public class IconPickerGui implements InventoryHolder {

    private static final List<Material> PRESET_ICONS = List.of(
            Material.RED_BED, Material.BLUE_BED, Material.LIME_BED, Material.YELLOW_BED,
            Material.PURPLE_BED, Material.CYAN_BED, Material.ORANGE_BED, Material.WHITE_BED,
            Material.OAK_DOOR, Material.SPRUCE_DOOR, Material.DARK_OAK_DOOR, Material.CHERRY_DOOR,
            Material.CAMPFIRE, Material.SOUL_CAMPFIRE, Material.LANTERN, Material.SOUL_LANTERN,
            Material.CHEST, Material.ENDER_CHEST, Material.BARREL, Material.CRAFTING_TABLE,
            Material.FURNACE, Material.ENCHANTING_TABLE, Material.ANVIL, Material.BOOKSHELF,
            Material.COMPASS, Material.RECOVERY_COMPASS, Material.CLOCK, Material.LODESTONE,
            Material.BEACON, Material.CONDUIT, Material.HEART_OF_THE_SEA, Material.NETHER_STAR,
            Material.DIAMOND, Material.EMERALD, Material.NETHERITE_INGOT, Material.GOLD_INGOT,
            Material.DIAMOND_SWORD, Material.NETHERITE_PICKAXE, Material.BOW, Material.TRIDENT,
            Material.ELYTRA, Material.TOTEM_OF_UNDYING, Material.GOLDEN_APPLE, Material.AMETHYST_SHARD,
            Material.CHERRY_SAPLING
    );

    private final NextHome plugin;
    private final Player player;
    private final Home home;
    private final Inventory inventory;

    public IconPickerGui(NextHome plugin, Player player, Home home) {
        this.plugin = plugin;
        this.player = player;
        this.home = home;

        Component title = plugin.getLocaleManager().getComponentWithoutPrefix(player, MessageKey.GUI_ICON_PICKER_TITLE, LocaleManager.p("home", home.getName()));
        this.inventory = Bukkit.createInventory(this, 54, title);

        buildGui();
    }

    private void buildGui() {
        for (int i = 0; i < PRESET_ICONS.size() && i < 45; i++) {
            Material mat = PRESET_ICONS.get(i);
            ItemStack item = new ItemStack(mat);
            ItemMeta meta = item.getItemMeta();
            if (meta != null) {
                meta.displayName(Component.text(formatName(mat.name()), NamedTextColor.AQUA, TextDecoration.BOLD));
                meta.lore(List.of(
                        Component.empty(),
                        Component.text("▶ 點擊設置為家園圖標", NamedTextColor.YELLOW)
                ));
                item.setItemMeta(meta);
            }
            inventory.setItem(i, item);
        }

        // Fill remaining top slots with gray glass
        ItemStack border = createItem(Material.GRAY_STAINED_GLASS_PANE, Component.text(" "));
        for (int s = PRESET_ICONS.size(); s < 45; s++) {
            inventory.setItem(s, border);
        }

        // Bottom row
        for (int b = 45; b < 54; b++) {
            inventory.setItem(b, border);
        }

        // Slot 45: Back
        ItemStack back = createItem(Material.ARROW, plugin.getLocaleManager().getComponentWithoutPrefix(player, MessageKey.GUI_BACK));
        inventory.setItem(45, back);

        // Slot 49: Hint
        ItemStack hint = createItem(Material.OAK_SIGN, plugin.getLocaleManager().getComponentWithoutPrefix(player, MessageKey.GUI_ICON_PICKER_HINT));
        inventory.setItem(49, hint);

        // Slot 53: Close
        ItemStack close = createItem(Material.BARRIER, plugin.getLocaleManager().getComponentWithoutPrefix(player, MessageKey.GUI_CLOSE));
        inventory.setItem(53, close);
    }

    private String formatName(String raw) {
        String[] parts = raw.toLowerCase().split("_");
        StringBuilder sb = new StringBuilder();
        for (String p : parts) {
            if (!p.isEmpty()) {
                sb.append(Character.toUpperCase(p.charAt(0))).append(p.substring(1)).append(" ");
            }
        }
        return sb.toString().trim();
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
