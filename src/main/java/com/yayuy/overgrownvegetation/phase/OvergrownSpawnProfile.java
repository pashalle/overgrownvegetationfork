package com.yayuy.overgrownvegetation.phase;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.entity.EntityType;

/**
 * Legacy Hypergrowth swarm probability defaults.
 *
 * <p>The current ecology population table was deliberately separated into SpawnTable;
 * this adapter preserves only the rare-member probabilities still consumed by
 * HypergrowthSwarmTable. Explicit per-wave chances in hypergrowth/swarm.json override
 * these defaults.
 */
public final class OvergrownSpawnProfile {

    private static final double RARE_CHANCE = 0.08D;
    private static final double SKY_CHANCE = 0.04D;

    public static double spawnChance(EntityType<?> type) {
        String id = BuiltInRegistries.ENTITY_TYPE.getKey(type).getPath();
        return switch (id) {
            case "phyllosens", "sporophyll",
                 "falcimnes", "scutimnes", "acumnes",
                 "bathymnes", "erebomnes", "voramnes", "fodimnes" -> RARE_CHANCE;
            case "pedicula" -> SKY_CHANCE;
            default -> 1.0D;
        };
    }

    private OvergrownSpawnProfile() {
    }
}
