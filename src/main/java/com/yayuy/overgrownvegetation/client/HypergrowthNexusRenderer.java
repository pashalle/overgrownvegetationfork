package com.yayuy.overgrownvegetation.client;

import com.yayuy.overgrownvegetation.entity.HypergrowthNexusEntity;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import software.bernie.geckolib.renderer.GeoEntityRenderer;

public class HypergrowthNexusRenderer extends GeoEntityRenderer<HypergrowthNexusEntity> {

    public HypergrowthNexusRenderer(EntityRendererProvider.Context context) {
        super(context, new HypergrowthNexusModel());
        this.shadowRadius = 2.0F;
    }
}
