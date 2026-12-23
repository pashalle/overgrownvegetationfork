package com.yayuy.overgrownvegetation.entity;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;

import java.util.function.BiPredicate;

/**
 * Ground-bound target acquisition shared by land predators and Hypergrowth invaders.
 * It applies the common land/water and relative-depth constraints before a subclass
 * adds its own prey or attackability rules.
 */
public class OvergrownLandTargetGoal extends OvergrownHunterTargetGoal {

    public OvergrownLandTargetGoal(Mob mob, BiPredicate<LivingEntity, LivingEntity> selector) {
        super(mob, (self, candidate) -> selector.test(self, candidate)
                && Predation.isLandTarget(self, candidate)
                && Predation.isWithinChaseDepth(self, candidate));
    }
}
