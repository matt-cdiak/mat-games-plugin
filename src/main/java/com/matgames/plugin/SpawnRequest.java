
package com.matgames.plugin;

import org.bukkit.entity.EntityType;

public class SpawnRequest {

    private final EntityType entityType;
    private final double distance;
    private final String source;

    public SpawnRequest(EntityType entityType, double distance, String source) {
        this.entityType = entityType;
        this.distance = distance;
        this.source = source;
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
}
