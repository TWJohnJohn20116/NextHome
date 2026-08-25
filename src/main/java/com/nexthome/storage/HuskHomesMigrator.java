package com.nexthome.storage;

import com.nexthome.NextHome;
import com.nexthome.model.Home;
import org.bukkit.Material;

import java.io.File;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;

/**
 * Migrator utility to import home data from HuskHomes SQLite database (HuskHomesData.db).
 */
public class HuskHomesMigrator {

    private final NextHome plugin;

    public HuskHomesMigrator(NextHome plugin) {
        this.plugin = plugin;
    }

    public record MigrationResult(int totalImported, int totalPlayers, boolean success, String errorMessage) {}

    /**
     * Asynchronously imports homes from a HuskHomes database file.
     *
     * @param dbFile the HuskHomesData.db file
     * @return CompletableFuture with MigrationResult
     */
    public CompletableFuture<MigrationResult> importFromHuskHomes(File dbFile) {
        CompletableFuture<MigrationResult> future = new CompletableFuture<>();

        plugin.getTaskScheduler().runAsync(() -> {
            if (dbFile == null || !dbFile.exists()) {
                future.complete(new MigrationResult(0, 0, false, "Database file not found: " + (dbFile != null ? dbFile.getAbsolutePath() : "null")));
                return;
            }

            String url = "jdbc:sqlite:" + dbFile.getAbsolutePath();
            String querySql = """
                SELECT
                    h.owner_uuid AS uuid,
                    sp.name AS home_name,
                    p.world_name AS world,
                    p.x AS x,
                    p.y AS y,
                    p.z AS z,
                    p.yaw AS yaw,
                    p.pitch AS pitch,
                    sp.timestamp AS created_at
                FROM huskhomes_homes h
                JOIN huskhomes_saved_positions sp ON h.saved_position_id = sp.id
                JOIN huskhomes_position_data p ON sp.position_id = p.id;
                """;

            List<Home> importedHomes = new ArrayList<>();

            try (Connection conn = DriverManager.getConnection(url);
                 Statement stmt = conn.createStatement();
                 ResultSet rs = stmt.executeQuery(querySql)) {

                while (rs.next()) {
                    String rawUuid = rs.getString("uuid");
                    String homeName = rs.getString("home_name");
                    String world = rs.getString("world");
                    double x = rs.getDouble("x");
                    double y = rs.getDouble("y");
                    double z = rs.getDouble("z");
                    float yaw = rs.getFloat("yaw");
                    float pitch = rs.getFloat("pitch");
                    long createdAt = System.currentTimeMillis();

                    try {
                        String tsStr = rs.getString("created_at");
                        if (tsStr != null) {
                            if (tsStr.matches("^\\d+$")) {
                                createdAt = Long.parseLong(tsStr);
                            } else {
                                Timestamp ts = Timestamp.valueOf(tsStr);
                                createdAt = ts.getTime();
                            }
                        }
                    } catch (Throwable ignored) {}

                    UUID ownerUuid;
                    try {
                        ownerUuid = UUID.fromString(rawUuid);
                    } catch (IllegalArgumentException e) {
                        continue;
                    }

                    Home home = new Home(ownerUuid, homeName, world, x, y, z, yaw, pitch, Material.RED_BED, createdAt);
                    importedHomes.add(home);
                }

            } catch (SQLException e) {
                future.complete(new MigrationResult(0, 0, false, "SQL Error: " + e.getMessage()));
                return;
            }

            if (importedHomes.isEmpty()) {
                future.complete(new MigrationResult(0, 0, true, "No homes found in source database."));
                return;
            }

            // Save all to NextHome database & in-memory cache
            int count = 0;
            java.util.Set<UUID> playerUuids = new java.util.HashSet<>();

            for (Home home : importedHomes) {
                try {
                    plugin.getHomeManager().setHome(home).join();
                    playerUuids.add(home.getOwnerUuid());
                    count++;
                } catch (Throwable t) {
                    plugin.getLogger().warning("Failed to migrate home " + home.getName() + " for " + home.getOwnerUuid());
                }
            }

            future.complete(new MigrationResult(count, playerUuids.size(), true, null));
        });

        return future;
    }
}
