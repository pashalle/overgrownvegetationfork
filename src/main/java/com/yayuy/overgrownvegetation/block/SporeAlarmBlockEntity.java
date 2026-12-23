package com.yayuy.overgrownvegetation.block;

import com.yayuy.overgrownvegetation.defense.SporeAlarms;
import com.yayuy.overgrownvegetation.registry.ModBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

/** Registers a spore alarm for as long as its chunk remains loaded. */
public class SporeAlarmBlockEntity extends BlockEntity {
    public SporeAlarmBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.SPORE_ALARM.get(), pos, state);
    }
    @Override public void onLoad() {
        super.onLoad();
        if (level != null && !level.isClientSide) SporeAlarms.register(level, worldPosition);
    }
    @Override public void setRemoved() {
        super.setRemoved();
        if (level != null && !level.isClientSide) SporeAlarms.unregister(level, worldPosition);
    }
    @Override public void onChunkUnloaded() {
        super.onChunkUnloaded();
        if (level != null && !level.isClientSide) SporeAlarms.unregister(level, worldPosition);
    }
}
