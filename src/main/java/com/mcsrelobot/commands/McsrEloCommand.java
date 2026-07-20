package com.mcsrelobot.commands;

import com.mcsrelobot.McsrEloBotPlugin;
import com.mcsrelobot.Permissions;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;

import java.util.List;

/** /mcsrelo reload — admin command. */
public class McsrEloCommand implements CommandExecutor, TabCompleter {

    private final McsrEloBotPlugin plugin;

    public McsrEloCommand(McsrEloBotPlugin plugin) {
        this.plugin = plugin;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (args.length == 1 && args[0].equalsIgnoreCase("reload")) {
            if (!sender.hasPermission(Permissions.ADMIN_RELOAD)) {
                sender.sendMessage(plugin.getConfigManager().message("no-permission"));
                return true;
            }
            plugin.getConfigManager().reload();
            plugin.getCacheManager().clear();
            sender.sendMessage(plugin.getConfigManager().message("reloaded"));
            return true;
        }
        return false;
    }

    @Override
    public List<String> onTabComplete(CommandSender sender, Command command, String alias, String[] args) {
        if (args.length == 1 && sender.hasPermission(Permissions.ADMIN_RELOAD)) {
            return "reload".startsWith(args[0].toLowerCase()) ? List.of("reload") : List.of();
        }
        return List.of();
    }
}
