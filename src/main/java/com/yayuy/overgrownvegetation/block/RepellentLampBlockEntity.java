package com.yayuy.overgrownvegetation.block;

import com.yayuy.overgrownvegetation.defense.RepellentLamps;
import com.yayuy.overgrownvegetation.registry.ModBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

/** Registers an active repellent lamp while its chunk is loaded. */
public class RepellentLampBlockEntity extends BlockEntity {
    public RepellentLampBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.REPELLENT_LAMP.get(), pos, state);
    }

    @Override public void onLoad() {
        super.onLoad();
        if (level != null && !level.isClientSide && RepellentLampBlock.isActive(getBlockState())) {
            RepellentLamps.register(level, worldPosition);
        }
    }
    @Override public void setRemoved() {
        super.setRemoved();
        if (level != null && !level.isClientSide) RepellentLamps.unregister(level, worldPosition);
    }
    @Override public void onChunkUnloaded() {
        super.onChunkUnloaded();
        if (level != null && !level.isClientSide) RepellentLamps.unregister(level, worldPosition);
    }
}
