package com.nexthome.model;

import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.World;

import java.util.Objects;
import java.util.UUID;

/**
 * Model representing a player's home location and visual customization.
 */
public class Home {

    private final UUID ownerUuid;
    private String name;
    private String worldName;
    private double x;
    private double y;
    private double z;
    private float yaw;
    private float pitch;
    private Material iconMaterial;
    private final long createdAt;

    public Home(UUID ownerUuid, String name, String worldName, double x, double y, double z, float yaw, float pitch, Material iconMaterial, long createdAt) {
        this.ownerUuid = Objects.requireNonNull(ownerUuid, "ownerUuid cannot be null");
        this.name = Objects.requireNonNull(name, "name cannot be null");
        this.worldName = Objects.requireNonNull(worldName, "worldName cannot be null");
        this.x = x;
        this.y = y;
        this.z = z;
        this.yaw = yaw;
        this.pitch = pitch;
        this.iconMaterial = iconMaterial != null ? iconMaterial : Material.RED_BED;
        this.createdAt = createdAt > 0 ? createdAt : System.currentTimeMillis();
    }

    public static Home fromLocation(UUID ownerUuid, String name, Location loc, Material iconMaterial) {
        Objects.requireNonNull(loc, "location cannot be null");
        String world = loc.getWorld() != null ? loc.getWorld().getName() : "world";
        return new Home(
                ownerUuid,
                name,
                world,
                loc.getX(),
                loc.getY(),
                loc.getZ(),
                loc.getYaw(),
                loc.getPitch(),
                iconMaterial != null ? iconMaterial : Material.RED_BED,
                System.currentTimeMillis()
        );
    }

    public Location toLocation() {
        World world = Bukkit.getWorld(worldName);
        if (world == null) {
            return null;
        }
        return new Location(world, x, y, z, yaw, pitch);
    }

    public UUID getOwnerUuid() {
        return ownerUuid;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = Objects.requireNonNull(name, "name cannot be null");
    }

    public String getWorldName() {
        return worldName;
    }

    public void setWorldName(String worldName) {
        this.worldName = Objects.requireNonNull(worldName, "worldName cannot be null");
    }

    public double getX() {
        return x;
    }

    public void setX(double x) {
        this.x = x;
    }

    public double getY() {
        return y;
    }

    public void setY(double y) {
        this.y = y;
    }

    public double getZ() {
        return z;
    }

    public void setZ(double z) {
        this.z = z;
    }

    public float getYaw() {
        return yaw;
    }

    public void setYaw(float yaw) {
        this.yaw = yaw;
    }

    public float getPitch() {
        return pitch;
    }

    public void setPitch(float pitch) {
        this.pitch = pitch;
    }

    public Material getIconMaterial() {
        return iconMaterial != null ? iconMaterial : Material.RED_BED;
    }

    public void setIconMaterial(Material iconMaterial) {
        this.iconMaterial = iconMaterial != null ? iconMaterial : Material.RED_BED;
    }

    public long getCreatedAt() {
        return createdAt;
    }

    public void updateLocation(Location loc) {
        Objects.requireNonNull(loc, "location cannot be null");
        if (loc.getWorld() != null) {
            this.worldName = loc.getWorld().getName();
        }
        this.x = loc.getX();
        this.y = loc.getY();
        this.z = loc.getZ();
        this.yaw = loc.getYaw();
        this.pitch = loc.getPitch();
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Home home)) return false;
        return ownerUuid.equals(home.ownerUuid) && name.equalsIgnoreCase(home.name);
    }

    @Override
    public int hashCode() {
        return Objects.hash(ownerUuid, name.toLowerCase());
    }

    @Override
    public String toString() {
        return "Home{" +
                "ownerUuid=" + ownerUuid +
                ", name='" + name + '\'' +
                ", worldName='" + worldName + '\'' +
                ", x=" + x +
                ", y=" + y +
                ", z=" + z +
                ", icon=" + iconMaterial +
                '}';
    }
}
