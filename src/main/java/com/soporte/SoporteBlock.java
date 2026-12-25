package com.soporte;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

public class SoporteBlock extends Block {
    /** true = es el bloque de arriba del todo y lleva piso */
    public static final BooleanProperty TOP = BooleanProperty.create("top");
    private static final VoxelShape PISO = Block.box(0, 14, 0, 16, 16, 16);

    public SoporteBlock(Properties properties) {
        super(properties);
        registerDefaultState(stateDefinition.any().setValue(TOP, true));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(TOP);
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext ctx) {
        boolean top = !ctx.getLevel().getBlockState(ctx.getClickedPos().above()).is(this);
        return defaultBlockState().setValue(TOP, top);
    }

    @Override
    public BlockState updateShape(BlockState state, Direction dir, BlockState neighbor,
                                  LevelAccessor level, BlockPos pos, BlockPos neighborPos) {
        return dir == Direction.UP ? state.setValue(TOP, !neighbor.is(this)) : state;
    }

    @Override
    public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext ctx) {
        return Shapes.block();
    }

    @Override
    public VoxelShape getCollisionShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext ctx) {
        // Se puede pisar arriba; agachado o desde adentro se atraviesa, como el andamio
        if (state.getValue(TOP) && ctx.isAbove(Shapes.block(), pos, true) && !ctx.isDescending()) {
            return PISO;
        }
        return Shapes.empty();
    }

    @Override
    public InteractionResult use(BlockState state, Level level, BlockPos pos, Player player,
                                 InteractionHand hand, BlockHitResult hit) {
        ItemStack stack = player.getItemInHand(hand);
        if (!stack.is(asItem()) || !player.mayBuild()) return InteractionResult.PASS;

        // Click con otro soporte en la mano: se coloca arriba de la columna
        BlockPos.MutableBlockPos p = pos.mutable();
        while (level.getBlockState(p).is(this)) p.move(Direction.UP);
        if (level.isOutsideBuildHeight(p) || !level.getBlockState(p).canBeReplaced()) {
            return InteractionResult.FAIL;
        }
        if (!level.isClientSide) {
            level.setBlockAndUpdate(p, defaultBlockState());
            level.playSound(null, p, SoundEvents.METAL_PLACE, SoundSource.BLOCKS, 1f, 1f);
            if (!player.getAbilities().instabuild) stack.shrink(1);
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }
}
