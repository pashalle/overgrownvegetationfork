package com.yayuy.overgrownvegetation.client;

import com.yayuy.overgrownvegetation.OvergrownVegetation;
import net.minecraft.resources.ResourceLocation;

/** Texture resolver for restored entities; the current fork has no variant-payload system. */
public final class MobVariantTextures {
    private MobVariantTextures() { }

    public static ResourceLocation of(Object entity, String baseName) {
        return OvergrownVegetation.id("textures/entity/" + baseName + ".png");
    }
}
