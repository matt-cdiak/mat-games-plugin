
package com.matgames.plugin;

import org.bukkit.entity.EntityType;

public class SpawnRequest {

    private final EntityType entityType;
    private final double distance;
    private final String source;
    private final String customName;

    public SpawnRequest(
            EntityType entityType,
            double distance,
            String source,
            String customName) {

        this.entityType = entityType;
        this.distance = distance;
        this.source = source;
        this.customName = customName;
    }

    public EntityType getEntityType() {
        return entityType;
    }

    public double getDistance() {
        return distance;
    }

    public String getSource() {
        return source;
    }

    public String getCustomName() {
        return customName;
    }
}
