
package com.matgames.plugin;

import java.util.ArrayDeque;
import java.util.Queue;

import net.kyori.adventure.text.serializer.gson.GsonComponentSerializer;

import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;
import org.bukkit.scheduler.BukkitTask;

public class SpawnQueueManager {

    private final MatGamesPlugin plugin;
    private final Queue<SpawnRequest> queue;
    private final SafeSpawnFinder spawnFinder;

    private BukkitTask processingTask;

    public SpawnQueueManager(MatGamesPlugin plugin) {
        this.plugin = plugin;
        this.queue = new ArrayDeque<>();
        this.spawnFinder = new SafeSpawnFinder();
    }

    public void addRequest(SpawnRequest request) {
        queue.add(request);

        plugin.getLogger().info(
                "Spawn adicionado à fila: " + request.getEntityType()
                        + " | Origem: " + request.getSource()
                        + " | Pendentes: " + queue.size()
        );
    }

    public void start() {
        if (processingTask != null) {
            return;
        }

        // Tenta processar um pedido a cada segundo.
        processingTask = Bukkit.getScheduler().runTaskTimer(
                plugin,
                this::processNext,
                20L,
                20L
        );
    }

    public void stop() {
        if (processingTask != null) {
            processingTask.cancel();
            processingTask = null;
        }
    }

    private void processNext() {
        SpawnRequest request = queue.peek();

        if (request == null) {
            return;
        }

        String targetName = plugin.getConfig().getString("target-player");
        Player target = Bukkit.getPlayerExact(targetName);

        if (target == null) {
            return;
        }

        Location safeLocation = spawnFinder.findSafeLocation(
                target.getLocation(),
                request.getEntityType(),
                request.getDistance()
        );

        if (safeLocation == null) {
            return;
        }

        try {
            Entity spawned = safeLocation.getWorld().spawnEntity(
                    safeLocation,
                    request.getEntityType()
            );

            if (spawned == null) {
                return;
            }

            String customName = request.getCustomName();

            if (customName != null && !customName.isBlank()) {
                spawned.customName(
                        GsonComponentSerializer.gson().deserialize(customName)
                );

                spawned.setCustomNameVisible(true);
            }

            queue.remove();

            plugin.getLogger().info(
                    "Spawn concluído: " + request.getEntityType()
                            + " | Origem: " + request.getSource()
                            + " | Pendentes: " + queue.size()
            );

        } catch (Exception exception) {
            plugin.getLogger().warning(
                    "Falha ao criar entidade: " + exception.getMessage()
            );
        }
    }

    public int getQueueSize() {
        return queue.size();
    }
}
