package com.nexthome;

import com.nexthome.model.Home;
import com.nexthome.scheduler.TaskScheduler;
import com.nexthome.storage.DatabaseManager;
import com.nexthome.storage.SQLiteStorage;
import org.bukkit.Material;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.File;
import java.sql.SQLException;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.ExecutionException;
import java.util.logging.Logger;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

public class DatabaseStorageTest {

    @TempDir
    File tempDir;

    private NextHome plugin;
    private DatabaseManager databaseManager;
    private SQLiteStorage storage;
    private TaskScheduler scheduler;

    @BeforeEach
    public void setup() throws SQLException {
        plugin = mock(NextHome.class);
        when(plugin.getDataFolder()).thenReturn(tempDir);
        when(plugin.getLogger()).thenReturn(Logger.getLogger("NextHomeTest"));

        scheduler = mock(TaskScheduler.class);
        doAnswer(invocation -> {
            Runnable r = invocation.getArgument(0);
            r.run();
            return null;
        }).when(scheduler).runAsync(any(Runnable.class));

        when(plugin.getTaskScheduler()).thenReturn(scheduler);

        databaseManager = new DatabaseManager(plugin);
        databaseManager.initialize();
        storage = new SQLiteStorage(plugin, databaseManager);
    }

    @AfterEach
    public void tearDown() {
        if (databaseManager != null) {
            databaseManager.close();
        }
    }

    @Test
    public void testInsertAndLoadHomes() throws ExecutionException, InterruptedException {
        UUID uuid = UUID.randomUUID();
        Home home1 = new Home(uuid, "base", "world", 10.0, 64.0, -50.0, 0f, 0f, Material.RED_BED, System.currentTimeMillis());
        Home home2 = new Home(uuid, "mine", "world_nether", 100.0, 32.0, 200.0, 45f, 10f, Material.DIAMOND_PICKAXE, System.currentTimeMillis());

        storage.saveHome(home1).get();
        storage.saveHome(home2).get();

        List<Home> loaded = storage.loadHomes(uuid).get();
        assertEquals(2, loaded.size());

        storage.deleteHome(uuid, "base").get();
        List<Home> afterDelete = storage.loadHomes(uuid).get();
        assertEquals(1, afterDelete.size());
        assertEquals("mine", afterDelete.get(0).getName());
    }
}
