package com.soporte;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

/** Cama doble: 2 de ancho por 3 de largo (la fila de arriba es la cama horizontal) */
public class CamaBlock extends HorizontalDirectionalBlock {
    public static final IntegerProperty PART = IntegerProperty.create("part", 0, 2);
    public static final BooleanProperty RIGHT = BooleanProperty.create("right");

    public CamaBlock(Properties p) {
        super(p);
        registerDefaultState(stateDefinition.any().setValue(FACING, Direction.NORTH)
                .setValue(PART, 0).setValue(RIGHT, false));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> b) {
        b.add(FACING, PART, RIGHT);
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext c) {
        Direction d = c.getHorizontalDirection();
        BlockPos p = c.getClickedPos();
        for (int i = 0; i < 3; i++) {
            BlockPos fila = p.relative(d, i);
            if (!c.getLevel().getBlockState(fila).canBeReplaced(c)
                    || !c.getLevel().getBlockState(fila.relative(d.getClockWise())).canBeReplaced(c)) return null;
        }
        return defaultBlockState().setValue(FACING, d);
    }

    @Override
    public void setPlacedBy(Level l, BlockPos p, BlockState s, LivingEntity e, ItemStack stack) {
        Direction d = s.getValue(FACING);
        for (int i = 0; i < 3; i++) {
            if (i > 0) l.setBlockAndUpdate(p.relative(d, i), s.setValue(PART, i));
            l.setBlockAndUpdate(p.relative(d, i).relative(d.getClockWise()), s.setValue(PART, i).setValue(RIGHT, true));
        }
    }

    @Override
    public BlockState updateShape(BlockState s, Direction dir, BlockState vecino,
                                  LevelAccessor l, BlockPos pos, BlockPos otro) {
        Direction f = s.getValue(FACING);
        int parte = s.getValue(PART);
        boolean falta = !vecino.is(this);
        boolean largo = (dir == f && parte < 2) || (dir == f.getOpposite() && parte > 0);
        Direction ancho = s.getValue(RIGHT) ? f.getCounterClockWise() : f.getClockWise();
        return (largo || dir == ancho) && falta ? Blocks.AIR.defaultBlockState() : s;
    }

    @Override
    public InteractionResult use(BlockState s, Level level, BlockPos pos, Player player,
                                 InteractionHand hand, BlockHitResult hit) {
        // Con un bloque en la mano se construye encima en vez de dormir
        if (player.getItemInHand(hand).getItem() instanceof net.minecraft.world.item.BlockItem) return InteractionResult.PASS;
        if (level.isClientSide) return InteractionResult.SUCCESS;
        if (!BedBlock.canSetSpawn(level)) return InteractionResult.FAIL;
        BlockPos cabeza = pos.relative(s.getValue(FACING), 2 - s.getValue(PART));
        player.startSleepInBed(cabeza).ifLeft(problema -> {
            if (problema.getMessage() != null) player.displayClientMessage(problema.getMessage(), true);
        });
        return InteractionResult.SUCCESS;
    }

    @Override
    public boolean isBed(BlockState s, BlockGetter level, BlockPos pos, Entity player) { return true; }

    @Override
    public Direction getBedDirection(BlockState s, LevelReader level, BlockPos pos) { return s.getValue(FACING); }

    @Override
    public void setBedOccupied(BlockState s, Level level, BlockPos pos, LivingEntity quien, boolean ocupada) { }

    @Override
    public VoxelShape getCollisionShape(BlockState s, BlockGetter l, BlockPos pos, CollisionContext c) {
        return box(0, 3, 0, 16, 9, 16);
    }

    @Override
    public void fallOn(Level level, BlockState s, BlockPos pos, Entity e, float altura) {
        super.fallOn(level, s, pos, e, altura * 0.5F);
    }

    @Override
    public void updateEntityAfterFallOn(BlockGetter level, Entity e) {
        Vec3 v = e.getDeltaMovement();
        if (e.isSuppressingBounce() || v.y >= 0) {
            super.updateEntityAfterFallOn(level, e);
        } else {
            double fuerza = e instanceof LivingEntity ? 1.0 : 0.8;
            e.setDeltaMovement(v.x, -v.y * 0.66 * fuerza, v.z);
        }
    }
}
