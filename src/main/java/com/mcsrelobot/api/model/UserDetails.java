package com.mcsrelobot.api.model;

/**
 * Subset of the MCSR Ranked {@code /users/{identifier}} payload used by the plugin.
 * See https://docs.mcsrranked.com/
 */
public class UserDetails {

    public String uuid;
    public String nickname;
    public Integer eloRate;
    public Integer eloRank;
    public Statistics statistics;
    public SeasonResult seasonResult;

    public static class Statistics {
        public StatGroup season;
        public StatGroup total;
    }

    public static class StatGroup {
        public RankedCasualStat bestTime;
        public RankedCasualStat highestWinStreak;
        public RankedCasualStat currentWinStreak;
        public RankedCasualStat playedMatches;
        public RankedCasualStat playtime;
        public RankedCasualStat completionTime;
        public RankedCasualStat forfeits;
        public RankedCasualStat completions;
        public RankedCasualStat wins;
        public RankedCasualStat loses;
    }

    public static class RankedCasualStat {
        public Long ranked;
        public Long casual;
    }

    public static class SeasonResult {
        public Integer highest;
        public Integer lowest;
    }

    /** Ranked value of a stat, or 0 when the API returned null. */
    public static long ranked(RankedCasualStat stat) {
        return stat == null || stat.ranked == null ? 0L : stat.ranked;
    }

    /** Ranked value of a stat, or null when absent (for times where 0 is not meaningful). */
    public static Long rankedOrNull(RankedCasualStat stat) {
        return stat == null ? null : stat.ranked;
    }

    /** Casual value of a stat, or null when absent. */
    public static Long casualOrNull(RankedCasualStat stat) {
        return stat == null ? null : stat.casual;
    }
}
