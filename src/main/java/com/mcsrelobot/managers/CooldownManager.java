package com.mcsrelobot.managers;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/** Per-player cooldown for stat commands. Thread-safe (chat events are async). */
public class CooldownManager {

    private final Map<UUID, Long> lastUse = new ConcurrentHashMap<>();

    /**
     * @return remaining cooldown in seconds, or 0 if the player may run a command now
     *         (in which case the cooldown is restarted).
     */
    public long tryUse(UUID playerId, int cooldownSeconds) {
        long now = System.currentTimeMillis();
        Long last = lastUse.get(playerId);
        if (last != null) {
            long elapsed = now - last;
            long cooldownMs = cooldownSeconds * 1000L;
            if (elapsed < cooldownMs) {
                return Math.max(1, (cooldownMs - elapsed + 999) / 1000);
            }
        }
        lastUse.put(playerId, now);
        return 0;
    }
}
