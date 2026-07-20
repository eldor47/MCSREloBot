package com.mcsrelobot;

/**
 * Bukkit permission nodes used by MCSREloBot.
 * Compatible with LuckPerms — assign these to groups/roles there.
 */
public final class Permissions {

    /** Parent of elo/pb/today. Default: everyone. */
    public static final String USE = "mcsrelobot.use";

    /** Use /elo and +elo. Default: everyone. */
    public static final String ELO = "mcsrelobot.elo";

    /** Use /pb and +pb. Default: everyone. */
    public static final String PB = "mcsrelobot.pb";

    /** Use /today and +today. Default: everyone. */
    public static final String TODAY = "mcsrelobot.today";

    /** Skip the command cooldown. Default: op. */
    public static final String BYPASS_COOLDOWN = "mcsrelobot.bypass.cooldown";

    /** Parent for all admin actions. Default: op. */
    public static final String ADMIN = "mcsrelobot.admin";

    /** Reload the config via /mcsrelo reload. Default: op. */
    public static final String ADMIN_RELOAD = "mcsrelobot.admin.reload";

    private Permissions() {
    }
}
