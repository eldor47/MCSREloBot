package com.mcsrelobot;

import com.mcsrelobot.api.McsrApiClient;
import com.mcsrelobot.api.PlayerNotFoundException;
import com.mcsrelobot.api.model.MatchInfo;
import com.mcsrelobot.api.model.UserDetails;
import com.mcsrelobot.managers.CacheManager;
import com.mcsrelobot.managers.ConfigManager;
import com.mcsrelobot.managers.CooldownManager;
import com.mcsrelobot.util.StatFormatter;
import org.bukkit.Bukkit;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

import java.time.LocalDate;
import java.time.ZoneId;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CompletionException;
import java.util.logging.Level;

/**
 * Shared handler behind /elo, /pb, /today and their +chat aliases:
 * cooldown -> cache -> API fetch (async) -> format -> reply on the main thread.
 */
public class StatsService {

    private static final int TODAY_MATCH_FETCH_COUNT = 100;

    private final McsrEloBotPlugin plugin;
    private final ConfigManager config;
    private final McsrApiClient api;
    private final CacheManager cache;
    private final CooldownManager cooldowns;
    private final StatFormatter formatter;

    public StatsService(McsrEloBotPlugin plugin, ConfigManager config, McsrApiClient api,
                        CacheManager cache, CooldownManager cooldowns, StatFormatter formatter) {
        this.plugin = plugin;
        this.config = config;
        this.api = api;
        this.cache = cache;
        this.cooldowns = cooldowns;
        this.formatter = formatter;
    }

    public void requestElo(CommandSender sender, String target) {
        if (!passCooldown(sender)) {
            return;
        }
        fetchUser(target).thenAccept(user -> {
            if (user.eloRate == null) {
                reply(sender, config.message("unranked", Map.of("player", user.nickname)));
            } else {
                reply(sender, formatter.formatElo(user));
            }
        }).exceptionally(error -> handleError(sender, target, error));
    }

    public void requestPb(CommandSender sender, String target) {
        if (!passCooldown(sender)) {
            return;
        }
        fetchUser(target)
                .thenAccept(user -> reply(sender, formatter.formatPb(user)))
                .exceptionally(error -> handleError(sender, target, error));
    }

    public void requestToday(CommandSender sender, String target) {
        if (!passCooldown(sender)) {
            return;
        }
        fetchUser(target).thenCombine(fetchMatches(target), (user, matches) -> {
            ZoneId zone = config.todayZone();
            long dayStart = LocalDate.now(zone).atStartOfDay(zone).toEpochSecond();
            List<MatchInfo> today = matches.stream()
                    .filter(match -> match.date >= dayStart)
                    .filter(match -> match.type == MatchInfo.TYPE_RANKED)
                    .filter(match -> !match.decayed)
                    .toList();
            return formatter.formatToday(user, today);
        }).thenAccept(message -> reply(sender, message))
                .exceptionally(error -> handleError(sender, target, error));
    }

    private CompletableFuture<UserDetails> fetchUser(String name) {
        UserDetails cached = cache.getUser(name);
        if (cached != null) {
            return CompletableFuture.completedFuture(cached);
        }
        return api.getUser(name).thenApply(user -> {
            cache.putUser(name, user, config.cacheSeconds());
            return user;
        });
    }

    private CompletableFuture<List<MatchInfo>> fetchMatches(String name) {
        List<MatchInfo> cached = cache.getMatches(name);
        if (cached != null) {
            return CompletableFuture.completedFuture(cached);
        }
        return api.getRecentRankedMatches(name, TODAY_MATCH_FETCH_COUNT).thenApply(matches -> {
            cache.putMatches(name, matches, config.cacheSeconds());
            return matches;
        });
    }

    private boolean passCooldown(CommandSender sender) {
        if (!(sender instanceof Player player) || player.hasPermission(Permissions.BYPASS_COOLDOWN)) {
            return true;
        }
        long remaining = cooldowns.tryUse(player.getUniqueId(), config.cooldownSeconds());
        if (remaining > 0) {
            player.sendMessage(config.message("cooldown", Map.of("seconds", String.valueOf(remaining))));
            return false;
        }
        return true;
    }

    /** Sends the response on the main thread; broadcasts if configured, otherwise replies to the sender. */
    private void reply(CommandSender sender, String message) {
        Bukkit.getScheduler().runTask(plugin, () -> {
            if (config.broadcast()) {
                Bukkit.broadcastMessage(message);
            } else {
                sender.sendMessage(message);
            }
        });
    }

    private Void handleError(CommandSender sender, String target, Throwable error) {
        Throwable cause = error instanceof CompletionException && error.getCause() != null
                ? error.getCause()
                : error;
        String message;
        if (cause instanceof PlayerNotFoundException) {
            message = config.message("player-not-found", Map.of("player", target));
        } else {
            plugin.getLogger().log(Level.WARNING, "MCSR Ranked API request failed for " + target, cause);
            message = config.message("api-error");
        }
        Bukkit.getScheduler().runTask(plugin, () -> sender.sendMessage(message));
        return null;
    }
}
