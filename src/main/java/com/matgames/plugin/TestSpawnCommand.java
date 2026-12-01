
package com.matgames.plugin;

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

        if (args.length != 2 || !args[0].equalsIgnoreCase("testspawn")) {
            sender.sendMessage("Use: /matgames testspawn <entidade>");
            return true;
        }

        EntityType entityType;

        try {
            entityType = EntityType.valueOf(args[1].toUpperCase(Locale.ROOT));
        } catch (IllegalArgumentException exception) {
            sender.sendMessage("Entidade inválida: " + args[1]);
            return true;
        }

        if (entityType.getEntityClass() == null) {
            sender.sendMessage("Essa entidade não pode ser criada.");
            return true;
        }

        String targetName = plugin.getConfig().getString("target-player");
        Player target = Bukkit.getPlayerExact(targetName);

        if (target == null) {
            sender.sendMessage("Jogador de referência não está online.");
            return true;
        }

        Location safeLocation = spawnFinder.findSafeLocation(
                target.getLocation(),
                entityType
        );

        if (safeLocation == null) {
            sender.sendMessage("Nenhuma posição segura encontrada.");
            return true;
        }

        safeLocation.getWorld().spawnEntity(safeLocation, entityType);

        sender.sendMessage("Entidade criada: " + entityType.name());

        return true;
    }
}
