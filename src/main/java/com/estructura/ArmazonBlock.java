package com.estructura;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

/** Panel de 2 de ancho y 2 de alto para los pies o la cabecera */
public class ArmazonBlock extends HorizontalDirectionalBlock {
    public static final BooleanProperty RIGHT = BooleanProperty.create("right");
    public static final BooleanProperty UPPER = BooleanProperty.create("upper");

    public ArmazonBlock(Properties p) {
        super(p);
        registerDefaultState(stateDefinition.any().setValue(FACING, Direction.NORTH)
                .setValue(RIGHT, false).setValue(UPPER, false));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> b) {
        b.add(FACING, RIGHT, UPPER);
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext c) {
        Direction d = c.getHorizontalDirection();
        BlockPos p = c.getClickedPos();
        BlockPos lado = p.relative(d.getClockWise());
        for (BlockPos q : new BlockPos[]{p.above(), lado, lado.above()}) {
            if (c.getLevel().isOutsideBuildHeight(q) || !c.getLevel().getBlockState(q).canBeReplaced(c)) return null;
        }
        return defaultBlockState().setValue(FACING, d);
    }

    @Override
    public void setPlacedBy(Level l, BlockPos p, BlockState s, LivingEntity e, ItemStack stack) {
        BlockPos lado = p.relative(s.getValue(FACING).getClockWise());
        l.setBlockAndUpdate(p.above(), s.setValue(UPPER, true));
        l.setBlockAndUpdate(lado, s.setValue(RIGHT, true));
        l.setBlockAndUpdate(lado.above(), s.setValue(RIGHT, true).setValue(UPPER, true));
    }

    @Override
    public BlockState updateShape(BlockState s, Direction dir, BlockState vecino,
                                  LevelAccessor l, BlockPos pos, BlockPos otro) {
        Direction f = s.getValue(FACING);
        Direction ancho = s.getValue(RIGHT) ? f.getCounterClockWise() : f.getClockWise();
        Direction alto = s.getValue(UPPER) ? Direction.DOWN : Direction.UP;
        return (dir == ancho || dir == alto) && !vecino.is(this) ? Blocks.AIR.defaultBlockState() : s;
    }

    @Override
    public VoxelShape getShape(BlockState s, BlockGetter l, BlockPos pos, CollisionContext c) {
        return switch (s.getValue(FACING)) {
            case SOUTH -> box(0, 0, 0, 16, 16, 2);
            case WEST -> box(14, 0, 0, 16, 16, 16);
            case EAST -> box(0, 0, 0, 2, 16, 16);
            default -> box(0, 0, 14, 16, 16, 16);
        };
    }
}
