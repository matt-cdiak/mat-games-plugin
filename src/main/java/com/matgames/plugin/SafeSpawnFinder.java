
package com.matgames.plugin;

import org.bukkit.util.BoundingBox;
import org.bukkit.block.data.Waterlogged;
import org.bukkit.Location;
import org.bukkit.block.Block;
import org.bukkit.entity.Entity;
import org.bukkit.entity.EntityType;

public class SafeSpawnFinder {

    public Location findSafeLocation(
            Location origin,
            EntityType entityType,
            double distance) {

        if (origin.getWorld() == null) {
            return null;
        }

        Location[] candidates = getCandidateLocations(origin, distance);
        int originY = origin.getBlockY();

        for (Location candidate : candidates) {
            int x = candidate.getBlockX();
            int z = candidate.getBlockZ();

            int chunkX = x >> 4;
            int chunkZ = z >> 4;

            if (!origin.getWorld().isChunkLoaded(chunkX, chunkZ)) {
                continue;
            }

            for (int y = originY + 2; y >= originY - 3; y--) {
                if (y < origin.getWorld().getMinHeight()
                        || y >= origin.getWorld().getMaxHeight()) {
                    continue;
                }

                Location spawnLocation = new Location(
                        origin.getWorld(),
                        x + 0.5,
                        y + 1,
                        z + 0.5,
                        origin.getYaw(),
                        origin.getPitch()
                );

                if (hasSpace(spawnLocation, entityType)) {
                    return spawnLocation;
                }
            }
        }

        return null;
    }

    private Location[] getCandidateLocations(Location origin, double distance) {
        Location[] candidates = new Location[8];

        for (int i = 0; i < 8; i++) {
            double angle = Math.toRadians(origin.getYaw() + (i * 45));

            double x = -Math.sin(angle) * distance;
            double z = Math.cos(angle) * distance;

            candidates[i] = origin.clone().add(x, 0, z);
        }

        return candidates;
    }

    private boolean hasSpace(Location location, EntityType entityType) {
        Class<? extends Entity> entityClass = entityType.getEntityClass();

        if (entityClass == null || location.getWorld() == null) {
            return false;
        }

        Entity entity = location.getWorld().createEntity(location, entityClass);

        BoundingBox box = entity.getBoundingBox();

        int minX = (int) Math.floor(box.getMinX());
        int maxX = (int) Math.floor(Math.nextDown(box.getMaxX()));
        int minY = (int) Math.floor(box.getMinY());
        int maxY = (int) Math.floor(Math.nextDown(box.getMaxY()));
        int minZ = (int) Math.floor(box.getMinZ());
        int maxZ = (int) Math.floor(Math.nextDown(box.getMaxZ()));

        if (minY < location.getWorld().getMinHeight()
                || maxY >= location.getWorld().getMaxHeight()) {
            return false;
        }

        // Verifica todos os chunks ocupados pela entidade.
        for (int x = minX >> 4; x <= maxX >> 4; x++) {
            for (int z = minZ >> 4; z <= maxZ >> 4; z++) {
                if (!location.getWorld().isChunkLoaded(x, z)) {
                    return false;
                }
            }
        }

        // Verifica líquidos dentro da caixa de colisão.
        for (int x = minX; x <= maxX; x++) {
            for (int y = minY; y <= maxY; y++) {
                for (int z = minZ; z <= maxZ; z++) {
                    Block block = location.getWorld().getBlockAt(x, y, z);

                    if (block.isLiquid()) {
                        return false;
                    }

                    if (block.getBlockData() instanceof Waterlogged waterlogged
                            && waterlogged.isWaterlogged()) {
                        return false;
                    }
                }
            }
        }

        // Verifica suporte em toda a área ocupada pela entidade.
        return hasSafeGround(box, location)
                && !entity.collidesAt(location);
    }

    private boolean hasSafeGround(BoundingBox box, Location location) {
        int supportY = (int) Math.floor(Math.nextDown(box.getMinY()));

        int minX = (int) Math.floor(box.getMinX());
        int maxX = (int) Math.floor(Math.nextDown(box.getMaxX()));

        int minZ = (int) Math.floor(box.getMinZ());
        int maxZ = (int) Math.floor(Math.nextDown(box.getMaxZ()));

        for (int x = minX; x <= maxX; x++) {
            for (int z = minZ; z <= maxZ; z++) {
                Block groundBlock = location.getWorld().getBlockAt(
                        x,
                        supportY,
                        z
                );

                if (!isSafeGround(groundBlock)) {
                    return false;
                }
            }
        }

        return true;
    }

    private boolean isSafeGround(Block block) {
        if (!block.getType().isSolid() || block.isLiquid()) {
            return false;
        }

        String material = block.getType().name();

        return !material.contains("MAGMA")
                && !material.contains("CACTUS")
                && !material.contains("CAMPFIRE")
                && !material.contains("FIRE");
    }
}
