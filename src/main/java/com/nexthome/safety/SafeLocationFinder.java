package com.nexthome.safety;

import com.nexthome.NextHome;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.World;
import org.bukkit.block.Block;

import java.util.Optional;
import java.util.Set;

/**
 * Validates destination safety and searches for safe landing locations.
 */
public class SafeLocationFinder {

    private final NextHome plugin;

    private static final Set<Material> DANGEROUS_MATERIALS = Set.of(
            Material.LAVA,
            Material.FIRE,
            Material.SOUL_FIRE,
            Material.MAGMA_BLOCK,
            Material.CACTUS,
            Material.SWEET_BERRY_BUSH,
            Material.WITHER_ROSE,
            Material.POWDER_SNOW,
            Material.CAMPFIRE,
            Material.SOUL_CAMPFIRE,
            Material.COBWEB
    );

    public SafeLocationFinder(NextHome plugin) {
        this.plugin = plugin;
    }

    /**
     * Checks if the given location is safe to teleport to.
     *
     * @param location the location to evaluate
     * @return true if safe
     */
    public boolean isSafe(Location location) {
        if (location == null || location.getWorld() == null) {
            return false;
        }

        World world = location.getWorld();
        int x = location.getBlockX();
        int y = location.getBlockY();
        int z = location.getBlockZ();

        if (y <= world.getMinHeight() + 1 || y >= world.getMaxHeight() - 2) {
            return false;
        }

        Block feet = world.getBlockAt(x, y, z);
        Block head = world.getBlockAt(x, y + 1, z);
        Block ground = world.getBlockAt(x, y - 1, z);

        // Ground must be solid and not hazardous
        if (!isSolidGround(ground)) {
            return false;
        }

        // Feet must be passable and not hazardous
        if (!isPassableAndSafe(feet)) {
            return false;
        }

        // Head must be passable and not hazardous
        if (!isPassableAndSafe(head)) {
            return false;
        }

        return true;
    }

    /**
     * Finds a safe teleport destination at or near the target location.
     *
     * @param targetLoc target location
     * @return Optional containing safe location, or empty if none found
     */
    public Optional<Location> findSafeLocation(Location targetLoc) {
        if (targetLoc == null || targetLoc.getWorld() == null) {
            return Optional.empty();
        }

        if (isSafe(targetLoc)) {
            return Optional.of(targetLoc);
        }

        int maxRadius = plugin.getConfigManager().getMaxSearchRadius();
        World world = targetLoc.getWorld();
        int originX = targetLoc.getBlockX();
        int originY = targetLoc.getBlockY();
        int originZ = targetLoc.getBlockZ();

        Location bestLocation = null;
        double bestDistanceSq = Double.MAX_VALUE;

        int[] yOffsets = {0, 1, -1, 2, -2};

        for (int r = 1; r <= maxRadius; r++) {
            for (int dx = -r; dx <= r; dx++) {
                for (int dz = -r; dz <= r; dz++) {
                    if (Math.abs(dx) != r && Math.abs(dz) != r) {
                        continue; // Check outer boundary
                    }
                    for (int dy : yOffsets) {
                        int checkY = originY + dy;
                        if (checkY <= world.getMinHeight() + 1 || checkY >= world.getMaxHeight() - 2) {
                            continue;
                        }

                        Location candidate = new Location(
                                world,
                                originX + dx + 0.5,
                                checkY,
                                originZ + dz + 0.5,
                                targetLoc.getYaw(),
                                targetLoc.getPitch()
                        );

                        if (isSafe(candidate)) {
                            double distSq = candidate.distanceSquared(targetLoc);
                            if (distSq < bestDistanceSq) {
                                bestDistanceSq = distSq;
                                bestLocation = candidate;
                            }
                        }
                    }
                }
            }
            if (bestLocation != null) {
                return Optional.of(bestLocation);
            }
        }

        return Optional.ofNullable(bestLocation);
    }

    /**
     * Asynchronously finds a safe location using Folia region scheduling if needed.
     *
     * @param targetLoc target location
     * @return CompletableFuture containing safe location
     */
    public java.util.concurrent.CompletableFuture<Optional<Location>> findSafeLocationAsync(Location targetLoc) {
        if (targetLoc == null || targetLoc.getWorld() == null) {
            return java.util.concurrent.CompletableFuture.completedFuture(Optional.empty());
        }

        java.util.concurrent.CompletableFuture<Optional<Location>> future = new java.util.concurrent.CompletableFuture<>();

        if (plugin.getTaskScheduler().isFolia()) {
            plugin.getTaskScheduler().runRegion(targetLoc, taskWrapper -> {
                try {
                    future.complete(findSafeLocation(targetLoc));
                } catch (Throwable e) {
                    future.complete(Optional.of(targetLoc));
                }
            });
        } else {
            future.complete(findSafeLocation(targetLoc));
        }

        return future;
    }

    private boolean isSolidGround(Block block) {
        if (block == null) return false;
        Material type = block.getType();
        if (type == Material.AIR || type == Material.CAVE_AIR || type == Material.VOID_AIR || DANGEROUS_MATERIALS.contains(type)) {
            return false;
        }
        try {
            return block.isSolid();
        } catch (Throwable ignored) {
            return !isPassableAndSafe(block);
        }
    }

    private boolean isPassableAndSafe(Block block) {
        if (block == null) return false;
        Material type = block.getType();
        if (DANGEROUS_MATERIALS.contains(type)) {
            return false;
        }
        try {
            return block.isPassable();
        } catch (Throwable ignored) {
            return type == Material.AIR || type == Material.CAVE_AIR || type == Material.VOID_AIR;
        }
    }
}
