package com.mcsrelobot.commands;

import com.mcsrelobot.McsrEloBotPlugin;
import com.mcsrelobot.StatsService;
import org.bukkit.command.CommandSender;

public class PbCommand extends StatsCommandBase {

    public PbCommand(McsrEloBotPlugin plugin, StatsService stats) {
        super(plugin, stats);
    }

    @Override
    protected void handle(CommandSender sender, String targetName) {
        stats.requestPb(sender, targetName);
    }
}
