package com.nexthome.platform.bedrock;

import com.nexthome.NextHome;
import com.nexthome.i18n.LocaleManager;
import com.nexthome.i18n.MessageKey;
import com.nexthome.model.Home;
import com.nexthome.util.SoundEffectUtil;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.geysermc.cumulus.form.CustomForm;
import org.geysermc.cumulus.form.ModalForm;
import org.geysermc.cumulus.form.SimpleForm;
import org.geysermc.cumulus.util.FormImage;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

/**
 * Handles Bedrock Cumulus Form generation and user interaction via Floodgate / Geyser.
 */
public class BedrockFormHandler {

    private static final SimpleDateFormat DATE_FORMAT = new SimpleDateFormat("yyyy-MM-dd HH:mm");
    private final NextHome plugin;

    public BedrockFormHandler(NextHome plugin) {
        this.plugin = plugin;
    }

    /**
     * Opens the main Homes list SimpleForm for a Bedrock player.
     */
    public void openHomesForm(Player player) {
        if (player == null || !plugin.getFloodgateHook().isBedrockPlayer(player)) {
            return;
        }

        List<Home> homes = new ArrayList<>(plugin.getHomeManager().getHomes(player.getUniqueId()));
        int maxHomes = plugin.getLimitManager().getMaxHomes(player);
        int count = homes.size();
        String maxStr = maxHomes == Integer.MAX_VALUE ? "∞" : String.valueOf(maxHomes);

        String title = plugin.getLocaleManager().getRawString(player, MessageKey.BEDROCK_HOMES_TITLE);
        String rawContent = plugin.getLocaleManager().getRawString(player, MessageKey.BEDROCK_HOMES_CONTENT)
                .replace("<count>", String.valueOf(count))
                .replace("<max>", maxStr);

        SimpleForm.Builder form = SimpleForm.builder()
                .title(title)
                .content(rawContent);

        // Add "+ New Home" button first if under limit
        String btnAdd = plugin.getLocaleManager().getRawString(player, MessageKey.BEDROCK_BTN_ADD_NEW);
        form.button(btnAdd, FormImage.Type.PATH, "textures/ui/color_plus");

        for (Home home : homes) {
            String btnText = "§6§l" + home.getName() + "§r\n§8" + home.getWorldName() + " (" + (int) home.getX() + ", " + (int) home.getY() + ", " + (int) home.getZ() + ")";
            form.button(btnText, FormImage.Type.PATH, getBedrockTexture(home.getIconMaterial()));
        }

        form.validResultHandler(response -> {
            int buttonId = response.clickedButtonId();
            plugin.getTaskScheduler().runEntity(player, taskWrapper -> {
                if (buttonId == 0) {
                    openSetHomeForm(player);
                } else {
                    int index = buttonId - 1;
                    if (index >= 0 && index < homes.size()) {
                        Home clickedHome = homes.get(index);
                        openHomeActionsForm(player, clickedHome);
                    }
                }
            });
        });

        plugin.getFloodgateHook().sendForm(player.getUniqueId(), form.build());
    }

    /**
     * Opens action options for a selected home.
     */
    public void openHomeActionsForm(Player player, Home home) {
        if (player == null || home == null || !plugin.getFloodgateHook().isBedrockPlayer(player)) {
            return;
        }

        String title = plugin.getLocaleManager().getRawString(player, MessageKey.BEDROCK_ACTIONS_TITLE)
                .replace("<home>", home.getName());
        String content = plugin.getLocaleManager().getRawString(player, MessageKey.BEDROCK_ACTIONS_CONTENT)
                .replace("<home>", home.getName())
                .replace("<world>", home.getWorldName())
                .replace("<x>", String.format("%.1f", home.getX()))
                .replace("<y>", String.format("%.1f", home.getY()))
                .replace("<z>", String.format("%.1f", home.getZ()))
                .replace("<created>", DATE_FORMAT.format(new Date(home.getCreatedAt())));

        SimpleForm.Builder form = SimpleForm.builder()
                .title(title)
                .content(content);

        form.button(plugin.getLocaleManager().getRawString(player, MessageKey.BEDROCK_BTN_TELEPORT), FormImage.Type.PATH, "textures/items/ender_pearl");
        form.button(plugin.getLocaleManager().getRawString(player, MessageKey.BEDROCK_BTN_RENAME), FormImage.Type.PATH, "textures/items/name_tag");
        form.button(plugin.getLocaleManager().getRawString(player, MessageKey.BEDROCK_BTN_CHANGE_ICON), FormImage.Type.PATH, "textures/items/item_frame");
        form.button(plugin.getLocaleManager().getRawString(player, MessageKey.BEDROCK_BTN_OVERWRITE), FormImage.Type.PATH, "textures/items/lodestone_compass_atlas");
        form.button(plugin.getLocaleManager().getRawString(player, MessageKey.BEDROCK_BTN_DELETE), FormImage.Type.PATH, "textures/ui/trash");

        form.validResultHandler(response -> {
            int buttonId = response.clickedButtonId();
            plugin.getTaskScheduler().runEntity(player, taskWrapper -> {
                switch (buttonId) {
                    case 0 -> plugin.getTeleportEngine().teleportToHome(player, home, null);
                    case 1 -> openRenameForm(player, home);
                    case 2 -> openIconSelectForm(player, home);
                    case 3 -> {
                        plugin.getHomeManager().updateHomeLocation(player.getUniqueId(), home.getName(), player.getLocation());
                        plugin.getLocaleManager().sendMessage(player, MessageKey.HOME_UPDATED, LocaleManager.p("home", home.getName()));
                        SoundEffectUtil.playSuccess(plugin, player);
                    }
                    case 4 -> openDeleteConfirmModal(player, home);
                }
            });
        });

        plugin.getFloodgateHook().sendForm(player.getUniqueId(), form.build());
    }

