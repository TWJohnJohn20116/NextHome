package com.nexthome.scheduler;

import com.nexthome.NextHome;
import io.papermc.paper.threadedregions.scheduler.ScheduledTask;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.entity.Entity;
import org.bukkit.scheduler.BukkitTask;

import java.util.concurrent.TimeUnit;
import java.util.function.Consumer;

/**
 * Universal thread-safe scheduler supporting both Folia and Paper.
 */
public class TaskScheduler {

    private final NextHome plugin;
    private final boolean folia;

    public TaskScheduler(NextHome plugin) {
        this.plugin = plugin;
        boolean isFoliaServer = false;
        try {
            Class.forName("io.papermc.paper.threadedregions.RegionizedServer");
            isFoliaServer = true;
        } catch (ClassNotFoundException ignored) {
            isFoliaServer = false;
        }
        this.folia = isFoliaServer;
    }

    public boolean isFolia() {
        return folia;
    }

    /**
     * Runs a task bound to an entity.
     */
    public ScheduledTaskWrapper runEntity(Entity entity, Consumer<ScheduledTaskWrapper> task) {
        if (folia) {
            TaskWrapperHolder holder = new TaskWrapperHolder();
            ScheduledTask scheduledTask = entity.getScheduler().run(plugin, st -> task.accept(holder), null);
            holder.setScheduledTask(scheduledTask);
            return holder;
        } else {
            TaskWrapperHolder holder = new TaskWrapperHolder();
            BukkitTask bukkitTask = Bukkit.getScheduler().runTask(plugin, () -> task.accept(holder));
            holder.setBukkitTask(bukkitTask);
            return holder;
        }
    }

    /**
     * Runs a delayed task bound to an entity.
     */
    public ScheduledTaskWrapper runEntityDelayed(Entity entity, Consumer<ScheduledTaskWrapper> task, long delayTicks) {
        if (folia) {
            TaskWrapperHolder holder = new TaskWrapperHolder();
            ScheduledTask scheduledTask = entity.getScheduler().runDelayed(plugin, st -> task.accept(holder), null, delayTicks);
            holder.setScheduledTask(scheduledTask);
            return holder;
        } else {
            TaskWrapperHolder holder = new TaskWrapperHolder();
            BukkitTask bukkitTask = Bukkit.getScheduler().runTaskLater(plugin, () -> task.accept(holder), delayTicks);
            holder.setBukkitTask(bukkitTask);
            return holder;
        }
    }

    /**
     * Runs a repeating task bound to an entity.
     */
    public ScheduledTaskWrapper runEntityRepeating(Entity entity, Consumer<ScheduledTaskWrapper> task, long initialDelayTicks, long periodTicks) {
        if (folia) {
            TaskWrapperHolder holder = new TaskWrapperHolder();
            ScheduledTask scheduledTask = entity.getScheduler().runAtFixedRate(plugin, st -> task.accept(holder), null, initialDelayTicks, periodTicks);
            holder.setScheduledTask(scheduledTask);
            return holder;
        } else {
            TaskWrapperHolder holder = new TaskWrapperHolder();
            BukkitTask bukkitTask = Bukkit.getScheduler().runTaskTimer(plugin, () -> task.accept(holder), initialDelayTicks, periodTicks);
            holder.setBukkitTask(bukkitTask);
            return holder;
        }
    }

    /**
     * Runs a task in the region of a location.
     */
    public ScheduledTaskWrapper runRegion(Location location, Consumer<ScheduledTaskWrapper> task) {
        if (folia) {
            TaskWrapperHolder holder = new TaskWrapperHolder();
            ScheduledTask scheduledTask = Bukkit.getRegionScheduler().run(plugin, location, st -> task.accept(holder));
            holder.setScheduledTask(scheduledTask);
            return holder;
        } else {
            TaskWrapperHolder holder = new TaskWrapperHolder();
            BukkitTask bukkitTask = Bukkit.getScheduler().runTask(plugin, () -> task.accept(holder));
            holder.setBukkitTask(bukkitTask);
            return holder;
        }
    }

    /**
     * Runs an asynchronous task immediately.
     */
    public ScheduledTaskWrapper runAsync(Runnable runnable) {
        if (folia) {
            TaskWrapperHolder holder = new TaskWrapperHolder();
            ScheduledTask scheduledTask = Bukkit.getAsyncScheduler().runNow(plugin, st -> runnable.run());
            holder.setScheduledTask(scheduledTask);
            return holder;
        } else {
            TaskWrapperHolder holder = new TaskWrapperHolder();
            BukkitTask bukkitTask = Bukkit.getScheduler().runTaskAsynchronously(plugin, runnable);
            holder.setBukkitTask(bukkitTask);
            return holder;
        }
    }

    /**
     * Runs an asynchronous task after a delay.
     */
    public ScheduledTaskWrapper runAsyncDelayed(Runnable runnable, long delay, TimeUnit timeUnit) {
        if (folia) {
            TaskWrapperHolder holder = new TaskWrapperHolder();
            ScheduledTask scheduledTask = Bukkit.getAsyncScheduler().runDelayed(plugin, st -> runnable.run(), delay, timeUnit);
            holder.setScheduledTask(scheduledTask);
            return holder;
        } else {
            long ticks = Math.max(1, timeUnit.toMillis(delay) / 50L);
            TaskWrapperHolder holder = new TaskWrapperHolder();
            BukkitTask bukkitTask = Bukkit.getScheduler().runTaskLaterAsynchronously(plugin, runnable, ticks);
            holder.setBukkitTask(bukkitTask);
            return holder;
        }
    }

    /**
     * Runs an asynchronous repeating task.
     */
    public ScheduledTaskWrapper runAsyncRepeating(Runnable runnable, long initialDelay, long period, TimeUnit timeUnit) {
        if (folia) {
            TaskWrapperHolder holder = new TaskWrapperHolder();
            ScheduledTask scheduledTask = Bukkit.getAsyncScheduler().runAtFixedRate(plugin, st -> runnable.run(), initialDelay, period, timeUnit);
            holder.setScheduledTask(scheduledTask);
            return holder;
        } else {
            long initialTicks = Math.max(1, timeUnit.toMillis(initialDelay) / 50L);
            long periodTicks = Math.max(1, timeUnit.toMillis(period) / 50L);
            TaskWrapperHolder holder = new TaskWrapperHolder();
            BukkitTask bukkitTask = Bukkit.getScheduler().runTaskTimerAsynchronously(plugin, runnable, initialTicks, periodTicks);
            holder.setBukkitTask(bukkitTask);
            return holder;
        }
    }

    private static class TaskWrapperHolder implements ScheduledTaskWrapper {
        private ScheduledTask scheduledTask;
        private BukkitTask bukkitTask;
        private volatile boolean cancelled = false;

        public void setScheduledTask(ScheduledTask scheduledTask) {
            this.scheduledTask = scheduledTask;
            if (cancelled && scheduledTask != null) {
                scheduledTask.cancel();
            }
        }

        public void setBukkitTask(BukkitTask bukkitTask) {
            this.bukkitTask = bukkitTask;
            if (cancelled && bukkitTask != null) {
                bukkitTask.cancel();
            }
        }

        @Override
        public void cancel() {
            this.cancelled = true;
            if (scheduledTask != null) {
                scheduledTask.cancel();
            }
            if (bukkitTask != null) {
                bukkitTask.cancel();
            }
        }

        @Override
        public boolean isCancelled() {
            if (cancelled) return true;
            if (scheduledTask != null) return scheduledTask.isCancelled();
            if (bukkitTask != null) return bukkitTask.isCancelled();
            return false;
        }
    }
}
