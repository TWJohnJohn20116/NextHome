package com.nexthome.manager;

import com.nexthome.NextHome;
import org.bukkit.entity.Player;
import org.bukkit.permissions.PermissionAttachmentInfo;

import java.util.OptionalInt;

/**
 * Resolves player home limits based on permissions and LuckPerms.
 */
public class LimitManager {

    private final NextHome plugin;

    public LimitManager(NextHome plugin) {
        this.plugin = plugin;
    }

    /**
     * Resolves the maximum number of homes allowed for a player.
     *
     * @param player the player
     * @return maximum homes allowed
     */
    public int getMaxHomes(Player player) {
        int defaultMax = plugin.getConfigManager().getDefaultMaxHomes();
        int resolvedDefault = (defaultMax <= 0) ? Integer.MAX_VALUE : defaultMax;

        if (player == null) {
            return resolvedDefault;
        }

        // 1. Bypass / Admin / OP / Unlimited checks (0 = unlimited)
        if (player.isOp() || player.hasPermission("nexthome.bypass.limit") || player.hasPermission("nexthome.admin") 
                || player.hasPermission("nexthome.max.unlimited") || player.hasPermission("nexthome.max.0")) {
            return Integer.MAX_VALUE;
        }

        // 2. LuckPerms API Hook check
        if (plugin.getLuckPermsHook() != null && plugin.getLuckPermsHook().isLuckPermsAvailable()) {
            OptionalInt lpMax = plugin.getLuckPermsHook().getMaxHomes(player);
            if (lpMax.isPresent()) {
                int lpVal = lpMax.getAsInt();
                return (lpVal <= 0) ? Integer.MAX_VALUE : lpVal;
            }
        }

        // 3. Bukkit Effective Permissions scan (e.g. nexthome.max.5, nexthome.max.0 = unlimited)
        int highestPermValue = -1;
        for (PermissionAttachmentInfo permInfo : player.getEffectivePermissions()) {
            if (!permInfo.getValue()) continue;
            String perm = permInfo.getPermission().toLowerCase();
            if (perm.startsWith("nexthome.max.")) {
                String valStr = perm.substring("nexthome.max.".length());
                if ("0".equals(valStr) || "unlimited".equals(valStr) || "infinite".equals(valStr) || "*".equals(valStr)) {
                    return Integer.MAX_VALUE;
                }
                try {
                    int val = Integer.parseInt(valStr);
                    if (val == 0) {
                        return Integer.MAX_VALUE;
                    }
                    if (val > highestPermValue) {
                        highestPermValue = val;
                    }
                } catch (NumberFormatException ignored) {}
            }
        }

        if (highestPermValue > 0) {
            return highestPermValue;
        }

        // 4. Default from config.yml (0 = unlimited)
        return resolvedDefault;
    }

    /**
     * Checks if a player can create another home.
     *
     * @param player the player
     * @param currentCount current number of homes
     * @return true if allowed to create another home
     */
    public boolean canCreateHome(Player player, int currentCount) {
        return currentCount < getMaxHomes(player);
    }
}
