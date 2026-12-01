
package com.matgames.plugin;

import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.Base64;
import java.util.Locale;

import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.Player;

public class TestSpawnCommand implements CommandExecutor {

    private final MatGamesPlugin plugin;
    private final SafeSpawnFinder spawnFinder;

    public TestSpawnCommand(MatGamesPlugin plugin) {
        this.plugin = plugin;
        this.spawnFinder = new SafeSpawnFinder();
    }

    @Override
    public boolean onCommand(
            CommandSender sender,
            Command command,
            String label,
            String[] args) {

        if (args.length == 2 && args[0].equalsIgnoreCase("testspawn")) {
            testSpawn(sender, args[1]);
            return true;
        }

        if (args.length >= 4 && args[0].equalsIgnoreCase("spawn")) {
            addToQueue(sender, args);
            return true;
        }

        sender.sendMessage("Comandos disponíveis:");
        sender.sendMessage("/matgames testspawn <entidade>");
        sender.sendMessage("/matgames spawn <entidade> <quantidade> <distancia> [origem]");

        return true;
    }

    private void testSpawn(CommandSender sender, String entityName) {
        EntityType entityType = parseEntityType(sender, entityName);

        if (entityType == null) {
            return;
        }

        String targetName = plugin.getConfig().getString("target-player");
        Player target = Bukkit.getPlayerExact(targetName);

        if (target == null) {
            sender.sendMessage("Jogador de referência não está online.");
            return;
        }

        Location safeLocation = spawnFinder.findSafeLocation(
                target.getLocation(),
                entityType,
                2.0
        );

        if (safeLocation == null) {
            sender.sendMessage("Nenhuma posição segura encontrada.");
            return;
        }

        safeLocation.getWorld().spawnEntity(safeLocation, entityType);
        sender.sendMessage("Entidade criada: " + entityType.name());
    }

    private void addToQueue(CommandSender sender, String[] args) {
        EntityType entityType = parseEntityType(sender, args[1]);

        if (entityType == null) {
            return;
        }

        int amount;
        double distance;

        try {
            amount = Integer.parseInt(args[2]);
            distance = Double.parseDouble(args[3]);
        } catch (NumberFormatException exception) {
            sender.sendMessage("Quantidade ou distância inválida.");
            return;
        }

        if (amount < 1 || amount > 100) {
            sender.sendMessage("A quantidade deve estar entre 1 e 100.");
            return;
        }

        if (!Double.isFinite(distance) || distance < 1 || distance > 20) {
            sender.sendMessage("A distância deve estar entre 1 e 20.");
            return;
        }

        String source;
        String customName = null;

        if (args.length >= 5 && args[4].equalsIgnoreCase("--encoded")) {

            if (args.length != 7) {
                sender.sendMessage("Parâmetros codificados inválidos.");
                return;
            }

            try {
                source = decodeBase64(args[5]);
                customName = decodeBase64(args[6]);
            } catch (IllegalArgumentException exception) {
                sender.sendMessage("Falha ao decodificar os dados do spawn.");
                return;
            }

        } else {
            source = args.length > 4
                    ? String.join(" ", Arrays.copyOfRange(args, 4, args.length))
                    : "Comando: " + sender.getName();
        }

        for (int i = 0; i < amount; i++) {
            plugin.getSpawnQueueManager().addRequest(
                    new SpawnRequest(entityType, distance, source, customName)
            );
        }

        sender.sendMessage(
                amount + " solicitações adicionadas à fila. Pendentes: "
                        + plugin.getSpawnQueueManager().getQueueSize()
        );
    }

    private String decodeBase64(String value) {
        byte[] decoded = Base64.getUrlDecoder().decode(value);

        return new String(decoded, StandardCharsets.UTF_8);
    }

    private EntityType parseEntityType(CommandSender sender, String entityName) {
        EntityType entityType;

        try {
            entityType = EntityType.valueOf(entityName.toUpperCase(Locale.ROOT));
        } catch (IllegalArgumentException exception) {
            sender.sendMessage("Entidade inválida: " + entityName);
            return null;
        }

        if (entityType.getEntityClass() == null) {
            sender.sendMessage("Essa entidade não pode ser criada.");
            return null;
        }

        return entityType;
    }
}
