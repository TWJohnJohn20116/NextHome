package com.nexthome;

import com.nexthome.manager.HomeManager;
import com.nexthome.model.Home;
import com.nexthome.scheduler.TaskScheduler;
import com.nexthome.storage.DatabaseManager;
import com.nexthome.storage.HuskHomesMigrator;
import com.nexthome.storage.SQLiteStorage;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.File;
import java.sql.SQLException;
import java.util.Collection;
import java.util.UUID;
import java.util.concurrent.ExecutionException;
import java.util.logging.Logger;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

public class HuskHomesMigratorTest {

    @TempDir
    File tempDir;

    private NextHome plugin;
    private DatabaseManager databaseManager;
    private SQLiteStorage storage;
    private HomeManager homeManager;
    private HuskHomesMigrator migrator;

    @BeforeEach
    public void setup() throws SQLException {
        plugin = mock(NextHome.class);
        when(plugin.getDataFolder()).thenReturn(tempDir);
        when(plugin.getLogger()).thenReturn(Logger.getLogger("HuskHomesMigratorTest"));

        TaskScheduler scheduler = mock(TaskScheduler.class);
        doAnswer(invocation -> {
            Runnable r = invocation.getArgument(0);
            r.run();
            return null;
        }).when(scheduler).runAsync(any(Runnable.class));

        when(plugin.getTaskScheduler()).thenReturn(scheduler);

        databaseManager = new DatabaseManager(plugin);
        databaseManager.initialize();
        storage = new SQLiteStorage(plugin, databaseManager);
        homeManager = new HomeManager(plugin, storage);
        when(plugin.getHomeManager()).thenReturn(homeManager);

        migrator = new HuskHomesMigrator(plugin);
        when(plugin.getHuskHomesMigrator()).thenReturn(migrator);
    }

    @AfterEach
    public void tearDown() {
        if (databaseManager != null) {
            databaseManager.close();
        }
    }

    @Test
    public void testMigrationFromActualDb() throws ExecutionException, InterruptedException {
        File dbFile = new File("C:\\Users\\TW_Jo\\Downloads\\HuskHomesData.db");
        if (!dbFile.exists()) {
            return;
        }

        HuskHomesMigrator.MigrationResult result = migrator.importFromHuskHomes(dbFile).get();
        assertTrue(result.success());
        assertEquals(32, result.totalImported());
        assertTrue(result.totalPlayers() > 0);

        // Verify one known home: owner d53a8e14-2a3e-41f9-bc9b-23300e9e8ddc -> jidi
        UUID testOwner = UUID.fromString("d53a8e14-2a3e-41f9-bc9b-23300e9e8ddc");
        Collection<Home> homes = homeManager.getHomes(testOwner);
        assertFalse(homes.isEmpty());

        Home jidi = homeManager.getHome(testOwner, "jidi");
        assertNotNull(jidi);
        assertEquals("world", jidi.getWorldName());
        assertEquals(-57010.6, jidi.getX(), 0.1);
        assertEquals(64.0, jidi.getY(), 0.1);
        assertEquals(-65585.4, jidi.getZ(), 0.1);
    }
}