    /**
     * Opens a CustomForm input box for creating a new home.
     */
    public void openSetHomeForm(Player player) {
        if (player == null || !plugin.getFloodgateHook().isBedrockPlayer(player)) {
            return;
        }

        int currentCount = plugin.getHomeManager().getHomeCount(player.getUniqueId());
        int maxHomes = plugin.getLimitManager().getMaxHomes(player);
        if (currentCount >= maxHomes) {
            plugin.getLocaleManager().sendMessage(player, MessageKey.HOME_LIMIT_REACHED, LocaleManager.p("max", maxHomes));
            SoundEffectUtil.playError(plugin, player);
            return;
        }

        String title = plugin.getLocaleManager().getRawString(player, MessageKey.BEDROCK_SETHOME_TITLE);
        String label = plugin.getLocaleManager().getRawString(player, MessageKey.BEDROCK_SETHOME_INPUT_LABEL);
        String placeholder = plugin.getLocaleManager().getRawString(player, MessageKey.BEDROCK_SETHOME_INPUT_PLACEHOLDER);

        String defaultName = "home" + (currentCount + 1);

        CustomForm.Builder form = CustomForm.builder()
                .title(title)
                .input(label, placeholder, defaultName);

        form.validResultHandler(response -> {
            String inputName = response.asInput(0);
            if (inputName == null || inputName.trim().isEmpty()) {
                inputName = defaultName;
            }
            inputName = inputName.trim();

            if (!isValidHomeName(inputName)) {
                plugin.getLocaleManager().sendMessage(player, MessageKey.HOME_INVALID_NAME);
                SoundEffectUtil.playError(plugin, player);
                return;
            }

            final String finalName = inputName;
            plugin.getTaskScheduler().runEntity(player, taskWrapper -> {
                if (plugin.getHomeManager().getHome(player.getUniqueId(), finalName) != null) {
                    plugin.getLocaleManager().sendMessage(player, MessageKey.HOME_ALREADY_EXISTS, LocaleManager.p("home", finalName));
                    SoundEffectUtil.playError(plugin, player);
                    return;
                }

                Home newHome = Home.fromLocation(player.getUniqueId(), finalName, player.getLocation(), plugin.getConfigManager().getDefaultHomeIcon());
                plugin.getHomeManager().setHome(newHome);
                plugin.getLocaleManager().sendMessage(player, MessageKey.HOME_CREATED, LocaleManager.p("home", finalName));
                SoundEffectUtil.playSuccess(plugin, player);
            });
        });

        plugin.getFloodgateHook().sendForm(player.getUniqueId(), form.build());
    }

    /**
     * Opens a CustomForm input box for renaming a home.
     */
    public void openRenameForm(Player player, Home home) {
        if (player == null || home == null || !plugin.getFloodgateHook().isBedrockPlayer(player)) {
            return;
        }

        String title = plugin.getLocaleManager().getRawString(player, MessageKey.BEDROCK_RENAME_TITLE);
        String label = plugin.getLocaleManager().getRawString(player, MessageKey.BEDROCK_RENAME_INPUT_LABEL);

        CustomForm.Builder form = CustomForm.builder()
                .title(title)
                .input(label, home.getName(), home.getName());

        form.validResultHandler(response -> {
            String newName = response.asInput(0);
            if (newName == null || newName.trim().isEmpty()) {
                return;
            }
            newName = newName.trim();

            if (!isValidHomeName(newName)) {
                plugin.getLocaleManager().sendMessage(player, MessageKey.HOME_INVALID_NAME);
                SoundEffectUtil.playError(plugin, player);
                return;
            }

            final String finalNewName = newName;
            plugin.getTaskScheduler().runEntity(player, taskWrapper -> {
                if (!finalNewName.equalsIgnoreCase(home.getName()) && plugin.getHomeManager().getHome(player.getUniqueId(), finalNewName) != null) {
                    plugin.getLocaleManager().sendMessage(player, MessageKey.HOME_ALREADY_EXISTS, LocaleManager.p("home", finalNewName));
                    SoundEffectUtil.playError(plugin, player);
                    return;
                }

                String oldName = home.getName();
                plugin.getHomeManager().renameHome(player.getUniqueId(), oldName, finalNewName);
                plugin.getLocaleManager().sendMessage(player, MessageKey.HOME_RENAMED,
                        LocaleManager.p("old", oldName),
                        LocaleManager.p("new", finalNewName));
                SoundEffectUtil.playSuccess(plugin, player);
            });
        });

        plugin.getFloodgateHook().sendForm(player.getUniqueId(), form.build());
    }

