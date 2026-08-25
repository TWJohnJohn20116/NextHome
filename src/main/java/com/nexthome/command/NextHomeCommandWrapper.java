package com.nexthome.command;

import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;

import java.util.Collections;
import java.util.List;

/**
 * Universal Bukkit Command wrapper compatible with modern Paper, Folia, and Spigot.
 */
public class NextHomeCommandWrapper extends Command {

    private final CommandExecutor executor;
    private final TabCompleter completer;

    public NextHomeCommandWrapper(String name, String description, String usage, List<String> aliases, CommandExecutor executor, TabCompleter completer) {
        super(name, description, usage, aliases != null ? aliases : Collections.emptyList());
        this.executor = executor;
        this.completer = completer;
    }

    @Override
    public boolean execute(CommandSender sender, String commandLabel, String[] args) {
        if (executor != null) {
            return executor.onCommand(sender, this, commandLabel, args);
        }
        return false;
    }

    @Override
    public List<String> tabComplete(CommandSender sender, String alias, String[] args) {
        if (completer != null) {
            List<String> list = completer.onTabComplete(sender, this, alias, args);
            if (list != null) {
                return list;
            }
        }
        return super.tabComplete(sender, alias, args);
    }
}
