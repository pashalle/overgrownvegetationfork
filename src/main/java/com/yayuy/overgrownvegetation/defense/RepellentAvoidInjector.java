package com.yayuy.overgrownvegetation.defense;

import com.yayuy.overgrownvegetation.OvergrownVegetation;
import com.yayuy.overgrownvegetation.entity.RepellentAvoidGoal;
import com.yayuy.overgrownvegetation.phase.MobGroup;
import com.yayuy.overgrownvegetation.registry.ModEntities;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.EntityJoinLevelEvent;

/**
 * Restores the historical lamp-avoidance goal to the legacy G1-G4 categories.
 * The numbering changed in the current project: old G2/G3 are now unnumbered
 * critter roles and old G4 is current G2.
 */
@EventBusSubscriber(modid = OvergrownVegetation.MODID, bus = EventBusSubscriber.Bus.GAME)
public final class RepellentAvoidInjector {

    private static final int PRIORITY = 0;
    private static final double SPEED = 1.15D;

    private RepellentAvoidInjector() {
    }

    @SubscribeEvent
    public static void onEntityJoinLevel(EntityJoinLevelEvent event) {
        if (event.getLevel().isClientSide() || !(event.getEntity() instanceof PathfinderMob mob)) {
            return;
        }
        if (!eligible(mob) || hasInjected(mob)) {
            return;
        }
        mob.goalSelector.addGoal(PRIORITY, new RepellentAvoidGoal(mob, SPEED));
    }

    private static boolean eligible(PathfinderMob mob) {
        if (!mob.getAttributes().hasAttribute(Attributes.MOVEMENT_SPEED)
                || mob.getAttributeValue(Attributes.MOVEMENT_SPEED) <= 0.0D) {
            return false;
        }
        // Velophyll attacks lamps and must never be forced to flee from them.
        if (mob.getType() == ModEntities.VELOPHYLL.get()) {
            return false;
        }
        MobGroup group = MobGroup.of(mob);
        return group == MobGroup.GROUP_1
                || group == MobGroup.CRITTER_PREY
                || group == MobGroup.CRITTER_HUNTER
                || group == MobGroup.GROUP_2;
    }

    public static boolean hasInjected(PathfinderMob mob) {
        return mob.goalSelector.getAvailableGoals().stream()
                .anyMatch(wrapped -> wrapped.getGoal() instanceof RepellentAvoidGoal);
    }
}
