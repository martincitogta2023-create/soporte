package com.soporte;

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
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

/** Armazon de 2 de ancho. Alto 2 bloques, o 2 y medio en la version alta */
public class ArmazonBlock extends HorizontalDirectionalBlock {
    public static final BooleanProperty RIGHT = BooleanProperty.create("right");
    public static final IntegerProperty LEVEL = IntegerProperty.create("level", 0, 2);
    private final boolean alto;

    public ArmazonBlock(Properties p, boolean alto) {
        super(p);
        this.alto = alto;
        registerDefaultState(stateDefinition.any().setValue(FACING, Direction.NORTH)
                .setValue(RIGHT, false).setValue(LEVEL, 0));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> b) {
        b.add(FACING, RIGHT, LEVEL);
    }

    private int niveles() { return alto ? 3 : 2; }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext c) {
        Direction d = c.getHorizontalDirection();
        for (int n = 0; n < niveles(); n++) {
            BlockPos p = c.getClickedPos().above(n);
            for (BlockPos q : new BlockPos[]{p, p.relative(d.getClockWise())}) {
                if (c.getLevel().isOutsideBuildHeight(q) || !c.getLevel().getBlockState(q).canBeReplaced(c)) return null;
            }
        }
        return defaultBlockState().setValue(FACING, d);
    }

    @Override
    public void setPlacedBy(Level l, BlockPos pos, BlockState s, LivingEntity e, ItemStack stack) {
        Direction lado = s.getValue(FACING).getClockWise();
        for (int n = 0; n < niveles(); n++) {
            if (n > 0) l.setBlockAndUpdate(pos.above(n), s.setValue(LEVEL, n));
            l.setBlockAndUpdate(pos.above(n).relative(lado), s.setValue(LEVEL, n).setValue(RIGHT, true));
        }
    }

    @Override
    public BlockState updateShape(BlockState s, Direction dir, BlockState vecino,
                                  LevelAccessor l, BlockPos pos, BlockPos otro) {
        Direction f = s.getValue(FACING);
        Direction ancho = s.getValue(RIGHT) ? f.getCounterClockWise() : f.getClockWise();
        int n = s.getValue(LEVEL);
        boolean unido = dir == ancho || (dir == Direction.UP && n < niveles() - 1) || (dir == Direction.DOWN && n > 0);
        return unido && !vecino.is(this) ? Blocks.AIR.defaultBlockState() : s;
    }

    @Override
    public VoxelShape getShape(BlockState s, BlockGetter l, BlockPos pos, CollisionContext c) {
        int h = s.getValue(LEVEL) == 2 ? 8 : 16;
        return switch (s.getValue(FACING)) {
            case SOUTH -> box(0, 0, 0, 16, h, 3);
            case WEST -> box(13, 0, 0, 16, h, 16);
            case EAST -> box(0, 0, 0, 3, h, 16);
            default -> box(0, 0, 13, 16, h, 16);
        };
    }
}
