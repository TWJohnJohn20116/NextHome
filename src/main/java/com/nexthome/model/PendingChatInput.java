package com.nexthome.model;

import com.nexthome.scheduler.ScheduledTaskWrapper;

import java.util.function.Consumer;

/**
 * Encapsulates a pending chat input session for naming or renaming a home.
 */
public class PendingChatInput {

    private final InputType type;
    private final String targetHomeName;
    private final Consumer<String> onInput;
    private final Runnable onCancel;
    private final ScheduledTaskWrapper timeoutTask;

    public enum InputType {
        CREATE_HOME,
        RENAME_HOME
    }

    public PendingChatInput(InputType type, String targetHomeName, Consumer<String> onInput, Runnable onCancel, ScheduledTaskWrapper timeoutTask) {
        this.type = type;
        this.targetHomeName = targetHomeName;
        this.onInput = onInput;
        this.onCancel = onCancel;
        this.timeoutTask = timeoutTask;
    }

    public InputType getType() {
        return type;
    }

    public String getTargetHomeName() {
        return targetHomeName;
    }

    public void complete(String input) {
        if (timeoutTask != null) {
            timeoutTask.cancel();
        }
        if (onInput != null) {
            onInput.accept(input);
        }
    }

    public void cancel() {
        if (timeoutTask != null) {
            timeoutTask.cancel();
        }
        if (onCancel != null) {
            onCancel.run();
        }
    }
}
