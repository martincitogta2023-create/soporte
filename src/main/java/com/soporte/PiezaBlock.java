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

/** Pieza que mira hacia donde mira el jugador (cruz y escalera) */
public class PiezaBlock extends HorizontalDirectionalBlock {
    private final boolean escalera;

    public PiezaBlock(Properties p, boolean escalera) {
        super(p);
        this.escalera = escalera;
        registerDefaultState(stateDefinition.any().setValue(FACING, Direction.NORTH));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> b) { b.add(FACING); }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext c) {
        return defaultBlockState().setValue(FACING, c.getHorizontalDirection());
    }

    @Override
    public VoxelShape getCollisionShape(BlockState s, BlockGetter l, BlockPos pos, CollisionContext c) {
        if (!escalera) return Shapes.empty();
        VoxelShape alto = switch (s.getValue(FACING)) {
            case SOUTH -> box(0, 8, 8, 16, 16, 16);
            case WEST -> box(0, 8, 0, 8, 16, 16);
            case EAST -> box(8, 8, 0, 16, 16, 16);
            default -> box(0, 8, 0, 16, 16, 8);
        };
        return Shapes.or(box(0, 0, 0, 16, 8, 16), alto);
    }
}
