package com.mcsrelobot.commands;

import com.mcsrelobot.McsrEloBotPlugin;
import com.mcsrelobot.StatsService;
import org.bukkit.Bukkit;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.bukkit.entity.Player;

import java.util.List;

/** Shared arg handling + tab completion for /elo, /pb, /today. */
public abstract class StatsCommandBase implements CommandExecutor, TabCompleter {

    protected final McsrEloBotPlugin plugin;
    protected final StatsService stats;

    protected StatsCommandBase(McsrEloBotPlugin plugin, StatsService stats) {
        this.plugin = plugin;
        this.stats = stats;
    }

    protected abstract void handle(CommandSender sender, String targetName);

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        String target;
        if (args.length > 0) {
            target = args[0];
        } else if (sender instanceof Player player) {
            target = player.getName();
        } else {
            sender.sendMessage(plugin.getConfigManager().message("console-needs-name"));
            return true;
        }
        handle(sender, target);
        return true;
    }

    @Override
    public List<String> onTabComplete(CommandSender sender, Command command, String alias, String[] args) {
        if (args.length != 1) {
            return List.of();
        }
        String prefix = args[0].toLowerCase();
        return Bukkit.getOnlinePlayers().stream()
                .map(Player::getName)
                .filter(name -> name.toLowerCase().startsWith(prefix))
                .sorted()
                .toList();
    }
}
