package com.mcsrelobot.managers;

import com.mcsrelobot.api.model.MatchInfo;
import com.mcsrelobot.api.model.UserDetails;

import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Short TTL cache for API responses, keyed by lowercased player name.
 * Keeps the plugin well under the API's 500 requests / 10 minutes limit.
 */
public class CacheManager {

    private record Entry<T>(T value, long expiresAt) {
        boolean valid() {
            return System.currentTimeMillis() < expiresAt;
        }
    }

    private final Map<String, Entry<UserDetails>> users = new ConcurrentHashMap<>();
    private final Map<String, Entry<List<MatchInfo>>> matches = new ConcurrentHashMap<>();

    public UserDetails getUser(String name) {
        Entry<UserDetails> entry = users.get(key(name));
        return entry != null && entry.valid() ? entry.value() : null;
    }

    public void putUser(String name, UserDetails user, int ttlSeconds) {
        users.put(key(name), new Entry<>(user, expiry(ttlSeconds)));
    }

    public List<MatchInfo> getMatches(String name) {
        Entry<List<MatchInfo>> entry = matches.get(key(name));
        return entry != null && entry.valid() ? entry.value() : null;
    }

    public void putMatches(String name, List<MatchInfo> list, int ttlSeconds) {
        matches.put(key(name), new Entry<>(list, expiry(ttlSeconds)));
    }

    public void clear() {
        users.clear();
        matches.clear();
    }

    private static String key(String name) {
        return name.toLowerCase();
    }

    private static long expiry(int ttlSeconds) {
        return System.currentTimeMillis() + ttlSeconds * 1000L;
    }
}
