package com.nexthome.hook;

import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.geysermc.cumulus.form.Form;
import org.geysermc.floodgate.api.FloodgateApi;
import org.geysermc.floodgate.api.player.FloodgatePlayer;
import org.geysermc.geyser.api.GeyserApi;
import org.geysermc.geyser.api.connection.GeyserConnection;

import java.util.UUID;

/**
 * Universal Bedrock / Geyser / Floodgate integration hook.
 */
public class FloodgateHook {

    private boolean floodgateAvailable;
    private boolean geyserAvailable;

    public FloodgateHook() {
        checkAvailability();
    }

    public void checkAvailability() {
        try {
            Class.forName("org.geysermc.floodgate.api.FloodgateApi");
            this.floodgateAvailable = true;
        } catch (Throwable ignored) {
            this.floodgateAvailable = false;
        }

        try {
            Class.forName("org.geysermc.geyser.api.GeyserApi");
            this.geyserAvailable = true;
        } catch (Throwable ignored) {
            this.geyserAvailable = false;
        }
    }

    public boolean isBedrockSupported() {
        if (!floodgateAvailable && !geyserAvailable) {
            checkAvailability();
        }
        return floodgateAvailable || geyserAvailable;
    }

    public boolean isBedrockPlayer(Player player) {
        if (player == null) return false;
        return isBedrockPlayer(player.getUniqueId());
    }

    public boolean isBedrockPlayer(UUID uuid) {
        if (uuid == null) return false;

        // 1. Check Floodgate API
        if (floodgateAvailable) {
            try {
                FloodgateApi api = FloodgateApi.getInstance();
                if (api != null && api.isFloodgatePlayer(uuid)) {
                    return true;
                }
            } catch (Throwable ignored) {}
        }

        // 2. Check Geyser API
        if (geyserAvailable) {
            try {
                GeyserApi api = GeyserApi.api();
                if (api != null && api.isBedrockPlayer(uuid)) {
                    return true;
                }
            } catch (Throwable ignored) {}
        }

        // 3. Fallback check player name prefix
        try {
            Player player = Bukkit.getPlayer(uuid);
            if (player != null) {
                String name = player.getName();
                if (name.startsWith(".") || name.startsWith("*")) {
                    return true;
                }
            }
        } catch (Throwable ignored) {}

        return false;
    }

    public String getBedrockPlayerLanguage(UUID uuid) {
        if (uuid == null) return null;

        if (floodgateAvailable) {
            try {
                FloodgateApi api = FloodgateApi.getInstance();
                if (api != null) {
                    FloodgatePlayer fPlayer = api.getPlayer(uuid);
                    if (fPlayer != null && fPlayer.getLanguageCode() != null) {
                        return fPlayer.getLanguageCode();
                    }
                }
            } catch (Throwable ignored) {}
        }

        if (geyserAvailable) {
            try {
                GeyserApi api = GeyserApi.api();
                if (api != null) {
                    GeyserConnection conn = api.connectionByUuid(uuid);
                    if (conn != null && conn.languageCode() != null) {
                        return conn.languageCode();
                    }
                }
            } catch (Throwable ignored) {}
        }

        return null;
    }

    public boolean sendForm(UUID uuid, Form form) {
        if (uuid == null || form == null) return false;

        boolean sent = false;

        if (floodgateAvailable) {
            try {
                FloodgateApi api = FloodgateApi.getInstance();
                if (api != null && (api.isFloodgatePlayer(uuid) || isBedrockPlayer(uuid))) {
                    api.sendForm(uuid, form);
                    sent = true;
                }
            } catch (Throwable ignored) {}
        }

        if (!sent && geyserAvailable) {
            try {
                GeyserApi api = GeyserApi.api();
                if (api != null && (api.isBedrockPlayer(uuid) || isBedrockPlayer(uuid))) {
                    api.sendForm(uuid, form);
                    sent = true;
                }
            } catch (Throwable ignored) {}
        }

        return sent;
    }
}
