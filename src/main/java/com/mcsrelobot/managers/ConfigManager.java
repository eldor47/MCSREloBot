package com.mcsrelobot.managers;

import org.bukkit.ChatColor;
import org.bukkit.plugin.java.JavaPlugin;

import java.time.ZoneId;
import java.util.Map;

/** Typed access to config.yml plus message templating. */
public class ConfigManager {

    private final JavaPlugin plugin;

    public ConfigManager(JavaPlugin plugin) {
        this.plugin = plugin;
    }

    public void reload() {
        plugin.reloadConfig();
    }

    public boolean chatAliasesEnabled() {
        return plugin.getConfig().getBoolean("chat-aliases-enabled", true);
    }

    public String chatPrefix() {
        return plugin.getConfig().getString("chat-prefix", "+");
    }

    public int cooldownSeconds() {
        return plugin.getConfig().getInt("cooldown-seconds", 5);
    }

    public int cacheSeconds() {
        return plugin.getConfig().getInt("cache-seconds", 60);
    }

    public boolean broadcast() {
        return plugin.getConfig().getBoolean("broadcast", true);
    }

    public ZoneId todayZone() {
        String id = plugin.getConfig().getString("today-timezone", "UTC");
        try {
            return ZoneId.of(id);
        } catch (Exception e) {
            plugin.getLogger().warning("Invalid today-timezone '" + id + "', falling back to UTC");
            return ZoneId.of("UTC");
        }
    }

    /** Raw (uncolored) message template without the prefix, for formatting stat lines. */
    public String template(String key) {
        return plugin.getConfig().getString("messages." + key, "messages." + key);
    }

    /** Colored message with prefix and {placeholder} substitution applied. */
    public String message(String key, Map<String, String> placeholders) {
        String prefix = plugin.getConfig().getString("messages.prefix", "");
        return colorize(prefix + apply(template(key), placeholders));
    }

    public String message(String key) {
        return message(key, Map.of());
    }

    public static String apply(String template, Map<String, String> placeholders) {
        String out = template;
        for (Map.Entry<String, String> entry : placeholders.entrySet()) {
            out = out.replace("{" + entry.getKey() + "}", entry.getValue());
        }
        return out;
    }

    public static String colorize(String message) {
        return ChatColor.translateAlternateColorCodes('&', message);
    }
}
