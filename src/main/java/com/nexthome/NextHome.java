package com.nexthome;

import com.nexthome.command.*;
import com.nexthome.config.ConfigManager;
import com.nexthome.hook.FloodgateHook;
import com.nexthome.hook.LuckPermsHook;
import com.nexthome.i18n.LocaleManager;
import com.nexthome.listener.ChatInputListener;
import com.nexthome.listener.JavaGuiListener;
import com.nexthome.listener.PlayerConnectionListener;
import com.nexthome.listener.WarmupProtectionListener;
import com.nexthome.manager.CooldownManager;
import com.nexthome.manager.HomeManager;
import com.nexthome.manager.LimitManager;
import com.nexthome.platform.bedrock.BedrockFormHandler;
import com.nexthome.safety.SafeLocationFinder;
import com.nexthome.scheduler.TaskScheduler;
import com.nexthome.storage.DatabaseManager;
import com.nexthome.storage.SQLiteStorage;
import com.nexthome.teleport.TeleportEngine;
import com.nexthome.teleport.WarmupManager;
import org.bukkit.Bukkit;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandMap;
import org.bukkit.command.TabCompleter;
import org.bukkit.permissions.Permission;
import org.bukkit.permissions.PermissionDefault;
import org.bukkit.plugin.java.JavaPlugin;

import java.sql.SQLException;
import java.util.List;

/**
 * NextHome - Next-generation dual-platform visual Home plugin for Paper / Folia 1.21.5+ (Java 21).
 */
public class NextHome extends JavaPlugin {

    private static NextHome instance;

    private TaskScheduler taskScheduler;
    private ConfigManager configManager;
    private LocaleManager localeManager;
    private DatabaseManager databaseManager;
    private SQLiteStorage sqliteStorage;
    private HomeManager homeManager;
    private LimitManager limitManager;
    private CooldownManager cooldownManager;
    private SafeLocationFinder safeLocationFinder;
    private WarmupManager warmupManager;
    private TeleportEngine teleportEngine;
    private FloodgateHook floodgateHook;
    private LuckPermsHook luckPermsHook;
    private BedrockFormHandler bedrockFormHandler;
    private com.nexthome.platform.java.JavaDialogHandler javaDialogHandler;
    private com.nexthome.storage.HuskHomesMigrator huskHomesMigrator;

    @Override
    public void onEnable() {
        instance = this;

        // 1. Initialize Task Scheduler & Config
        this.taskScheduler = new TaskScheduler(this);
        this.configManager = new ConfigManager(this);
        this.configManager.loadConfig();

        // 2. Initialize i18n
        this.localeManager = new LocaleManager(this);
        this.localeManager.loadLanguages();

        // 3. Initialize SQLite Database & Storage
        this.databaseManager = new DatabaseManager(this);
        try {
            this.databaseManager.initialize();
            getLogger().info("SQLite Database (database.db) initialized successfully.");
        } catch (SQLException e) {
            getLogger().severe("Failed to initialize SQLite database: " + e.getMessage());
        }
        this.sqliteStorage = new SQLiteStorage(this, databaseManager);

        // 4. Initialize Core Managers
        this.homeManager = new HomeManager(this, sqliteStorage);
        this.homeManager.loadAllHomes();

        this.limitManager = new LimitManager(this);
        this.cooldownManager = new CooldownManager(this);
        this.safeLocationFinder = new SafeLocationFinder(this);
        this.warmupManager = new WarmupManager(this);
        this.teleportEngine = new TeleportEngine(this);

        // 5. Initialize Dual-Platform & Permissions Hooks
        this.floodgateHook = new FloodgateHook();
        this.luckPermsHook = new LuckPermsHook();
        this.bedrockFormHandler = new BedrockFormHandler(this);
        this.javaDialogHandler = new com.nexthome.platform.java.JavaDialogHandler(this);
        this.huskHomesMigrator = new com.nexthome.storage.HuskHomesMigrator(this);

        if (floodgateHook.isBedrockSupported()) {
            getLogger().info("Geyser/Floodgate detected! Bedrock Cumulus Native Forms enabled.");
        } else {
            getLogger().info("Bedrock integration ready (standby mode).");
        }

        if (javaDialogHandler.isNativeDialogSupported()) {
            getLogger().info("Paper 26.2+ Native Dialog API detected! Java Native Dialog Screens enabled.");
        }

        if (luckPermsHook.isLuckPermsAvailable()) {
            getLogger().info("LuckPerms API detected! Dynamic permission nodes enabled.");
        }

        // 6. Register Event Listeners
        getServer().getPluginManager().registerEvents(new PlayerConnectionListener(this), this);
        getServer().getPluginManager().registerEvents(new WarmupProtectionListener(this), this);
        getServer().getPluginManager().registerEvents(new JavaGuiListener(this), this);
        getServer().getPluginManager().registerEvents(new ChatInputListener(this), this);

        // 7. Register Permissions & Commands
        registerPermissions();
        registerCommand("home", "Open home GUI or teleport to home", "/home [name]", List.of(), new HomeCommand(this), new HomeCommand(this));
        registerCommand("sethome", "Create a home at current location", "/sethome [name]", List.of("createhome"), new SetHomeCommand(this), new SetHomeCommand(this));
        registerCommand("delhome", "Delete a home", "/delhome [name]", List.of("deletehome", "rmhome"), new DelHomeCommand(this), new DelHomeCommand(this));
        registerCommand("homes", "List player homes or open GUI", "/homes", List.of("homelist"), new HomesCommand(this), new HomesCommand(this));
        registerCommand("nexthome", "NextHome administrative management", "/nexthome [reload|list|delete|tp]", List.of("nhome"), new NextHomeCommand(this), new NextHomeCommand(this));

        // 8. Status Banner
        getLogger().info("==================================================");
        getLogger().info(" NextHome v" + getPluginMeta().getVersion());
        getLogger().info(" Author: TWJohnJohn20116");
        getLogger().info(" Folia Multi-threading: " + (taskScheduler.isFolia() ? "ACTIVE" : "STANDALONE PAPER"));
        getLogger().info(" Bedrock Support: " + (floodgateHook.isBedrockSupported() ? "GEYSER / FLOODGATE" : "STANDBY"));
        getLogger().info(" Dialog System: " + (javaDialogHandler.isNativeDialogSupported() ? "PAPER NATIVE DIALOGS" : "CHEST GUI FALLBACK"));
        getLogger().info(" Database: SQLite (database.db)");
        getLogger().info(" Language System: " + configManager.getLanguage() + " (Default: " + configManager.getDefaultLanguage() + ")");
        getLogger().info("==================================================");
    }

