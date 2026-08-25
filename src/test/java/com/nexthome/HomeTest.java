package com.nexthome;

import com.nexthome.model.Home;
import org.bukkit.Material;
import org.junit.jupiter.api.Test;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

public class HomeTest {

    @Test
    public void testHomeCreationAndProperties() {
        UUID uuid = UUID.randomUUID();
        long now = System.currentTimeMillis();
        Home home = new Home(uuid, "MainBase", "world", 100.5, 64.0, -200.5, 90.0f, 0.0f, Material.RED_BED, now);

        assertEquals(uuid, home.getOwnerUuid());
        assertEquals("MainBase", home.getName());
        assertEquals("world", home.getWorldName());
        assertEquals(100.5, home.getX());
        assertEquals(64.0, home.getY());
        assertEquals(-200.5, home.getZ());
        assertEquals(90.0f, home.getYaw());
        assertEquals(0.0f, home.getPitch());
        assertEquals(Material.RED_BED, home.getIconMaterial());
        assertEquals(now, home.getCreatedAt());

        home.setName("NewBase");
        assertEquals("NewBase", home.getName());

        home.setIconMaterial(Material.DIAMOND_BLOCK);
        assertEquals(Material.DIAMOND_BLOCK, home.getIconMaterial());
    }

    @Test
    public void testHomeEquality() {
        UUID uuid = UUID.randomUUID();
        Home h1 = new Home(uuid, "Base1", "world", 0, 0, 0, 0, 0, Material.RED_BED, 1000L);
        Home h2 = new Home(uuid, "base1", "world_nether", 10, 20, 30, 0, 0, Material.BLUE_BED, 2000L);

        assertEquals(h1, h2);
        assertEquals(h1.hashCode(), h2.hashCode());
    }
}
