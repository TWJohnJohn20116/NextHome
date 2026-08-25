package com.nexthome.storage;

import com.nexthome.NextHome;
import com.nexthome.model.Home;
import org.bukkit.Location;
import org.bukkit.Material;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.*;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Handles asynchronous data access operations for homes stored in SQLite.
 */
public class SQLiteStorage {

    private final NextHome plugin;
    private final DatabaseManager databaseManager;

    public SQLiteStorage(NextHome plugin, DatabaseManager databaseManager) {
        this.plugin = plugin;
        this.databaseManager = databaseManager;
    }

    /**
     * Asynchronously loads all homes for a specific player UUID.
     */
    public CompletableFuture<List<Home>> loadHomes(UUID uuid) {
        CompletableFuture<List<Home>> future = new CompletableFuture<>();
        plugin.getTaskScheduler().runAsync(() -> {
            List<Home> list = new ArrayList<>();
            String sql = "SELECT home_name, world, x, y, z, yaw, pitch, icon_material, created_at FROM nexthome_homes WHERE uuid = ?;";

            try (Connection conn = databaseManager.getConnection();
                 PreparedStatement stmt = conn.prepareStatement(sql)) {
                stmt.setString(1, uuid.toString());
                try (ResultSet rs = stmt.executeQuery()) {
                    while (rs.next()) {
                        String name = rs.getString("home_name");
                        String world = rs.getString("world");
                        double x = rs.getDouble("x");
                        double y = rs.getDouble("y");
                        double z = rs.getDouble("z");
                        float yaw = rs.getFloat("yaw");
                        float pitch = rs.getFloat("pitch");
                        String matName = rs.getString("icon_material");
                        long createdAt = rs.getLong("created_at");

                        Material mat = Material.matchMaterial(matName);
                        if (mat == null) {
                            mat = Material.RED_BED;
                        }

                        list.add(new Home(uuid, name, world, x, y, z, yaw, pitch, mat, createdAt));
                    }
                }
                future.complete(list);
            } catch (SQLException e) {
                plugin.getLogger().severe("Failed to load homes for " + uuid + ": " + e.getMessage());
                future.completeExceptionally(e);
            }
        });
        return future;
    }

    /**
     * Asynchronously loads all homes in the database for all players.
     */
    public CompletableFuture<Map<UUID, Map<String, Home>>> loadAllHomes() {
        CompletableFuture<Map<UUID, Map<String, Home>>> future = new CompletableFuture<>();
        plugin.getTaskScheduler().runAsync(() -> {
            Map<UUID, Map<String, Home>> map = new ConcurrentHashMap<>();
            String sql = "SELECT uuid, home_name, world, x, y, z, yaw, pitch, icon_material, created_at FROM nexthome_homes;";

            try (Connection conn = databaseManager.getConnection();
                 PreparedStatement stmt = conn.prepareStatement(sql);
                 ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    UUID uuid = UUID.fromString(rs.getString("uuid"));
                    String name = rs.getString("home_name");
                    String world = rs.getString("world");
                    double x = rs.getDouble("x");
                    double y = rs.getDouble("y");
                    double z = rs.getDouble("z");
                    float yaw = rs.getFloat("yaw");
                    float pitch = rs.getFloat("pitch");
                    String matName = rs.getString("icon_material");
                    long createdAt = rs.getLong("created_at");

                    Material mat = Material.matchMaterial(matName);
                    if (mat == null) {
                        mat = Material.RED_BED;
                    }

                    Home home = new Home(uuid, name, world, x, y, z, yaw, pitch, mat, createdAt);
                    map.computeIfAbsent(uuid, k -> new ConcurrentHashMap<>()).put(name.toLowerCase(Locale.ROOT), home);
                }
                future.complete(map);
            } catch (SQLException e) {
                plugin.getLogger().severe("Failed to load all homes: " + e.getMessage());
                future.completeExceptionally(e);
            }
        });
        return future;
    }

    /**
     * Asynchronously saves or updates a home.
     */
    public CompletableFuture<Void> saveHome(Home home) {
        CompletableFuture<Void> future = new CompletableFuture<>();
        plugin.getTaskScheduler().runAsync(() -> {
            String sql = """
                INSERT INTO nexthome_homes (uuid, home_name, world, x, y, z, yaw, pitch, icon_material, created_at)
                VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
                ON CONFLICT(uuid, home_name) DO UPDATE SET
                    world = excluded.world,
                    x = excluded.x,
                    y = excluded.y,
                    z = excluded.z,
                    yaw = excluded.yaw,
                    pitch = excluded.pitch,
                    icon_material = excluded.icon_material;
                """;

            try (Connection conn = databaseManager.getConnection();
                 PreparedStatement stmt = conn.prepareStatement(sql)) {
                stmt.setString(1, home.getOwnerUuid().toString());
                stmt.setString(2, home.getName());
                stmt.setString(3, home.getWorldName());
                stmt.setDouble(4, home.getX());
                stmt.setDouble(5, home.getY());
                stmt.setDouble(6, home.getZ());
                stmt.setFloat(7, home.getYaw());
                stmt.setFloat(8, home.getPitch());
                stmt.setString(9, home.getIconMaterial().name());
                stmt.setLong(10, home.getCreatedAt());

                stmt.executeUpdate();
                future.complete(null);
            } catch (SQLException e) {
                plugin.getLogger().severe("Failed to save home " + home.getName() + " for " + home.getOwnerUuid() + ": " + e.getMessage());
                future.completeExceptionally(e);
            }
        });
        return future;
    }

    /**
     * Asynchronously deletes a home by UUID and home name.
     */
    public CompletableFuture<Boolean> deleteHome(UUID uuid, String homeName) {
        CompletableFuture<Boolean> future = new CompletableFuture<>();
        plugin.getTaskScheduler().runAsync(() -> {
            String sql = "DELETE FROM nexthome_homes WHERE uuid = ? AND home_name = ? COLLATE NOCASE;";

            try (Connection conn = databaseManager.getConnection();
                 PreparedStatement stmt = conn.prepareStatement(sql)) {
                stmt.setString(1, uuid.toString());
                stmt.setString(2, homeName);
                int affected = stmt.executeUpdate();
                future.complete(affected > 0);
            } catch (SQLException e) {
                plugin.getLogger().severe("Failed to delete home " + homeName + " for " + uuid + ": " + e.getMessage());
                future.completeExceptionally(e);
            }
        });
        return future;
    }

    /**
     * Asynchronously renames a home.
     */
    public CompletableFuture<Void> renameHome(UUID uuid, String oldName, String newName) {
        CompletableFuture<Void> future = new CompletableFuture<>();
        plugin.getTaskScheduler().runAsync(() -> {
            String sql = "UPDATE nexthome_homes SET home_name = ? WHERE uuid = ? AND home_name = ? COLLATE NOCASE;";

            try (Connection conn = databaseManager.getConnection();
                 PreparedStatement stmt = conn.prepareStatement(sql)) {
                stmt.setString(1, newName);
                stmt.setString(2, uuid.toString());
                stmt.setString(3, oldName);
                stmt.executeUpdate();
                future.complete(null);
            } catch (SQLException e) {
                plugin.getLogger().severe("Failed to rename home " + oldName + " to " + newName + " for " + uuid + ": " + e.getMessage());
                future.completeExceptionally(e);
            }
        });
        return future;
    }
}
