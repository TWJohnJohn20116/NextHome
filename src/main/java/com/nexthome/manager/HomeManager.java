package com.nexthome.manager;

import com.nexthome.NextHome;
import com.nexthome.i18n.LocaleManager;
import com.nexthome.i18n.MessageKey;
import com.nexthome.model.Home;
import com.nexthome.model.PendingChatInput;
import com.nexthome.scheduler.ScheduledTaskWrapper;
import com.nexthome.storage.SQLiteStorage;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.entity.Player;

import java.util.*;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.TimeUnit;
import java.util.function.Consumer;

/**
 * High-performance thread-safe Home Manager maintaining in-memory cache and syncing with SQLite storage.
 */
public class HomeManager {

    private final NextHome plugin;
    private final SQLiteStorage storage;
    private final Map<UUID, Map<String, Home>> cache = new ConcurrentHashMap<>();
    private final Map<UUID, PendingChatInput> pendingChatInputs = new ConcurrentHashMap<>();

    public HomeManager(NextHome plugin, SQLiteStorage storage) {
        this.plugin = plugin;
        this.storage = storage;
    }

    /**
     * Asynchronously loads homes for a player and populates in-memory cache.
     */
    public CompletableFuture<Void> loadPlayerHomes(UUID uuid) {
        return storage.loadHomes(uuid).thenAccept(homes -> {
            Map<String, Home> map = new ConcurrentHashMap<>();
            for (Home home : homes) {
                map.put(home.getName().toLowerCase(Locale.ROOT), home);
            }
            cache.put(uuid, map);
        });
    }

    /**
     * Loads all homes from the database into memory.
     */
    public CompletableFuture<Void> loadAllHomes() {
        return storage.loadAllHomes().thenAccept(all -> {
            cache.clear();
            cache.putAll(all);
        });
    }

    /**
     * Unloads a player's cached homes on quit to save memory if desired.
     */
    public void unloadPlayerHomes(UUID uuid) {
        // Keep in cache or clear pending input
        cancelChatInput(uuid);
    }

    /**
     * Gets all homes owned by a player.
     */
    public Collection<Home> getHomes(UUID uuid) {
        if (uuid == null) return Collections.emptyList();
        Map<String, Home> map = cache.get(uuid);
        if (map == null) return Collections.emptyList();
        List<Home> list = new ArrayList<>(map.values());
        list.sort(Comparator.comparing(Home::getCreatedAt));
        return list;
    }

    /**
     * Retrieves a home by owner UUID and home name (case-insensitive).
     */
    public Home getHome(UUID uuid, String name) {
        if (uuid == null || name == null) return null;
        Map<String, Home> map = cache.get(uuid);
        if (map == null) return null;
        return map.get(name.toLowerCase(Locale.ROOT));
    }

    /**
     * Returns the total number of homes owned by a player.
     */
    public int getHomeCount(UUID uuid) {
        if (uuid == null) return 0;
        Map<String, Home> map = cache.get(uuid);
        return map != null ? map.size() : 0;
    }

    /**
     * Adds or replaces a home.
     */
    public CompletableFuture<Void> setHome(Home home) {
        if (home == null) return CompletableFuture.completedFuture(null);
        Map<String, Home> map = cache.computeIfAbsent(home.getOwnerUuid(), k -> new ConcurrentHashMap<>());
        map.put(home.getName().toLowerCase(Locale.ROOT), home);
        return storage.saveHome(home);
    }

    /**
     * Deletes a home.
     */
    public CompletableFuture<Boolean> deleteHome(UUID uuid, String name) {
        if (uuid == null || name == null) return CompletableFuture.completedFuture(false);
        Map<String, Home> map = cache.get(uuid);
        if (map != null) {
            map.remove(name.toLowerCase(Locale.ROOT));
        }
        return storage.deleteHome(uuid, name);
    }

    /**
     * Renames an existing home.
     */
    public CompletableFuture<Void> renameHome(UUID uuid, String oldName, String newName) {
        if (uuid == null || oldName == null || newName == null) return CompletableFuture.completedFuture(null);
        Map<String, Home> map = cache.get(uuid);
        if (map != null) {
            Home home = map.remove(oldName.toLowerCase(Locale.ROOT));
            if (home != null) {
                home.setName(newName);
                map.put(newName.toLowerCase(Locale.ROOT), home);
            }
        }
        return storage.renameHome(uuid, oldName, newName);
    }

    /**
     * Updates the location of an existing home to a new location.
     */
    public CompletableFuture<Void> updateHomeLocation(UUID uuid, String name, Location loc) {
        Home home = getHome(uuid, name);
        if (home != null && loc != null) {
            home.updateLocation(loc);
            return storage.saveHome(home);
        }
        return CompletableFuture.completedFuture(null);
    }

    /**
     * Updates the icon material of an existing home.
     */
    public CompletableFuture<Void> updateHomeIcon(UUID uuid, String name, Material icon) {
        Home home = getHome(uuid, name);
        if (home != null && icon != null) {
            home.setIconMaterial(icon);
            return storage.saveHome(home);
        }
        return CompletableFuture.completedFuture(null);
    }

    /**
     * Starts a pending chat input session (e.g. rename or create home).
     */
    public void startChatInput(Player player, PendingChatInput.InputType type, String targetHomeName, Consumer<String> onInput, Runnable onCancel) {
        if (player == null) return;
        UUID uuid = player.getUniqueId();
        cancelChatInput(uuid);

        ScheduledTaskWrapper timeoutTask = plugin.getTaskScheduler().runAsyncDelayed(() -> {
            PendingChatInput pending = pendingChatInputs.remove(uuid);
            if (pending != null) {
                if (player.isOnline()) {
                    plugin.getLocaleManager().sendMessage(player, MessageKey.CHAT_INPUT_TIMEOUT);
                }
                if (onCancel != null) {
                    onCancel.run();
                }
            }
        }, 30, TimeUnit.SECONDS);

        PendingChatInput session = new PendingChatInput(type, targetHomeName, onInput, onCancel, timeoutTask);
        pendingChatInputs.put(uuid, session);
    }

    public PendingChatInput getPendingChatInput(UUID uuid) {
        if (uuid == null) return null;
        return pendingChatInputs.get(uuid);
    }

    public void removePendingChatInput(UUID uuid) {
        if (uuid != null) {
            pendingChatInputs.remove(uuid);
        }
    }

    public void cancelChatInput(UUID uuid) {
        PendingChatInput session = pendingChatInputs.remove(uuid);
        if (session != null) {
            session.cancel();
        }
    }
}
