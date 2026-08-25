package com.nexthome.i18n;

import com.nexthome.NextHome;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.minimessage.MiniMessage;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import net.kyori.adventure.text.minimessage.tag.resolver.TagResolver;
import org.bukkit.command.CommandSender;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.entity.Player;

import java.io.File;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Handles multi-language loading, player locale detection, and MiniMessage parsing.
 */
public class LocaleManager {

    private final NextHome plugin;
    private final Map<String, YamlConfiguration> languages = new ConcurrentHashMap<>();
    private final MiniMessage miniMessage = MiniMessage.miniMessage();
    private String defaultLanguage = "zh_TW";
    private boolean autoDetect = true;

    public LocaleManager(NextHome plugin) {
        this.plugin = plugin;
    }

    /**
     * Loads all language files from plugin directory and bundled resources.
     */
    public void loadLanguages() {
        languages.clear();
        File langDir = new File(plugin.getDataFolder(), "languages");
        if (!langDir.exists()) {
            langDir.mkdirs();
        }

        List<String> defaultLangs = List.of("zh_TW.yml", "zh_CN.yml", "en_US.yml");
        for (String langFile : defaultLangs) {
            File file = new File(langDir, langFile);
            if (!file.exists()) {
                plugin.saveResource("languages/" + langFile, false);
            }
        }

        File[] files = langDir.listFiles((dir, name) -> name.endsWith(".yml"));
        if (files != null) {
            for (File file : files) {
                String code = file.getName().substring(0, file.getName().length() - 4);
                YamlConfiguration config = YamlConfiguration.loadConfiguration(file);
                languages.put(code.toLowerCase(Locale.ROOT), config);
            }
        }

        this.autoDetect = "auto".equalsIgnoreCase(plugin.getConfigManager().getLanguage());
        this.defaultLanguage = plugin.getConfigManager().getDefaultLanguage().toLowerCase(Locale.ROOT);
    }

    /**
     * Resolves the language code for a player automatically based on client settings.
     *
     * @param player the player
     * @return language code (e.g. "zh_tw", "zh_cn", "en_us")
     */
    public String resolveLanguageCode(Player player) {
        if (!autoDetect || player == null) {
            return defaultLanguage;
        }

        // 1. Check Bedrock Client language first if player is Bedrock Edition
        if (plugin.getFloodgateHook() != null && plugin.getFloodgateHook().isBedrockPlayer(player)) {
            String bedrockLang = plugin.getFloodgateHook().getBedrockPlayerLanguage(player.getUniqueId());
            if (bedrockLang != null && !bedrockLang.isEmpty()) {
                String match = matchLanguageCode(bedrockLang);
                if (match != null) {
                    return match;
                }
            }
        }

        // 2. Check Java Client language via player.locale()
        try {
            Locale playerLocale = player.locale();
            if (playerLocale != null) {
                String match = matchLocale(playerLocale);
                if (match != null) {
                    return match;
                }
            }
        } catch (Throwable ignored) {}

        return defaultLanguage;
    }

    private String matchLocale(Locale playerLocale) {
        String lang = playerLocale.getLanguage().toLowerCase(Locale.ROOT);
        String country = playerLocale.getCountry().toLowerCase(Locale.ROOT);
        String full = (lang + "_" + country).toLowerCase(Locale.ROOT);

        if (languages.containsKey(full)) {
            return full;
        }

        if ("zh".equals(lang)) {
            if (full.contains("tw") || full.contains("hk") || full.contains("mo") || full.contains("hant")) {
                return "zh_tw";
            }
            return "zh_cn";
        } else if ("en".equals(lang)) {
            return "en_us";
        }

        return null;
    }

    private String matchLanguageCode(String rawCode) {
        String cleaned = rawCode.toLowerCase(Locale.ROOT).replace("-", "_");
        if (languages.containsKey(cleaned)) {
            return cleaned;
        }
        if (cleaned.startsWith("zh")) {
            if (cleaned.contains("tw") || cleaned.contains("hk") || cleaned.contains("mo") || cleaned.contains("hant")) {
                return "zh_tw";
            }
            return "zh_cn";
        }
        if (cleaned.startsWith("en")) {
            return "en_us";
        }
        return null;
    }

    public String getRawString(Player player, MessageKey key) {
        String langCode = resolveLanguageCode(player);
        return getRawString(langCode, key);
    }

    public String getRawString(String langCode, MessageKey key) {
        YamlConfiguration config = languages.get(langCode.toLowerCase(Locale.ROOT));
        if (config == null) {
            config = languages.get(defaultLanguage);
        }
        if (config == null && !languages.isEmpty()) {
            config = languages.values().iterator().next();
        }
        if (config == null) {
            return "<red>Missing language configuration!</red>";
        }

        return config.getString(key.getPath(), "<red>Missing translation: " + key.getPath() + "</red>");
    }

    public String getPrefix(String langCode) {
        return getRawString(langCode, MessageKey.PREFIX);
    }

    public Component getComponent(Player player, MessageKey key, TagResolver... tags) {
        String langCode = resolveLanguageCode(player);
        String prefix = getPrefix(langCode);
        String raw = getRawString(langCode, key);
        return miniMessage.deserialize(prefix + raw, tags);
    }

    public Component getComponentWithoutPrefix(Player player, MessageKey key, TagResolver... tags) {
        String langCode = resolveLanguageCode(player);
        String raw = getRawString(langCode, key);
        return miniMessage.deserialize(raw, tags);
    }

    public void sendMessage(CommandSender sender, MessageKey key, TagResolver... tags) {
        if (sender instanceof Player player) {
            player.sendMessage(getComponent(player, key, tags));
        } else {
            String prefix = getPrefix(defaultLanguage);
            String raw = getRawString(defaultLanguage, key);
            sender.sendMessage(miniMessage.deserialize(prefix + raw, tags));
        }
    }

    public void sendRawMessage(CommandSender sender, MessageKey key, TagResolver... tags) {
        if (sender instanceof Player player) {
            player.sendMessage(getComponentWithoutPrefix(player, key, tags));
        } else {
            String raw = getRawString(defaultLanguage, key);
            sender.sendMessage(miniMessage.deserialize(raw, tags));
        }
    }

    public void sendActionBar(Player player, MessageKey key, TagResolver... tags) {
        if (player != null && player.isOnline()) {
            player.sendActionBar(getComponentWithoutPrefix(player, key, tags));
        }
    }

    public static TagResolver p(String key, Object value) {
        return Placeholder.parsed(key, String.valueOf(value));
    }

    public MiniMessage getMiniMessage() {
        return miniMessage;
    }

    public Map<String, YamlConfiguration> getLanguages() {
        return languages;
    }
}
