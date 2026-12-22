package com.yayuy.overgrownvegetation.block;

import com.mojang.serialization.MapCodec;
import com.yayuy.overgrownvegetation.defense.RepellentLamps;
import net.minecraft.core.BlockPos;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jetbrains.annotations.Nullable;

/** Legacy Hypergrowth repellent lamp. The removed battery item integration is intentionally not required. */
public class RepellentLampBlock extends BaseEntityBlock {
    public static final MapCodec<RepellentLampBlock> CODEC = simpleCodec(RepellentLampBlock::new);
    public static final BooleanProperty COVERED = BooleanProperty.create("covered");
    public static final BooleanProperty LIT = BlockStateProperties.LIT;
    private static final VoxelShape SHAPE = Block.box(4.0D, 0.0D, 4.0D, 12.0D, 12.0D, 12.0D);

    public RepellentLampBlock(Properties properties) {
        super(properties);
        registerDefaultState(stateDefinition.any().setValue(COVERED, false).setValue(LIT, true));
    }
    @Override protected MapCodec<? extends BaseEntityBlock> codec() { return CODEC; }
    @Override protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) { builder.add(COVERED, LIT); }
    @Override protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) { return SHAPE; }
    @Override protected RenderShape getRenderShape(BlockState state) { return RenderShape.MODEL; }
    @Nullable @Override public BlockEntity newBlockEntity(BlockPos pos, BlockState state) { return new RepellentLampBlockEntity(pos, state); }

    public static boolean isActive(BlockState state) {
        return state.hasProperty(COVERED) && !state.getValue(COVERED) && state.getValue(LIT);
    }

    public void setCovered(Level level, BlockPos pos, BlockState state, boolean covered) {
        if (state.getValue(COVERED) == covered) return;
        BlockState next = state.setValue(COVERED, covered);
        level.setBlock(pos, next, Block.UPDATE_ALL);
        if (covered) {
            RepellentLamps.unregister(level, pos);
            level.playSound(null, pos, SoundEvents.SPORE_BLOSSOM_PLACE, SoundSource.BLOCKS, 1.0F, 0.6F);
        } else {
            if (isActive(next)) RepellentLamps.register(level, pos);
            level.playSound(null, pos, SoundEvents.VINE_BREAK, SoundSource.BLOCKS, 1.0F, 1.0F);
        }
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (!state.getValue(COVERED)) return InteractionResult.PASS;
        if (!level.isClientSide) setCovered(level, pos, state, false);
        return InteractionResult.sidedSuccess(level.isClientSide);
    }

    @Override
    protected void onRemove(BlockState state, Level level, BlockPos pos, BlockState next, boolean movedByPiston) {
        if (!state.is(next.getBlock())) RepellentLamps.unregister(level, pos);
        super.onRemove(state, level, pos, next, movedByPiston);
    }
}
