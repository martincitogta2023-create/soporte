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
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

/** Armazon de pies/cabecera: 2 de ancho por 2 de alto. FACING = borde donde va */
public class BarandaBlock extends HorizontalDirectionalBlock {
    public static final BooleanProperty RIGHT = BooleanProperty.create("right");
    public static final BooleanProperty UP = BooleanProperty.create("up");

    public BarandaBlock(Properties p) {
        super(p);
        registerDefaultState(stateDefinition.any().setValue(FACING, Direction.NORTH)
                .setValue(RIGHT, false).setValue(UP, false));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> b) {
        b.add(FACING, RIGHT, UP);
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext c) {
        Level l = c.getLevel();
        BlockPos p = c.getClickedPos();
        BlockState abajo = l.getBlockState(p.below());
        Direction borde = c.getHorizontalDirection().getOpposite();
        BlockPos otro = null;
        if (abajo.getBlock() instanceof CamaBlock && abajo.getValue(CamaBlock.PART) != 1) {
            // Se acomoda solo en el extremo de la cama
            Direction cama = abajo.getValue(FACING);
            borde = abajo.getValue(CamaBlock.PART) == 0 ? cama.getOpposite() : cama;
            otro = p.relative(abajo.getValue(CamaBlock.RIGHT) ? cama.getCounterClockWise() : cama.getClockWise());
        } else if (abajo.is(this)) {
            borde = abajo.getValue(FACING);
            otro = p.relative(abajo.getValue(RIGHT) ? borde.getCounterClockWise() : borde.getClockWise());
        }
        boolean derecha = otro != null && p.relative(borde.getCounterClockWise()).equals(otro);
        BlockPos origen = derecha ? otro : p;
        for (BlockPos q : new BlockPos[]{origen, origen.above(), origen.relative(borde.getClockWise()),
                origen.relative(borde.getClockWise()).above()}) {
            if (l.isOutsideBuildHeight(q) || !l.getBlockState(q).canBeReplaced(c)) return null;
        }
        return defaultBlockState().setValue(FACING, borde).setValue(RIGHT, derecha);
    }

    @Override
    public void setPlacedBy(Level l, BlockPos p, BlockState s, LivingEntity e, ItemStack stack) {
        Direction lado = s.getValue(FACING).getClockWise();
        BlockPos origen = s.getValue(RIGHT) ? p.relative(lado.getOpposite()) : p;
        for (int ancho = 0; ancho < 2; ancho++) {
            for (int alto = 0; alto < 2; alto++) {
                BlockPos q = origen.relative(lado, ancho).above(alto);
                if (!q.equals(p)) {
                    l.setBlockAndUpdate(q, s.setValue(RIGHT, ancho == 1).setValue(UP, alto == 1));
                }
            }
        }
    }

    @Override
    public BlockState updateShape(BlockState s, Direction dir, BlockState vecino,
                                  LevelAccessor l, BlockPos pos, BlockPos otro) {
        Direction lado = s.getValue(RIGHT) ? s.getValue(FACING).getCounterClockWise() : s.getValue(FACING).getClockWise();
        Direction vertical = s.getValue(UP) ? Direction.DOWN : Direction.UP;
        // Se rompe completa; si la pieza recien se esta colocando, todavia no se revisa
        return (dir == lado || dir == vertical) && !vecino.is(this) ? Blocks.AIR.defaultBlockState() : s;
    }

    @Override
    public VoxelShape getCollisionShape(BlockState s, BlockGetter l, BlockPos pos, CollisionContext c) {
        return switch (s.getValue(FACING)) {
            case SOUTH -> box(0, 0, 14, 16, 16, 16);
            case WEST -> box(0, 0, 0, 2, 16, 16);
            case EAST -> box(14, 0, 0, 16, 16, 16);
            default -> box(0, 0, 0, 16, 16, 2);
        };
    }
}
