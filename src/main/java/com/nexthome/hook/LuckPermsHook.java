package com.nexthome.hook;

import net.luckperms.api.LuckPerms;
import net.luckperms.api.LuckPermsProvider;
import net.luckperms.api.model.user.User;
import net.luckperms.api.node.Node;
import org.bukkit.entity.Player;

import java.util.OptionalInt;

/**
 * Soft integration hook with LuckPerms for dynamic permission nodes.
 */
public class LuckPermsHook {

    private boolean luckPermsAvailable;

    public LuckPermsHook() {
        checkAvailability();
    }

    public void checkAvailability() {
        try {
            Class.forName("net.luckperms.api.LuckPermsProvider");
            this.luckPermsAvailable = (LuckPermsProvider.get() != null);
        } catch (Throwable ignored) {
            this.luckPermsAvailable = false;
        }
    }

    public boolean isLuckPermsAvailable() {
        return luckPermsAvailable;
    }

    /**
     * Resolves the maximum homes configured in LuckPerms for a player.
     * Checks permission nodes in format "nexthome.max.<number>".
     *
     * @param player player
     * @return OptionalInt containing highest max home value found, or empty if not found
     */
    public OptionalInt getMaxHomes(Player player) {
        if (!luckPermsAvailable || player == null) {
            return OptionalInt.empty();
        }

        try {
            LuckPerms lp = LuckPermsProvider.get();
            User user = lp.getUserManager().getUser(player.getUniqueId());
            if (user == null) {
                return OptionalInt.empty();
            }

            int maxFound = -1;
            for (Node node : user.getNodes()) {
                if (!node.getValue()) continue;
                String key = node.getKey().toLowerCase();
                if (key.startsWith("nexthome.max.")) {
                    String sub = key.substring("nexthome.max.".length());
                    if ("0".equals(sub) || "unlimited".equals(sub) || "infinite".equals(sub) || "*".equals(sub)) {
                        return OptionalInt.of(Integer.MAX_VALUE);
                    }
                    try {
                        int val = Integer.parseInt(sub);
                        if (val == 0) {
                            return OptionalInt.of(Integer.MAX_VALUE);
                        }
                        if (val > maxFound) {
                            maxFound = val;
                        }
                    } catch (NumberFormatException ignored) {}
                }
            }

            if (maxFound > 0) {
                return OptionalInt.of(maxFound);
            }
        } catch (Throwable ignored) {}

        return OptionalInt.empty();
    }
}
