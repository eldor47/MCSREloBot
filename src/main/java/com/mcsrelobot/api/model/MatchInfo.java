package com.mcsrelobot.api.model;

import java.util.List;

/**
 * Subset of the MCSR Ranked match payload used by the plugin.
 * See https://docs.mcsrranked.com/
 */
public class MatchInfo {

    public static final int TYPE_RANKED = 2;

    public long id;
    public int type;
    /** Epoch seconds. */
    public long date;
    public boolean forfeited;
    public boolean decayed;
    public MatchResult result;
    public List<EloChange> changes;

    public static class MatchResult {
        /** Winner UUID, null on a draw. */
        public String uuid;
        /** Match time in milliseconds. */
        public Long time;
    }

    public static class EloChange {
        public String uuid;
        public Integer change;
        public Integer eloRate;
    }

    /** Elo change entry for the given player UUID, or null. */
    public EloChange changeFor(String playerUuid) {
        if (changes == null) {
            return null;
        }
        for (EloChange change : changes) {
            if (playerUuid.equalsIgnoreCase(change.uuid)) {
                return change;
            }
        }
        return null;
    }

    public boolean isWinFor(String playerUuid) {
        return result != null && playerUuid.equalsIgnoreCase(result.uuid);
    }

    public boolean isLossFor(String playerUuid) {
        return result != null && result.uuid != null && !playerUuid.equalsIgnoreCase(result.uuid);
    }
}
