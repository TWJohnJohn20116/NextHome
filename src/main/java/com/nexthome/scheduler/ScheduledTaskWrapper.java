package com.nexthome.scheduler;

/**
 * Universal interface abstracting Paper BukkitTask and Folia ScheduledTask.
 */
public interface ScheduledTaskWrapper {

    /**
     * Cancels the scheduled task.
     */
    void cancel();

    /**
     * Checks whether the task is cancelled.
     *
     * @return true if cancelled
     */
    boolean isCancelled();
}
