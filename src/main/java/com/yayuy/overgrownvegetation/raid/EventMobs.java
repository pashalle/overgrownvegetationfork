package com.yayuy.overgrownvegetation.raid;

import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import org.jetbrains.annotations.Nullable;

/** Compatibility facade routing the historical Siege origin into the shared Hypergrowth event store. */
public final class EventMobs {
    public enum Kind { SIEGE }
    private EventMobs() {}
    public static int count(ServerLevel level, Kind kind, String id) {
        return com.yayuy.overgrownvegetation.hypergrowth.HypergrowthEventMobs.count(
                level, com.yayuy.overgrownvegetation.hypergrowth.HypergrowthEventMobs.Kind.SIEGE, id);
    }
    public static void releaseOrigin(MinecraftServer server, Kind kind, @Nullable String id) {
        com.yayuy.overgrownvegetation.hypergrowth.HypergrowthEventMobs.releaseOrigin(
                server, com.yayuy.overgrownvegetation.hypergrowth.HypergrowthEventMobs.Kind.SIEGE, id);
    }
}