    @Override
    public void onDisable() {
        if (databaseManager != null) {
            databaseManager.close();
        }
        getLogger().info("NextHome disabled successfully.");
    }

    public void reloadAll() {
        configManager.loadConfig();
        localeManager.loadLanguages();
        if (homeManager != null) {
            homeManager.loadAllHomes();
        }
    }

    private void registerPermissions() {
        registerPerm("nexthome.use", "Allows using /home, /sethome, /delhome, /homes", PermissionDefault.TRUE);
        registerPerm("nexthome.admin", "Allows reloading plugin and admin management features", PermissionDefault.OP);
        registerPerm("nexthome.bypass.warmup", "Bypasses teleport warmup delay", PermissionDefault.OP);
        registerPerm("nexthome.bypass.cooldown", "Bypasses teleport cooldown", PermissionDefault.OP);
        registerPerm("nexthome.bypass.safety", "Allows teleporting to unsafe locations", PermissionDefault.OP);
        registerPerm("nexthome.bypass.limit", "Allows unlimited homes", PermissionDefault.OP);
    }

    private void registerPerm(String name, String desc, PermissionDefault def) {
        if (getServer().getPluginManager().getPermission(name) == null) {
            getServer().getPluginManager().addPermission(new Permission(name, desc, def));
        }
    }

    private void registerCommand(String name, String description, String usage, List<String> aliases, CommandExecutor executor, TabCompleter completer) {
        CommandMap commandMap = Bukkit.getCommandMap();
        NextHomeCommandWrapper cmd = new NextHomeCommandWrapper(name, description, usage, aliases, executor, completer);
        commandMap.register("nexthome", cmd);
    }

    public static NextHome getInstance() {
        return instance;
    }

    public TaskScheduler getTaskScheduler() {
        return taskScheduler;
    }

    public ConfigManager getConfigManager() {
        return configManager;
    }

    public LocaleManager getLocaleManager() {
        return localeManager;
    }

    public DatabaseManager getDatabaseManager() {
        return databaseManager;
    }

    public SQLiteStorage getSqliteStorage() {
        return sqliteStorage;
    }

    public HomeManager getHomeManager() {
        return homeManager;
    }

    public LimitManager getLimitManager() {
        return limitManager;
    }

    public CooldownManager getCooldownManager() {
        return cooldownManager;
    }

    public SafeLocationFinder getSafeLocationFinder() {
        return safeLocationFinder;
    }

    public WarmupManager getWarmupManager() {
        return warmupManager;
    }

    public TeleportEngine getTeleportEngine() {
        return teleportEngine;
    }

    public FloodgateHook getFloodgateHook() {
        return floodgateHook;
    }

    public LuckPermsHook getLuckPermsHook() {
        return luckPermsHook;
    }

    public BedrockFormHandler getBedrockFormHandler() {
        return bedrockFormHandler;
    }

    public com.nexthome.platform.java.JavaDialogHandler getJavaDialogHandler() {
        return javaDialogHandler;
    }

    public com.nexthome.storage.HuskHomesMigrator getHuskHomesMigrator() {
        return huskHomesMigrator;
    }
}
