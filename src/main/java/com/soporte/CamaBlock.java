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
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

/** Cama doble: 2 bloques de ancho por 2 de largo */
public class CamaBlock extends HorizontalDirectionalBlock {
    public static final BooleanProperty HEAD = BooleanProperty.create("head");
    public static final BooleanProperty RIGHT = BooleanProperty.create("right");

    public CamaBlock(Properties p) {
        super(p);
        registerDefaultState(stateDefinition.any().setValue(FACING, Direction.NORTH)
                .setValue(HEAD, false).setValue(RIGHT, false));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> b) {
        b.add(FACING, HEAD, RIGHT);
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext c) {
        Direction d = c.getHorizontalDirection();
        BlockPos p = c.getClickedPos();
        for (BlockPos o : new BlockPos[]{p.relative(d), p.relative(d.getClockWise()),
                p.relative(d).relative(d.getClockWise())}) {
            if (!c.getLevel().getBlockState(o).canBeReplaced(c)) return null;
        }
        return defaultBlockState().setValue(FACING, d);
    }

    @Override
    public void setPlacedBy(Level l, BlockPos p, BlockState s, LivingEntity e, ItemStack stack) {
        Direction d = s.getValue(FACING);
        l.setBlockAndUpdate(p.relative(d), s.setValue(HEAD, true));
        l.setBlockAndUpdate(p.relative(d.getClockWise()), s.setValue(RIGHT, true));
        l.setBlockAndUpdate(p.relative(d).relative(d.getClockWise()), s.setValue(HEAD, true).setValue(RIGHT, true));
    }

    @Override
    public BlockState updateShape(BlockState s, Direction dir, BlockState vecino,
                                  LevelAccessor l, BlockPos pos, BlockPos otro) {
        Direction f = s.getValue(FACING);
        Direction largo = s.getValue(HEAD) ? f.getOpposite() : f;
        Direction ancho = s.getValue(RIGHT) ? f.getCounterClockWise() : f.getClockWise();
        return (dir == largo || dir == ancho) && !vecino.is(this) ? Blocks.AIR.defaultBlockState() : s;
    }

    @Override
    public InteractionResult use(BlockState s, Level level, BlockPos pos, Player player,
                                 InteractionHand hand, BlockHitResult hit) {
        if (level.isClientSide) return InteractionResult.SUCCESS;
        if (!BedBlock.canSetSpawn(level)) return InteractionResult.FAIL;
        BlockPos cabeza = s.getValue(HEAD) ? pos : pos.relative(s.getValue(FACING));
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
}
