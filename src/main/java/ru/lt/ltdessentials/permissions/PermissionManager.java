package ru.lt.ltdessentials.permissions;

import net.minecraft.server.level.ServerPlayer;
import ru.lt.ltdessentials.LTEssentials;

public final class PermissionManager {
    private PermissionManager() {}

    public static boolean isAdmin(ServerPlayer player) {
        return player.hasPermissions(2) || "owner".equals(group(player));
    }

    public static boolean has(ServerPlayer player, String node) {
        if (player.hasPermissions(2)) return true;
        String group = group(player);
        return switch (group) {
            case "owner", "admin" -> true;
            case "moderator" -> node.startsWith("ltdessentials.moderation.")
                    || node.startsWith("ltdessentials.teleport.")
                    || node.equals("ltdessentials.spawn");
            case "vip" -> node.startsWith("ltdessentials.home.")
                    || node.equals("ltdessentials.back")
                    || node.equals("ltdessentials.spawn")
                    || node.equals("ltdessentials.tpa");
            default -> node.startsWith("ltdessentials.home.")
                    || node.equals("ltdessentials.back")
                    || node.equals("ltdessentials.spawn")
                    || node.equals("ltdessentials.tpa");
        };
    }

    private static String group(ServerPlayer player) {
        if (LTEssentials.DATA == null) return "default";
        String group = LTEssentials.DATA.get(player.getUUID()).group;
        return group == null ? "default" : group.toLowerCase(java.util.Locale.ROOT);
    }
}
