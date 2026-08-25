package com.nexthome.i18n;

/**
 * Type-safe enumeration of localization message paths.
 */
public enum MessageKey {

    PREFIX("prefix"),

    HOME_TELEPORTING("home-teleporting"),
    HOME_TELEPORT_SUCCESS("home-teleport-success"),
    HOME_CREATED("home-created"),
    HOME_DELETED("home-deleted"),
    HOME_RENAMED("home-renamed"),
    HOME_UPDATED("home-updated"),
    HOME_ICON_CHANGED("home-icon-changed"),

    HOME_NOT_FOUND("home-not-found"),
    HOME_ALREADY_EXISTS("home-already-exists"),
    HOME_LIMIT_REACHED("home-limit-reached"),
    HOME_INVALID_NAME("home-invalid-name"),
    HOME_INVALID_WORLD("home-invalid-world"),
    NO_HOMES_SET("no-homes-set"),

    COOLDOWN_ACTIVE("cooldown-active"),
    WARMUP_COUNTDOWN("warmup-countdown"),
    WARMUP_ACTIONBAR("warmup-actionbar"),
    WARMUP_RESTARTED_MOVE("warmup-restarted-move"),
    WARMUP_CANCELLED_MOVE("warmup-cancelled-move"),
    WARMUP_CANCELLED_DAMAGE("warmup-cancelled-damage"),

    UNSAFE_LOCATION_WARNING("unsafe-location-warning"),
    UNSAFE_LOCATION_CANCELLED("unsafe-location-cancelled"),

    RELOAD_SUCCESS("reload-success"),
    NO_PERMISSION("no-permission"),
    ONLY_PLAYER("only-player"),
    PLAYER_OFFLINE("player-offline"),

    CHAT_INPUT_RENAME_PROMPT("chat-input-rename-prompt"),
    CHAT_INPUT_CREATE_PROMPT("chat-input-create-prompt"),
    CHAT_INPUT_CANCELLED("chat-input-cancelled"),
    CHAT_INPUT_TIMEOUT("chat-input-timeout"),

    ADMIN_HOME_DELETED("admin-home-deleted"),
    ADMIN_PLAYER_NO_HOMES("admin-player-no-homes"),
    ADMIN_PLAYER_HOMES_LIST("admin-player-homes-list"),

    GUI_HOME_LIST_TITLE("gui-home-list-title"),
    GUI_HOME_MANAGE_TITLE("gui-home-manage-title"),
    GUI_ICON_PICKER_TITLE("gui-icon-picker-title"),
    GUI_CONFIRM_DELETE_TITLE("gui-confirm-delete-title"),

    GUI_PREVIOUS_PAGE("gui-previous-page"),
    GUI_NEXT_PAGE("gui-next-page"),
    GUI_CLOSE("gui-close"),
    GUI_BACK("gui-back"),
    GUI_QUICK_CREATE("gui-quick-create"),

    GUI_ITEM_LORE_WORLD("gui-item-lore-world"),
    GUI_ITEM_LORE_COORDS("gui-item-lore-coords"),
    GUI_ITEM_LORE_CREATED("gui-item-lore-created"),
    GUI_ITEM_LORE_CLICK_TELEPORT("gui-item-lore-click-teleport"),
    GUI_ITEM_LORE_CLICK_MANAGE("gui-item-lore-click-manage"),

    GUI_MANAGE_TELEPORT("gui-manage-teleport"),
    GUI_MANAGE_RENAME("gui-manage-rename"),
    GUI_MANAGE_CHANGE_ICON("gui-manage-change-icon"),
    GUI_MANAGE_OVERWRITE("gui-manage-overwrite"),
    GUI_MANAGE_DELETE("gui-manage-delete"),

    GUI_CONFIRM_DELETE_CONFIRM("gui-confirm-delete-confirm"),
    GUI_CONFIRM_DELETE_CANCEL("gui-confirm-delete-cancel"),
    GUI_ICON_PICKER_HINT("gui-icon-picker-hint"),

    BEDROCK_HOMES_TITLE("bedrock-homes-title"),
    BEDROCK_HOMES_CONTENT("bedrock-homes-content"),
    BEDROCK_BTN_ADD_NEW("bedrock-btn-add-new"),
    BEDROCK_ACTIONS_TITLE("bedrock-actions-title"),
    BEDROCK_ACTIONS_CONTENT("bedrock-actions-content"),
    BEDROCK_BTN_TELEPORT("bedrock-btn-teleport"),
    BEDROCK_BTN_RENAME("bedrock-btn-rename"),
    BEDROCK_BTN_CHANGE_ICON("bedrock-btn-change-icon"),
    BEDROCK_BTN_OVERWRITE("bedrock-btn-overwrite"),
    BEDROCK_BTN_DELETE("bedrock-btn-delete"),

    BEDROCK_SETHOME_TITLE("bedrock-sethome-title"),
    BEDROCK_SETHOME_INPUT_LABEL("bedrock-sethome-input-label"),
    BEDROCK_SETHOME_INPUT_PLACEHOLDER("bedrock-sethome-input-placeholder"),
    BEDROCK_RENAME_TITLE("bedrock-rename-title"),
    BEDROCK_RENAME_INPUT_LABEL("bedrock-rename-input-label"),
    BEDROCK_DELETE_MODAL_TITLE("bedrock-delete-modal-title"),
    BEDROCK_DELETE_MODAL_CONTENT("bedrock-delete-modal-content"),
    BEDROCK_DELETE_MODAL_BTN_YES("bedrock-delete-modal-btn-yes"),
    BEDROCK_DELETE_MODAL_BTN_NO("bedrock-delete-modal-btn-no"),
    BEDROCK_ICON_TITLE("bedrock-icon-title"),
    BEDROCK_ICON_CONTENT("bedrock-icon-content");

    private final String path;

    MessageKey(String path) {
        this.path = path;
    }

    public String getPath() {
        return path;
    }
}
