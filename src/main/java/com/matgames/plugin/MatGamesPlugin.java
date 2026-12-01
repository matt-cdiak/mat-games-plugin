
package com.matgames.plugin;

import org.bukkit.plugin.java.JavaPlugin;

public class MatGamesPlugin extends JavaPlugin {

    private SpawnQueueManager spawnQueueManager;

    @Override
    public void onEnable() {
        saveDefaultConfig();

        String targetPlayer = getConfig().getString("target-player");

        getLogger().info("Mat Games Plugin iniciado!");
        getLogger().info("Jogador de referência: " + targetPlayer);

        spawnQueueManager = new SpawnQueueManager(this);
        spawnQueueManager.start();

        getCommand("matgames").setExecutor(new TestSpawnCommand(this));
    }

    @Override
    public void onDisable() {
        if (spawnQueueManager != null) {
            spawnQueueManager.stop();
        }

        getLogger().info("Mat Games Plugin desligado!");
    }

    public SpawnQueueManager getSpawnQueueManager() {
        return spawnQueueManager;
    }
}
