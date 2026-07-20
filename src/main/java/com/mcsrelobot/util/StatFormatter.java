package com.mcsrelobot.util;

import com.mcsrelobot.api.model.MatchInfo;
import com.mcsrelobot.api.model.UserDetails;
import com.mcsrelobot.api.model.UserDetails.StatGroup;
import com.mcsrelobot.managers.ConfigManager;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static com.mcsrelobot.api.model.UserDetails.casualOrNull;
import static com.mcsrelobot.api.model.UserDetails.ranked;
import static com.mcsrelobot.api.model.UserDetails.rankedOrNull;

/** Builds oshbot-style stat lines from MCSR Ranked API data. */
public class StatFormatter {

    private final ConfigManager config;

    public StatFormatter(ConfigManager config) {
        this.config = config;
    }

    /**
     * e.g. "Feinberg Elo: 2294 (Peak 2319) • Netherite (#13) • W/L 224/126 (64.0%)
     * • 354 Matches • 6:08 pb (9:24.0 avg) • 1.1% FF Rate"
     */
    public String formatElo(UserDetails user) {
        StatGroup season = user.statistics.season;
        long wins = ranked(season.wins);
        long losses = ranked(season.loses);
        long decided = wins + losses;
        long played = ranked(season.playedMatches);
        long forfeits = ranked(season.forfeits);
        long completions = ranked(season.completions);
        Long completionTime = rankedOrNull(season.completionTime);
        Long avg = completions > 0 && completionTime != null ? completionTime / completions : null;

        Integer peak = user.seasonResult != null && user.seasonResult.highest != null
                ? user.seasonResult.highest
                : user.eloRate;

        Map<String, String> ph = new HashMap<>();
        ph.put("player", user.nickname);
        ph.put("elo", String.valueOf(user.eloRate));
        ph.put("peak", String.valueOf(peak));
        ph.put("rank", RankUtil.formatRank(user.eloRate));
        ph.put("lbrank", user.eloRank != null ? String.valueOf(user.eloRank) : "?");
        ph.put("wins", String.valueOf(wins));
        ph.put("losses", String.valueOf(losses));
        ph.put("winrate", TimeUtil.formatPercent(decided > 0 ? wins * 100.0 / decided : 0.0));
        ph.put("matches", String.valueOf(played));
        ph.put("pb", TimeUtil.formatTime(rankedOrNull(season.bestTime)));
        ph.put("avg", TimeUtil.formatTimeWithTenths(avg));
        ph.put("ffrate", TimeUtil.formatPercent(played > 0 ? forfeits * 100.0 / played : 0.0));
        return config.message("elo-format", ph);
    }

    /** e.g. "Feinberg PB: 6:08 (Season) • 6:08 (All-Time) • Casual: 9:12" */
    public String formatPb(UserDetails user) {
        Map<String, String> ph = new HashMap<>();
        ph.put("player", user.nickname);
        ph.put("season_pb", TimeUtil.formatTime(rankedOrNull(user.statistics.season.bestTime)));
        ph.put("alltime_pb", TimeUtil.formatTime(rankedOrNull(user.statistics.total.bestTime)));
        ph.put("casual_pb", TimeUtil.formatTime(casualOrNull(user.statistics.total.bestTime)));
        return config.message("pb-format", ph);
    }

    /**
     * e.g. "Feinberg Today: 4W/2L • +37 Elo (2294 now) • 6 Matches • Best: 8:59"
     * The match list must already be filtered to today's ranked matches.
     */
    public String formatToday(UserDetails user, List<MatchInfo> todayMatches) {
        if (todayMatches.isEmpty()) {
            return config.message("today-no-matches", Map.of("player", user.nickname));
        }

        int wins = 0;
        int losses = 0;
        int eloChange = 0;
        Long best = null;
        for (MatchInfo match : todayMatches) {
            if (match.isWinFor(user.uuid)) {
                wins++;
                if (!match.forfeited && match.result != null && match.result.time != null
                        && (best == null || match.result.time < best)) {
                    best = match.result.time;
                }
            } else if (match.isLossFor(user.uuid)) {
                losses++;
            }
            MatchInfo.EloChange change = match.changeFor(user.uuid);
            if (change != null && change.change != null) {
                eloChange += change.change;
            }
        }

        Map<String, String> ph = new HashMap<>();
        ph.put("player", user.nickname);
        ph.put("wins", String.valueOf(wins));
        ph.put("losses", String.valueOf(losses));
        ph.put("elo_change", (eloChange >= 0 ? "+" : "") + eloChange);
        ph.put("elo", user.eloRate != null ? String.valueOf(user.eloRate) : "?");
        ph.put("matches", String.valueOf(todayMatches.size()));
        ph.put("best", TimeUtil.formatTime(best));
        return config.message("today-format", ph);
    }
}