    /**
     * Opens a ModalForm for confirming deletion of a home.
     */
    public void openDeleteConfirmModal(Player player, Home home) {
        if (player == null || home == null || !plugin.getFloodgateHook().isBedrockPlayer(player)) {
            return;
        }

        String title = plugin.getLocaleManager().getRawString(player, MessageKey.BEDROCK_DELETE_MODAL_TITLE);
        String content = plugin.getLocaleManager().getRawString(player, MessageKey.BEDROCK_DELETE_MODAL_CONTENT)
                .replace("<home>", home.getName());
        String btnYes = plugin.getLocaleManager().getRawString(player, MessageKey.BEDROCK_DELETE_MODAL_BTN_YES);
        String btnNo = plugin.getLocaleManager().getRawString(player, MessageKey.BEDROCK_DELETE_MODAL_BTN_NO);

        ModalForm form = ModalForm.builder()
                .title(title)
                .content(content)
                .button1(btnYes)
                .button2(btnNo)
                .validResultHandler(response -> {
                    if (response.clickedButtonId() == 0 || response.clickedFirst()) {
                        plugin.getTaskScheduler().runEntity(player, taskWrapper -> {
                            plugin.getHomeManager().deleteHome(player.getUniqueId(), home.getName());
                            plugin.getLocaleManager().sendMessage(player, MessageKey.HOME_DELETED, LocaleManager.p("home", home.getName()));
                            SoundEffectUtil.playSuccess(plugin, player);
                        });
                    }
                })
                .build();

        plugin.getFloodgateHook().sendForm(player.getUniqueId(), form);
    }

    /**
     * Opens icon selector SimpleForm.
     */
    public void openIconSelectForm(Player player, Home home) {
        if (player == null || home == null || !plugin.getFloodgateHook().isBedrockPlayer(player)) {
            return;
        }

        List<Material> iconChoices = List.of(
                Material.RED_BED, Material.BLUE_BED, Material.LIME_BED, Material.YELLOW_BED,
                Material.OAK_DOOR, Material.CAMPFIRE, Material.LANTERN, Material.CHEST,
                Material.ENDER_CHEST, Material.BEACON, Material.LODESTONE, Material.NETHER_STAR,
                Material.DIAMOND, Material.EMERALD, Material.ELYTRA, Material.TOTEM_OF_UNDYING
        );

        String title = plugin.getLocaleManager().getRawString(player, MessageKey.BEDROCK_ICON_TITLE);
        String content = plugin.getLocaleManager().getRawString(player, MessageKey.BEDROCK_ICON_CONTENT);

        SimpleForm.Builder form = SimpleForm.builder()
                .title(title)
                .content(content);

        for (Material mat : iconChoices) {
            String name = mat.name().replace("_", " ").toLowerCase();
            name = Character.toUpperCase(name.charAt(0)) + name.substring(1);
            form.button(name, FormImage.Type.PATH, getBedrockTexture(mat));
        }

        form.validResultHandler(response -> {
            int buttonId = response.clickedButtonId();
            if (buttonId >= 0 && buttonId < iconChoices.size()) {
                Material chosen = iconChoices.get(buttonId);
                plugin.getTaskScheduler().runEntity(player, taskWrapper -> {
                    plugin.getHomeManager().updateHomeIcon(player.getUniqueId(), home.getName(), chosen);
                    plugin.getLocaleManager().sendMessage(player, MessageKey.HOME_ICON_CHANGED,
                            LocaleManager.p("home", home.getName()),
                            LocaleManager.p("icon", chosen.name()));
                    SoundEffectUtil.playSuccess(plugin, player);
                });
            }
        });

        plugin.getFloodgateHook().sendForm(player.getUniqueId(), form.build());
    }

    private boolean isValidHomeName(String name) {
        return name != null && name.matches("^[a-zA-Z0-9_\\u4e00-\\u9fa5]{1,24}$");
    }

    private String getBedrockTexture(Material material) {
        if (material == null) return "textures/items/bed_red";
        return switch (material) {
            case RED_BED -> "textures/items/bed_red";
            case BLUE_BED -> "textures/items/bed_blue";
            case LIME_BED -> "textures/items/bed_lime";
            case YELLOW_BED -> "textures/items/bed_yellow";
            case OAK_DOOR -> "textures/items/door_wood";
            case CAMPFIRE -> "textures/items/campfire";
            case LANTERN -> "textures/items/lantern";
            case CHEST -> "textures/blocks/chest_front";
            case ENDER_CHEST -> "textures/blocks/ender_chest_front";
            case BEACON -> "textures/blocks/beacon";
            case LODESTONE -> "textures/blocks/lodestone_side";
            case NETHER_STAR -> "textures/items/nether_star";
            case DIAMOND -> "textures/items/diamond";
            case EMERALD -> "textures/items/emerald";
            case ELYTRA -> "textures/items/elytra";
            case TOTEM_OF_UNDYING -> "textures/items/totem";
            default -> "textures/items/bed_red";
        };
    }
}
