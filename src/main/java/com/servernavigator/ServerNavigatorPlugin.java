package com.servernavigator;

import org.bstats.bukkit.Metrics;
import org.bukkit.plugin.java.JavaPlugin;

public class ServerNavigatorPlugin extends JavaPlugin {

    private NavigatorConfig navigatorConfig;
    private NavigatorManager navigatorManager;

    @Override
    public void onEnable() {
        saveDefaultConfig();

        this.navigatorConfig = new NavigatorConfig(this);
        this.navigatorConfig.load();

        this.navigatorManager = new NavigatorManager(this);

        // Register BungeeCord plugin messaging channel for [BUNGEE] server transfers
        getServer().getMessenger().registerOutgoingPluginChannel(this, "BungeeCord");

        // Initialize bStats metrics
        int pluginId = 36192;
        Metrics metrics = new Metrics(this, pluginId);

        // Register events
        getServer().getPluginManager().registerEvents(new NavigatorListener(this), this);

        // Register command
        NavigatorCommand cmd = new NavigatorCommand(this);
        if (getCommand("navigator") != null) {
            getCommand("navigator").setExecutor(cmd);
            getCommand("navigator").setTabCompleter(cmd);
        }

        getLogger().info("ServerNavigator v" + getDescription().getVersion() + " has been enabled!");
    }

    @Override
    public void onDisable() {
        getServer().getMessenger().unregisterOutgoingPluginChannel(this, "BungeeCord");
        getLogger().info("ServerNavigator has been disabled.");
    }

    public NavigatorConfig getNavigatorConfig() {
        return navigatorConfig;
    }

    public NavigatorManager getNavigatorManager() {
        return navigatorManager;
    }
}
