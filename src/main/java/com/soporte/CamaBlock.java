package com.soporte;

import net.minecraft.core.*;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.*;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.state.*;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.phys.shapes.*;

/** Cama de dos bloques (decorativa) */
public class CamaBlock extends HorizontalDirectionalBlock {
    public static final BooleanProperty HEAD = BooleanProperty.create("head");

    public CamaBlock(Properties p) {
        super(p);
        registerDefaultState(stateDefinition.any().setValue(FACING, Direction.NORTH).setValue(HEAD, false));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> b) { b.add(FACING, HEAD); }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext c) {
        Direction d = c.getHorizontalDirection();
        if (!c.getLevel().getBlockState(c.getClickedPos().relative(d)).canBeReplaced(c)) return null;
        return defaultBlockState().setValue(FACING, d);
    }

    @Override
    public void setPlacedBy(Level l, BlockPos pos, BlockState s, LivingEntity e, ItemStack stack) {
        l.setBlockAndUpdate(pos.relative(s.getValue(FACING)), s.setValue(HEAD, true));
    }

    @Override
    public BlockState updateShape(BlockState s, Direction dir, BlockState vecino,
                                  LevelAccessor l, BlockPos pos, BlockPos otro) {
        Direction pareja = s.getValue(HEAD) ? s.getValue(FACING).getOpposite() : s.getValue(FACING);
        return dir == pareja && !vecino.is(this) ? Blocks.AIR.defaultBlockState() : s;
    }

    @Override
    public VoxelShape getCollisionShape(BlockState s, BlockGetter l, BlockPos pos, CollisionContext c) {
        return box(0, 3, 0, 16, 9, 16);
    }
}
