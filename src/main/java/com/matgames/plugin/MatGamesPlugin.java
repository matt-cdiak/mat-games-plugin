package com.matgames.plugin;

import org.bukkit.plugin.java.JavaPlugin;

public class MatGamesPlugin extends JavaPlugin {

    @Override
    public void onEnable() {
        saveDefaultConfig();

        String targetPlayer = getConfig().getString("target-player");

        getLogger().info("Mat Games Plugin iniciado!");
        getLogger().info("Jogador de referência: " + targetPlayer);

        getCommand("matgames").setExecutor(new TestSpawnCommand(this));
    }

    @Override
    public void onDisable() {
        getLogger().info("Mat Games Plugin desligado!");
    }
}