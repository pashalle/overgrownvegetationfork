package com.yayuy.overgrownvegetation.block;

import com.mojang.serialization.MapCodec;
import com.yayuy.overgrownvegetation.defense.RepellentLamps;
import com.yayuy.overgrownvegetation.ley.LeyBatteryHolder;
import com.yayuy.overgrownvegetation.registry.ModBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jetbrains.annotations.Nullable;

/**
 * Legacy Hypergrowth repellent lamp, powered by the current Ley Battery system.
 * An active, uncovered lamp repels eligible Hypergrowth mobs within its configured radius.
 */
public class RepellentLampBlock extends BaseEntityBlock {
    public static final MapCodec<RepellentLampBlock> CODEC = simpleCodec(RepellentLampBlock::new);
    public static final BooleanProperty COVERED = BooleanProperty.create("covered");
    public static final BooleanProperty LIT = BlockStateProperties.LIT;
    private static final VoxelShape SHAPE = Block.box(4.0D, 0.0D, 4.0D, 12.0D, 12.0D, 12.0D);

    public RepellentLampBlock(Properties properties) {
        super(properties);
        registerDefaultState(stateDefinition.any()
                .setValue(COVERED, false)
                .setValue(LIT, false)
                .setValue(LeyBatteryHolder.BATTERY, false));
    }

    @Override
    protected MapCodec<? extends BaseEntityBlock> codec() {
        return CODEC;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(COVERED, LIT, LeyBatteryHolder.BATTERY);
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPE;
    }

    @Override
    protected RenderShape getRenderShape(BlockState state) {
        return RenderShape.MODEL;
    }

    @Nullable
    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new RepellentLampBlockEntity(pos, state);
    }

    @Nullable
    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
        return level.isClientSide ? null
                : createTickerHelper(type, ModBlockEntities.REPELLENT_LAMP.get(), RepellentLampBlockEntity::serverTick);
    }

    public static boolean isActive(BlockState state) {
        return !state.getValue(COVERED) && state.getValue(LIT);
    }

    public void setCovered(Level level, BlockPos pos, BlockState state, boolean covered) {
        if (state.getValue(COVERED) == covered) {
            return;
        }
        boolean lit = !covered
                && level.getBlockEntity(pos) instanceof RepellentLampBlockEntity be
                && be.hasEnergy();
        BlockState next = state.setValue(COVERED, covered).setValue(LIT, lit);
        level.setBlock(pos, next, Block.UPDATE_ALL);
        syncRegistry(level, pos, next);
        level.playSound(null, pos,
                covered ? SoundEvents.SPORE_BLOSSOM_PLACE : SoundEvents.VINE_BREAK,
                SoundSource.BLOCKS, 1.0F, covered ? 0.6F : 1.0F);
    }

    static void syncRegistry(Level level, BlockPos pos, BlockState state) {
        if (level.isClientSide) {
            return;
        }
        if (isActive(state)) {
            RepellentLamps.register(level, pos);
        } else {
            RepellentLamps.unregister(level, pos);
        }
    }

    @Override
    protected ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player,
                                              InteractionHand hand, BlockHitResult hit) {
        if (level.getBlockEntity(pos) instanceof RepellentLampBlockEntity be
                && LeyBatteryHolder.insert(level, pos, state, player, stack, be)) {
            return ItemInteractionResult.sidedSuccess(level.isClientSide);
        }
        return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (!(level.getBlockEntity(pos) instanceof RepellentLampBlockEntity be)) {
            return InteractionResult.PASS;
        }
        if (player.isShiftKeyDown() && LeyBatteryHolder.takeOut(level, pos, state, player, be)) {
            return InteractionResult.sidedSuccess(level.isClientSide);
        }
        if (state.getValue(COVERED)) {
            if (!level.isClientSide) {
                setCovered(level, pos, state, false);
            }
            return InteractionResult.sidedSuccess(level.isClientSide);
        }
        if (!level.isClientSide) {
            player.displayClientMessage(be.info(), true);
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }

    @Override
    protected void onRemove(BlockState state, Level level, BlockPos pos, BlockState next, boolean movedByPiston) {
        if (!state.is(next.getBlock())) {
            RepellentLamps.unregister(level, pos);
            if (level.getBlockEntity(pos) instanceof RepellentLampBlockEntity be) {
                LeyBatteryHolder.drop(level, pos, be);
            }
        }
        super.onRemove(state, level, pos, next, movedByPiston);
    }
}
