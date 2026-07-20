package com.mcsrelobot;

import com.mcsrelobot.api.McsrApiClient;
import com.mcsrelobot.commands.EloCommand;
import com.mcsrelobot.commands.McsrEloCommand;
import com.mcsrelobot.commands.PbCommand;
import com.mcsrelobot.commands.StatsCommandBase;
import com.mcsrelobot.commands.TodayCommand;
import com.mcsrelobot.listeners.ChatListener;
import com.mcsrelobot.managers.CacheManager;
import com.mcsrelobot.managers.ConfigManager;
import com.mcsrelobot.managers.CooldownManager;
import com.mcsrelobot.util.StatFormatter;
import org.bukkit.command.PluginCommand;
import org.bukkit.plugin.java.JavaPlugin;

public class McsrEloBotPlugin extends JavaPlugin {

    private ConfigManager configManager;
    private CacheManager cacheManager;
    private StatsService statsService;

    @Override
    public void onEnable() {
        saveDefaultConfig();

        configManager = new ConfigManager(this);
        cacheManager = new CacheManager();
        statsService = new StatsService(
                this,
                configManager,
                new McsrApiClient(),
                cacheManager,
                new CooldownManager(),
                new StatFormatter(configManager));

        registerStatsCommand("elo", new EloCommand(this, statsService));
        registerStatsCommand("pb", new PbCommand(this, statsService));
        registerStatsCommand("today", new TodayCommand(this, statsService));

        PluginCommand admin = getCommand("mcsrelo");
        McsrEloCommand adminExecutor = new McsrEloCommand(this);
        admin.setExecutor(adminExecutor);
        admin.setTabCompleter(adminExecutor);

        getServer().getPluginManager().registerEvents(new ChatListener(this, statsService), this);

        getLogger().info("MCSREloBot enabled - /elo, /pb, /today"
                + (configManager.chatAliasesEnabled()
                        ? " and " + configManager.chatPrefix() + "elo chat aliases" : ""));
    }

    private void registerStatsCommand(String name, StatsCommandBase executor) {
        PluginCommand command = getCommand(name);
        command.setExecutor(executor);
        command.setTabCompleter(executor);
    }

    public ConfigManager getConfigManager() {
        return configManager;
    }

    public CacheManager getCacheManager() {
        return cacheManager;
    }

    public StatsService getStatsService() {
        return statsService;
    }
}
