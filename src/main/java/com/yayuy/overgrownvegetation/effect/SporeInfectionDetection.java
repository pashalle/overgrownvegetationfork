package com.yayuy.overgrownvegetation.effect;

import com.yayuy.overgrownvegetation.data.DesignData;
import com.yayuy.overgrownvegetation.data.EffectTable;
import com.yayuy.overgrownvegetation.registry.ModMobEffects;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;

/** Detection bonuses for the current ten-stage, player-only spore infection. */
public final class SporeInfectionDetection {

    public static double bonusFor(LivingEntity entity) {
        MobEffectInstance infection = entity.getEffect(ModMobEffects.SPORE_INFECTION);
        if (!(entity instanceof Player) || infection == null) {
            return 0.0D;
        }
        return SporeInfectionMobEffect.playerStage(infection.getAmplifier()).detectionRangeBonus();
    }

    public static double bonusFor(LivingEntity seeker, LivingEntity candidate) {
        return bonusFor(candidate);
    }

    public static double maxBonus() {
        return DesignData.effects().playerInfection().stages().stream()
                .mapToDouble(EffectTable.StageSpec::detectionRangeBonus).max().orElse(0.0D);
    }

    public static boolean bonusesNonNegative() {
        return DesignData.effects().playerInfection().stages().stream()
                .allMatch(stage -> stage.detectionRangeBonus() >= 0.0D);
    }

    public static double searchBonus(LivingEntity seeker) {
        return maxBonus();
    }

    /** The current infection stage schema has no foliage-reveal flag. */
    public static boolean isRevealedInFoliage(LivingEntity entity) {
        return false;
    }

    private SporeInfectionDetection() {
    }
}
