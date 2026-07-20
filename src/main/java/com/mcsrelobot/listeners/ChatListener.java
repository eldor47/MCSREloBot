package com.mcsrelobot.listeners;

import com.mcsrelobot.McsrEloBotPlugin;
import com.mcsrelobot.Permissions;
import com.mcsrelobot.StatsService;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.player.AsyncPlayerChatEvent;

/**
 * Handles the oshbot-style chat aliases: "+elo [name]", "+pb [name]", "+today [name]".
 * The chat message stays visible (like a Twitch bot command) and the response follows.
 */
public class ChatListener implements Listener {

    private final McsrEloBotPlugin plugin;
    private final StatsService stats;

    public ChatListener(McsrEloBotPlugin plugin, StatsService stats) {
        this.plugin = plugin;
        this.stats = stats;
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onPlayerChat(AsyncPlayerChatEvent event) {
        if (!plugin.getConfigManager().chatAliasesEnabled()) {
            return;
        }
        String prefix = plugin.getConfigManager().chatPrefix();
        String message = event.getMessage().trim();
        if (!message.startsWith(prefix)) {
            return;
        }

        String[] tokens = message.substring(prefix.length()).split("\\s+");
        if (tokens.length == 0 || tokens[0].isEmpty()) {
            return;
        }
        String commandWord = tokens[0].toLowerCase();
        Player player = event.getPlayer();
        String target = tokens.length > 1 ? tokens[1] : player.getName();

        switch (commandWord) {
            case "elo" -> run(player, Permissions.ELO, () -> stats.requestElo(player, target));
            case "pb" -> run(player, Permissions.PB, () -> stats.requestPb(player, target));
            case "today" -> run(player, Permissions.TODAY, () -> stats.requestToday(player, target));
            default -> {
            }
        }
    }

    private void run(Player player, String permission, Runnable action) {
        // Silently ignore when unpermitted so chat starting with "+" doesn't spam errors.
        if (player.hasPermission(permission)) {
            action.run();
        }
    }
}
