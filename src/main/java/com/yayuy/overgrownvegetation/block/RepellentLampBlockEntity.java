package com.yayuy.overgrownvegetation.block;

import com.yayuy.overgrownvegetation.data.DesignData;
import com.yayuy.overgrownvegetation.defense.RepellentLamps;
import com.yayuy.overgrownvegetation.ley.LeyBatteryHolder;
import com.yayuy.overgrownvegetation.ley.LeyText;
import com.yayuy.overgrownvegetation.registry.ModBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.energy.IEnergyStorage;

/** Powered Hypergrowth defense lamp; battery charge is saved with the block entity. */
public class RepellentLampBlockEntity extends BlockEntity implements LeyBatteryHolder {
    private ItemStack battery = ItemStack.EMPTY;

    public RepellentLampBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.REPELLENT_LAMP.get(), pos, state);
    }

    public static void serverTick(Level level, BlockPos pos, BlockState state, RepellentLampBlockEntity be) {
        boolean covered = state.getValue(RepellentLampBlock.COVERED);
        if (!covered && be.hasEnergy()) {
            IEnergyStorage storage = be.batteryStorage();
            if (storage != null) {
                storage.extractEnergy(1, false);
            }
        }
        // A covered lamp pauses battery drain but is never considered an active repellent.
        boolean lit = !covered && be.hasEnergy();
        if (state.getValue(RepellentLampBlock.LIT) != lit) {
            BlockState next = state.setValue(RepellentLampBlock.LIT, lit);
            level.setBlock(pos, next, Block.UPDATE_ALL);
            RepellentLampBlock.syncRegistry(level, pos, next);
            be.setChanged();
        }
    }

    public boolean hasEnergy() {
        IEnergyStorage storage = batteryStorage();
        return storage != null && storage.getEnergyStored() > 0;
    }

    public Component info() {
        double charge = battery.isEmpty() ? 0.0D : LeyBatteryHolder.fraction(battery);
        double radius = DesignData.defense().lampRadius();
        return Component.translatable("message.overgrown_vegetation.repellent_lamp.info",
                LeyText.percent(charge), LeyText.one(radius), LeyText.fe(
                        battery.isEmpty() ? 0 : batteryStorage() == null ? 0 : batteryStorage().getEnergyStored()),
                LeyText.fe(battery.isEmpty() || batteryStorage() == null ? 0 : batteryStorage().getMaxEnergyStored()));
    }

    @Override
    public ItemStack battery() {
        return battery;
    }

    @Override
    public void setBatteryRaw(ItemStack stack) {
        battery = stack;
        setChanged();
        if (level != null && !level.isClientSide) {
            BlockState state = getBlockState();
            BlockState next = state.setValue(LeyBatteryHolder.BATTERY, !stack.isEmpty());
            level.setBlock(worldPosition, next, Block.UPDATE_ALL);
        }
    }

    @Override
    public void onLoad() {
        super.onLoad();
        if (level != null && !level.isClientSide && RepellentLampBlock.isActive(getBlockState())) {
            RepellentLamps.register(level, worldPosition);
        }
    }

    @Override
    public void setRemoved() {
        super.setRemoved();
        if (level != null && !level.isClientSide) {
            RepellentLamps.unregister(level, worldPosition);
        }
    }

    @Override
    public void onChunkUnloaded() {
        super.onChunkUnloaded();
        if (level != null && !level.isClientSide) {
            RepellentLamps.unregister(level, worldPosition);
        }
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        LeyBatteryHolder.save(tag, registries, battery);
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        battery = LeyBatteryHolder.load(tag, registries);
    }
}
