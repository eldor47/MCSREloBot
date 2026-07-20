package com.mcsrelobot.util;

import com.mcsrelobot.api.model.MatchInfo;
import com.mcsrelobot.api.model.UserDetails;
import com.mcsrelobot.managers.ConfigManager;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;

class StatFormatterTest {

    /** ConfigManager stub with plain templates so assertions stay readable. */
    private static class StubConfig extends ConfigManager {

        private static final Map<String, String> TEMPLATES = Map.of(
                "elo-format", "{player} Elo: {elo} (Peak {peak}) | {rank} (#{lbrank}) | "
                        + "W/L {wins}/{losses} ({winrate}%) | {matches} Matches | "
                        + "{pb} pb ({avg} avg) | {ffrate}% FF Rate",
                "pb-format", "{player} PB: {season_pb} (Season) | {alltime_pb} (All-Time) | Casual: {casual_pb}",
                "today-format", "{player} Today: {wins}W/{losses}L | {elo_change} Elo ({elo} now) | "
                        + "{matches} Matches | Best: {best}",
                "today-no-matches", "{player} has not played any ranked matches today."
        );

        StubConfig() {
            super(null);
        }

        @Override
        public String template(String key) {
            return TEMPLATES.get(key);
        }

        @Override
        public String message(String key, Map<String, String> placeholders) {
            return ConfigManager.apply(template(key), placeholders);
        }
    }

    private final StatFormatter formatter = new StatFormatter(new StubConfig());

    private static UserDetails.RankedCasualStat stat(Long ranked, Long casual) {
        UserDetails.RankedCasualStat s = new UserDetails.RankedCasualStat();
        s.ranked = ranked;
        s.casual = casual;
        return s;
    }

    private static UserDetails oshbotLikeUser() {
        UserDetails user = new UserDetails();
        user.uuid = "abc123";
        user.nickname = "eldoor";
        user.eloRate = 1310;
        user.eloRank = 1642;
        user.seasonResult = new UserDetails.SeasonResult();
        user.seasonResult.highest = 1366;

        UserDetails.StatGroup season = new UserDetails.StatGroup();
        season.wins = stat(146L, null);
        season.loses = stat(130L, null);
        season.playedMatches = stat(308L, null);
        season.forfeits = stat(15L, null);
        season.bestTime = stat(800_000L, null);
        season.completions = stat(200L, null);
        season.completionTime = stat(227_600_000L, null);

        UserDetails.StatGroup total = new UserDetails.StatGroup();
        total.bestTime = stat(790_000L, 1_200_000L);

        user.statistics = new UserDetails.Statistics();
        user.statistics.season = season;
        user.statistics.total = total;
        return user;
    }

    @Test
    void assemblesOshbotStyleEloLine() {
        assertEquals(
                "eldoor Elo: 1310 (Peak 1366) | Emerald II (#1642) | W/L 146/130 (52.9%) | "
                        + "308 Matches | 13:20 pb (18:58.0 avg) | 4.9% FF Rate",
                formatter.formatElo(oshbotLikeUser()));
    }

    @Test
    void eloLineHandlesMissingOptionalData() {
        UserDetails user = oshbotLikeUser();
        user.eloRank = null;
        user.seasonResult = null;
        user.statistics.season.bestTime = null;
        user.statistics.season.completions = stat(0L, null);
        assertEquals(
                "eldoor Elo: 1310 (Peak 1310) | Emerald II (#?) | W/L 146/130 (52.9%) | "
                        + "308 Matches | N/A pb (N/A avg) | 4.9% FF Rate",
                formatter.formatElo(user));
    }

    @Test
    void assemblesPbLine() {
        assertEquals(
                "eldoor PB: 13:20 (Season) | 13:10 (All-Time) | Casual: 20:00",
                formatter.formatPb(oshbotLikeUser()));
    }

    @Test
    void assemblesTodayLine() {
        UserDetails user = oshbotLikeUser();

        MatchInfo win = match(user.uuid, user.uuid, 540_000L, false, 12);
        MatchInfo fasterWin = match(user.uuid, user.uuid, 480_000L, false, 15);
        MatchInfo forfeitWin = match(user.uuid, user.uuid, 300_000L, true, 10);
        MatchInfo loss = match(user.uuid, "someone-else", 600_000L, false, -14);
        MatchInfo draw = match(user.uuid, null, 0L, true, 0);

        String line = formatter.formatToday(user, List.of(win, fasterWin, forfeitWin, loss, draw));
        assertEquals("eldoor Today: 3W/1L | +23 Elo (1310 now) | 5 Matches | Best: 8:00", line);
    }

    @Test
    void todayWithNoMatches() {
        assertEquals(
                "eldoor has not played any ranked matches today.",
                formatter.formatToday(oshbotLikeUser(), List.of()));
    }

    private static MatchInfo match(String playerUuid, String winnerUuid, Long time,
                                   boolean forfeited, int eloChange) {
        MatchInfo match = new MatchInfo();
        match.type = MatchInfo.TYPE_RANKED;
        match.forfeited = forfeited;
        match.result = new MatchInfo.MatchResult();
        match.result.uuid = winnerUuid;
        match.result.time = time;
        MatchInfo.EloChange change = new MatchInfo.EloChange();
        change.uuid = playerUuid;
        change.change = eloChange;
        match.changes = List.of(change);
        return match;
    }
}
