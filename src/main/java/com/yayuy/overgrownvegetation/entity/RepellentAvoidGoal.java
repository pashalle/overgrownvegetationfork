package com.yayuy.overgrownvegetation.entity;

import com.yayuy.overgrownvegetation.data.DesignData;
import com.yayuy.overgrownvegetation.defense.RepellentLamps;
import com.yayuy.overgrownvegetation.hypergrowth.swarm.HypergrowthSwarm;
import com.yayuy.overgrownvegetation.hypergrowth.swarm.HypergrowthSwarmMember;
import com.yayuy.overgrownvegetation.hypergrowth.swarm.goal.HypergrowthSwarmGoals;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.navigation.PathNavigation;
import net.minecraft.world.entity.ai.navigation.WallClimberNavigation;
import net.minecraft.world.entity.ai.util.DefaultRandomPos;
import net.minecraft.world.level.pathfinder.Path;
import net.minecraft.world.phys.Vec3;

import javax.annotation.Nullable;
import java.util.EnumSet;

/**
 * Pushes eligible legacy Hypergrowth units out of an active repellent-lamp radius.
 * The behavior is shared with the current entity roster through an event injector.
 */
public final class RepellentAvoidGoal extends Goal {

    private static final int REPATH_INTERVAL = 10;

    private final PathfinderMob mob;
    private final double speedModifier;
    @Nullable
    private BlockPos lamp;
    private int repathTimer;
    private boolean lastMoveFailed;
    private int failStreak;

    public RepellentAvoidGoal(PathfinderMob mob, double speedModifier) {
        this.mob = mob;
        this.speedModifier = speedModifier;
        setFlags(EnumSet.of(Flag.MOVE));
    }

    @Nullable
    private BlockPos lampNearby() {
        return RepellentLamps.nearestActive(this.mob.level(), this.mob.position(),
                DesignData.defense().lampRadius());
    }

    private boolean breachingPastLamps() {
        HypergrowthSwarm swarm = HypergrowthSwarmMember.swarmOf(this.mob);
        return HypergrowthSwarmGoals.breachIgnoresLamps(swarm);
    }

    @Override
    public boolean canUse() {
        if (this.mob.level().isClientSide) {
            return false;
        }
        this.lamp = lampNearby();
        return this.lamp != null && !breachingPastLamps();
    }

    @Override
    public boolean canContinueToUse() {
        this.lamp = lampNearby();
        return this.lamp != null && !breachingPastLamps();
    }

    @Override
    public void start() {
        this.repathTimer = 0;
        this.lastMoveFailed = false;
        this.failStreak = 0;
        this.mob.setTarget(null);
    }

    @Override
    public void stop() {
        this.lamp = null;
        this.mob.getNavigation().stop();
    }

    @Override
    public void tick() {
        if (this.lamp == null) {
            return;
        }
        if (--this.repathTimer > 0 && (this.lastMoveFailed || !this.mob.getNavigation().isDone())) {
            return;
        }
        this.repathTimer = REPATH_INTERVAL;
        Vec3 lampPos = Vec3.atCenterOf(this.lamp);
        Vec3 away = DefaultRandomPos.getPosAway(this.mob, 16, 7, lampPos);
        if (away == null) {
            Vec3 dir = this.mob.position().subtract(lampPos);
            double len = dir.horizontalDistance();
            if (len < 1.0E-3D) {
                dir = new Vec3(1.0D, 0.0D, 0.0D);
                len = 1.0D;
            }
            double reach = DesignData.defense().lampRadius() + 4.0D;
            away = lampPos.add(dir.x / len * reach, 0.0D, dir.z / len * reach);
        }

        PathNavigation navigation = this.mob.getNavigation();
        boolean moving = navigation.moveTo(away.x, away.y, away.z, this.speedModifier);
        Path path = navigation.getPath();
        this.lastMoveFailed = !beelinesWithoutPath(navigation)
                && (!moving || path == null || (!path.canReach() && path.getNodeCount() <= 1));
        if (this.lastMoveFailed) {
            this.failStreak = Math.min(this.failStreak + 1, 8);
            this.repathTimer = Math.min(REPATH_INTERVAL, 1 << this.failStreak);
        } else {
            this.failStreak = 0;
        }
    }

    private boolean beelinesWithoutPath(PathNavigation navigation) {
        // Vanilla wall-climbing mobs can continue moving with no path. Do not throttle their steering.
        return navigation instanceof WallClimberNavigation && !(this.mob instanceof ArboraEntity);
    }
}
