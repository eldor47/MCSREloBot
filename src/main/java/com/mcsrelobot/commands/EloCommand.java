package com.mcsrelobot.commands;

import com.mcsrelobot.McsrEloBotPlugin;
import com.mcsrelobot.StatsService;
import org.bukkit.command.CommandSender;

public class EloCommand extends StatsCommandBase {

    public EloCommand(McsrEloBotPlugin plugin, StatsService stats) {
        super(plugin, stats);
    }

    @Override
    protected void handle(CommandSender sender, String targetName) {
        stats.requestElo(sender, targetName);
    }
}
