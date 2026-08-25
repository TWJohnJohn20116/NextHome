package com.nexthome;

import com.nexthome.config.ConfigManager;
import com.nexthome.hook.LuckPermsHook;
import com.nexthome.manager.LimitManager;
import org.bukkit.entity.Player;
import org.bukkit.permissions.PermissionAttachmentInfo;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;

import java.util.HashSet;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

public class LimitManagerTest {

    private NextHome plugin;
    private ConfigManager configManager;
    private LimitManager limitManager;
    private Player player;

    @BeforeEach
    public void setup() {
        plugin = mock(NextHome.class);
        configManager = mock(ConfigManager.class);
        when(configManager.getDefaultMaxHomes()).thenReturn(3);
        when(plugin.getConfigManager()).thenReturn(configManager);

        limitManager = new LimitManager(plugin);
        player = mock(Player.class);
    }

    @Test
    public void testDefaultLimit() {
        when(player.isOp()).thenReturn(false);
        when(player.hasPermission(anyString())).thenReturn(false);
        when(player.getEffectivePermissions()).thenReturn(new HashSet<>());

        assertEquals(3, limitManager.getMaxHomes(player));
        assertTrue(limitManager.canCreateHome(player, 2));
        assertFalse(limitManager.canCreateHome(player, 3));
    }

    @Test
    public void testOpBypass() {
        when(player.isOp()).thenReturn(true);
        assertEquals(Integer.MAX_VALUE, limitManager.getMaxHomes(player));
        assertTrue(limitManager.canCreateHome(player, 9999));
    }

    @Test
    public void testPermissionLimitHighest() {
        when(player.isOp()).thenReturn(false);
        when(player.hasPermission(anyString())).thenReturn(false);

        Set<PermissionAttachmentInfo> perms = new HashSet<>();
        perms.add(new PermissionAttachmentInfo(player, "nexthome.max.5", null, true));
        perms.add(new PermissionAttachmentInfo(player, "nexthome.max.10", null, true));
        perms.add(new PermissionAttachmentInfo(player, "nexthome.max.2", null, true));

        when(player.getEffectivePermissions()).thenReturn(perms);

        assertEquals(10, limitManager.getMaxHomes(player));
        assertTrue(limitManager.canCreateHome(player, 9));
        assertFalse(limitManager.canCreateHome(player, 10));
    }

    @Test
    public void testZeroIsUnlimitedInConfig() {
        when(configManager.getDefaultMaxHomes()).thenReturn(0);
        when(player.isOp()).thenReturn(false);
        when(player.hasPermission(anyString())).thenReturn(false);
        when(player.getEffectivePermissions()).thenReturn(new HashSet<>());

        assertEquals(Integer.MAX_VALUE, limitManager.getMaxHomes(player));
        assertTrue(limitManager.canCreateHome(player, 99999));
    }

    @Test
    public void testZeroIsUnlimitedInPermission() {
        when(player.isOp()).thenReturn(false);
        when(player.hasPermission(anyString())).thenReturn(false);

        Set<PermissionAttachmentInfo> perms = new HashSet<>();
        perms.add(new PermissionAttachmentInfo(player, "nexthome.max.0", null, true));
        when(player.getEffectivePermissions()).thenReturn(perms);

        assertEquals(Integer.MAX_VALUE, limitManager.getMaxHomes(player));
        assertTrue(limitManager.canCreateHome(player, 99999));
    }
}
