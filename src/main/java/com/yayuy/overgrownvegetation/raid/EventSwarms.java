package com.yayuy.overgrownvegetation.raid;

import com.yayuy.overgrownvegetation.hypergrowth.HypergrowthEventSwarms;
import com.yayuy.overgrownvegetation.hypergrowth.swarm.HypergrowthSwarmOrigin;
import com.yayuy.overgrownvegetation.swarm.SwarmOrigin;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;

/** Compatibility facade retaining Siege reinforcements in the shared Hypergrowth swarm lifecycle. */
public final class EventSwarms {
    public record Placement(EntityType<?> type, BlockPos pos) {}
    private EventSwarms() {}
    public static int spawnPlaced(ServerLevel level, List<Placement> placements, SwarmOrigin origin,
                                  String eventId, @Nullable LivingEntity target) {
        List<HypergrowthEventSwarms.Placement> converted = new ArrayList<>(placements.size());
        for (Placement p : placements) {
            converted.add(new HypergrowthEventSwarms.Placement(p.type(), p.pos()));
        }
        return HypergrowthEventSwarms.spawnPlaced(level, converted, HypergrowthSwarmOrigin.SIEGE, eventId, target);
    }
}
