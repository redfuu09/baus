package com.redfu.baus;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.phys.BlockHitResult;

public class BauBlock extends Block implements EntityBlock {
    public static final EnumProperty<Direction> FACING = BlockStateProperties.HORIZONTAL_FACING;
    public static final BooleanProperty PAIRED = BooleanProperty.create("paired");
    public static final BooleanProperty LEFT = BooleanProperty.create("left");
    public static final BooleanProperty OPEN = BooleanProperty.create("open");
    public static final net.minecraft.world.level.block.state.properties.IntegerProperty OPEN_STAGE =
            net.minecraft.world.level.block.state.properties.IntegerProperty.create("open_stage", 0, 2);
    public final int tier;

    public BauBlock(int tier, Properties properties) {
        super(properties);
        this.tier = tier;
        registerDefaultState(stateDefinition.any().setValue(FACING, Direction.NORTH).setValue(PAIRED, false).setValue(LEFT, false).setValue(OPEN, false).setValue(OPEN_STAGE, 0));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING, PAIRED, LEFT, OPEN, OPEN_STAGE);
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        return defaultBlockState().setValue(FACING, context.getHorizontalDirection().getOpposite());
    }

    @Override
    protected void neighborChanged(BlockState state, Level level, BlockPos pos, Block neighbor,
                                   net.minecraft.world.level.redstone.Orientation orientation, boolean movedByPiston) {
        if (!level.isClientSide()) {
            boolean paired = false;
            boolean left = false;
            Direction facing = state.getValue(FACING);
            for (Direction dir : new Direction[]{facing.getClockWise(), facing.getCounterClockWise()}) {
                BlockState other = level.getBlockState(pos.relative(dir));
                if (other.getBlock() == this && other.getValue(FACING) == facing) {
                    paired = true;
                    left = dir == facing.getClockWise();
                    break;
                }
            }
            if (paired != state.getValue(PAIRED) || left != state.getValue(LEFT)) {
                level.setBlock(pos, state.setValue(PAIRED, paired).setValue(LEFT, left), 3);
            }
        }
    }

    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
        if (level.isClientSide()) {
            return (lvl, pos, st, be) -> ((BauBlockEntity) be).clientTick();
        }
        return (lvl, pos, st, be) -> ((BauBlockEntity) be).tick(lvl, pos, st);
    }

    @Override
    protected net.minecraft.world.level.block.RenderShape getRenderShape(BlockState state) {
        return net.minecraft.world.level.block.RenderShape.INVISIBLE;
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new BauBlockEntity(pos, state);
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos,
                                               Player player, BlockHitResult hit) {
        if (!level.isClientSide() && player instanceof ServerPlayer serverPlayer
                && level.getBlockEntity(pos) instanceof BauBlockEntity bau) {
            serverPlayer.openMenu(bau);
        }
        return InteractionResult.SUCCESS;
    }
}
