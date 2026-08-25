package com.nexthome.config;

import com.nexthome.NextHome;
import org.bukkit.Material;
import org.bukkit.configuration.file.FileConfiguration;

/**
 * Manages configuration loading, defaults, and getters for NextHome.
 */
public class ConfigManager {

    private final NextHome plugin;

    private String language;
    private String defaultLanguage;
    private int defaultMaxHomes;

    private int warmupSeconds;
    private int cooldownSeconds;
    private boolean cancelOnMove;
    private boolean restartWarmupOnMove;
    private double moveThreshold;
    private boolean cancelOnDamage;

    private boolean checkDestination;
    private boolean preventUnsafeTeleport;
    private int maxSearchRadius;

    private boolean particlesEnabled;
    private String warmupParticle;
    private String teleportParticle;
    private int particleCount;

    private boolean soundsEnabled;
    private boolean openGuiOnSingleHome;
    private boolean preferNativeDialog;
    private Material defaultHomeIcon;

    public ConfigManager(NextHome plugin) {
        this.plugin = plugin;
    }

    public void loadConfig() {
        plugin.saveDefaultConfig();
        plugin.reloadConfig();
        FileConfiguration config = plugin.getConfig();

        this.language = config.getString("general.language", "auto");
        this.defaultLanguage = config.getString("general.default-language", "zh_TW");
        this.defaultMaxHomes = config.getInt("homes.default-max-homes", 3);
        this.openGuiOnSingleHome = config.getBoolean("homes.open-gui-on-single-home", true);
        this.preferNativeDialog = config.getBoolean("homes.prefer-native-dialog", true);

        String defaultIconName = config.getString("homes.default-icon", "RED_BED");
        Material matchedIcon = Material.matchMaterial(defaultIconName);
        this.defaultHomeIcon = matchedIcon != null ? matchedIcon : Material.RED_BED;

        this.warmupSeconds = config.getInt("teleport.warmup-seconds", 3);
        this.cooldownSeconds = config.getInt("teleport.cooldown-seconds", 5);
        this.cancelOnMove = config.getBoolean("teleport.cancel-on-move", true);
        this.restartWarmupOnMove = config.getBoolean("teleport.restart-warmup-on-move", false);
        this.moveThreshold = config.getDouble("teleport.move-threshold", 0.5);
        this.cancelOnDamage = config.getBoolean("teleport.cancel-on-damage", true);

        this.checkDestination = config.getBoolean("safety.check-destination", true);
        this.preventUnsafeTeleport = config.getBoolean("safety.prevent-unsafe-teleport", true);
        this.maxSearchRadius = config.getInt("safety.max-search-radius", 3);

        this.particlesEnabled = config.getBoolean("effects.particles.enabled", true);
        this.warmupParticle = config.getString("effects.particles.warmup", "PORTAL");
        this.teleportParticle = config.getString("effects.particles.teleport", "PORTAL");
        this.particleCount = config.getInt("effects.particles.count", 30);

        this.soundsEnabled = config.getBoolean("effects.sounds.enabled", true);
    }

    public String getLanguage() {
        return language;
    }

    public String getDefaultLanguage() {
        return defaultLanguage;
    }

    public int getDefaultMaxHomes() {
        return defaultMaxHomes;
    }

    public boolean isOpenGuiOnSingleHome() {
        return openGuiOnSingleHome;
    }

    public boolean isPreferNativeDialog() {
        return preferNativeDialog;
    }

    public Material getDefaultHomeIcon() {
        return defaultHomeIcon;
    }

    public int getWarmupSeconds() {
        return warmupSeconds;
    }

    public int getCooldownSeconds() {
        return cooldownSeconds;
    }

    public boolean isCancelOnMove() {
        return cancelOnMove;
    }

    public boolean isRestartWarmupOnMove() {
        return restartWarmupOnMove;
    }

    public double getMoveThreshold() {
        return moveThreshold;
    }

    public boolean isCancelOnDamage() {
        return cancelOnDamage;
    }

    public boolean isCheckDestination() {
        return checkDestination;
    }

    public boolean isPreventUnsafeTeleport() {
        return preventUnsafeTeleport;
    }

    public int getMaxSearchRadius() {
        return maxSearchRadius;
    }

    public boolean isParticlesEnabled() {
        return particlesEnabled;
    }

    public String getWarmupParticle() {
        return warmupParticle;
    }

    public String getTeleportParticle() {
        return teleportParticle;
    }

    public int getParticleCount() {
        return particleCount;
    }

    public boolean isSoundsEnabled() {
        return soundsEnabled;
    }
}
