package com.yayuy.overgrownvegetation.entity;

import com.yayuy.overgrownvegetation.ModTags;
import com.yayuy.overgrownvegetation.config.OvergrownVegetationConfig;
import com.yayuy.overgrownvegetation.effect.SporeInfectionEffects;
import com.yayuy.overgrownvegetation.hypergrowth.swarm.goal.HypergrowthSwarmSpreadGoal;
import com.yayuy.overgrownvegetation.phase.MobGroup;
import com.yayuy.overgrownvegetation.phase.ParasitizedMob;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.AABB;

/** Small SIT-mode spore session shared by an individual Shielder and its swarm spread action. */
public final class SporeSpreadSession {
    public enum Style { SIT }

    private final OvergrownShielderEntity mob;
    private final InvaderSporeField field;
    private int ticks;

    public SporeSpreadSession(OvergrownShielderEntity mob, int radius, Style style) {
        this.mob = mob;
        this.field = new InvaderSporeField(mob.blockPosition(), radius,
                InvaderSporeField.defaultInterval(), mob.getRandom());
    }

    public void begin(ServerLevel level) {
        level.playSound(null, mob.blockPosition(), SoundEvents.SCULK_CATALYST_BLOOM,
                SoundSource.HOSTILE, 1.0F, 0.6F);
    }

    public void tick(ServerLevel level) {
        ticks++;
        mob.getNavigation().stop();
        mob.setZza(0.0F);
        mob.setXxa(0.0F);
        mob.setDeltaMovement(0.0D, mob.getDeltaMovement().y, 0.0D);
        if (ticks % 20 == 1) infectNearby(level);
        field.spread(level, mob.blockPosition());
    }

    public boolean isExhausted() {
        return field.isFinished();
    }

    public void finish(ServerLevel level) {
        // SIT mode does not spawn new mobs; it only spreads corruption and infection.
    }

    public static boolean onCorruptedGround(Mob mob) {
        return mob.level().getBlockState(mob.blockPosition().below()).is(ModTags.CORRUPTED);
    }

    public static HypergrowthSwarmSpreadGoal.Action sitAction(OvergrownShielderEntity mob) {
        return new HypergrowthSwarmSpreadGoal.Action() {
            private SporeSpreadSession session;
            public boolean shouldSkip() { return mob.onGround() && onCorruptedGround(mob); }
            public boolean canStart() { return !mob.isBusy() && mob.onGround() && !mob.isInWater(); }
            public void start(ServerLevel level) {
                mob.setActionState(OvergrownShielderEntity.STATE_SIT);
                mob.getNavigation().stop();
                session = new SporeSpreadSession(mob, mob.sporeCorruptionRadius(), Style.SIT);
                session.begin(level);
            }
            public void tick(ServerLevel level) { if (session != null) session.tick(level); }
            public boolean isFinished() { return session == null || session.isExhausted()
                    || mob.getActionState() != OvergrownShielderEntity.STATE_SIT; }
            public void stop(ServerLevel level, boolean completed) {
                if (mob.getActionState() == OvergrownShielderEntity.STATE_SIT)
                    mob.setActionState(OvergrownShielderEntity.STATE_NONE);
                if (completed && session != null) session.finish(level);
                session = null;
            }
        };
    }

    private void infectNearby(ServerLevel level) {
        double radius = OvergrownVegetationConfig.COMMON.invaderSporeInfectRadius.get();
        if (radius <= 0.0D) return;
        AABB box = mob.getBoundingBox().inflate(radius);
        for (LivingEntity entity : level.getEntitiesOfClass(LivingEntity.class, box)) {
            if (entity == mob || entity instanceof ParasitizedMob || entity instanceof Player
                    || MobGroup.of(entity.getType()) != null || !entity.isAlive()) continue;
            if (entity instanceof Player player) {
                SporeInfectionEffects.plantAttack(player);
            } else {
                entity.addEffect(new net.minecraft.world.effect.MobEffectInstance(
                        com.yayuy.overgrownvegetation.registry.ModMobEffects.CLINGING_SPORES, 100, 0));
            }
        }
    }
}