package com.yayuy.overgrownvegetation.siege;

import com.yayuy.overgrownvegetation.ModTags;
import com.yayuy.overgrownvegetation.config.OvergrownVegetationConfig;
import com.yayuy.overgrownvegetation.corruption.CorruptionRegistry;
import com.yayuy.overgrownvegetation.corruption.CorruptionSpreader;
import com.yayuy.overgrownvegetation.corruption.OvergrownBiomeConverter;
import com.yayuy.overgrownvegetation.phase.CorruptionCounter;
import it.unimi.dsi.fastutil.longs.LongOpenHashSet;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.Vec3;

/**
 * Applies the siege bomb's noisy surface-corruption disc using the fork's current corruption APIs.
 *
 * <p>This is intentionally separate from the older ParasitizedCreeperDetonation class, which is parked
 * in the current source branch along with other non-core systems.
 */
public final class SiegeSurfaceCorruption {

    public static void corruptSurfaceDisc(ServerLevel level, Vec3 center, double radius, double noiseAmplitude) {
        if (radius <= 0.0D) {
            return;
        }
        RandomSource random = level.random;
        double seed = (center.x * 0.11D) + (center.z * 0.13D) + random.nextInt(1024);
        int cx = (int) Math.floor(center.x);
        int cy = (int) Math.floor(center.y);
        int cz = (int) Math.floor(center.z);
        int scan = (int) Math.ceil(radius + noiseAmplitude) + 1;

        BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
        LongOpenHashSet touchedChunks = new LongOpenHashSet();
        int corruptedBlocks = 0;

        for (int dx = -scan; dx <= scan; dx++) {
            for (int dz = -scan; dz <= scan; dz++) {
                double dist = Math.sqrt(dx * dx + dz * dz);
                double effectiveRadius = radius + wobbleDisc(dx, dz, seed) * noiseAmplitude;
                if (dist > effectiveRadius) {
                    continue;
                }
                if (dist > effectiveRadius - 1.5D && random.nextFloat() < 0.5F) {
                    continue;
                }

                int x = cx + dx;
                int z = cz + dz;
                pos.set(x, cy, z);
                if (!level.isLoaded(pos)) {
                    continue;
                }

                int top = level.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, x, z) - 1;
                if (Math.abs(top - cy) > 24) {
                    continue;
                }

                for (int depth = 0; depth < 3; depth++) {
                    pos.set(x, top - depth, z);
                    BlockState state = level.getBlockState(pos);
                    if (state.isAir() || state.is(ModTags.CORRUPTED)
                            || !CorruptionRegistry.canCorrupt(level, pos, state)) {
                        continue;
                    }

                    BlockState corrupted = CorruptionRegistry.corrupt(level, pos, state, random);
                    if (CorruptionRegistry.noChange(state, corrupted)) {
                        if (depth == 0) {
                            CorruptionSpreader.growPlantsIfNewlyCovered(level, pos, state);
                        }
                        continue;
                    }

                    BlockPos placed = pos.immutable();
                    CorruptionRegistry.placeCorrupted(level, placed, state, corrupted, Block.UPDATE_ALL);
                    corruptedBlocks++;
                    if (depth == 0) {
                        CorruptionSpreader.growSurfacePlants(level, placed, corrupted,
                                OvergrownVegetationConfig.COMMON.growthChance.get());
                    }
                    touchedChunks.add(ChunkPos.asLong(x >> 4, z >> 4));
                }
            }
        }

        CorruptionCounter.record(level, corruptedBlocks);
        for (long packedChunk : touchedChunks) {
            OvergrownBiomeConverter.maybeConvert(level, new ChunkPos(packedChunk));
        }
    }

    /** Returns a low-frequency radial wobble in approximately the range -1 to +1. */
    private static double wobbleDisc(int dx, int dz, double seed) {
        double value = Math.sin(dx * 0.35D + seed)
                + Math.sin(dz * 0.35D + seed * 1.3D)
                + Math.sin((dx + dz) * 0.2D + seed * 1.9D);
        return value / 3.0D;
    }

    private SiegeSurfaceCorruption() {
    }
}
