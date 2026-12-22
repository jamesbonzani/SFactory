package com.kingcast25.sfactory.block;

import com.kingcast25.sfactory.block.entity.BeltMeterBlockEntity;
import com.kingcast25.sfactory.init.ModBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.util.Prediction;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.level.block.entity.BlockEntity;
import org.jetbrains.annotations.Nullable;
import net.minecraft.core.Direction;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

import java.util.List;
import java.util.Map;

/** A belt under a gate that shows on its sides how many items passed in the last minute. Placed like a belt wall, but a Mk.1 belt on its own. */
public class BeltMeterBlock extends BeltWallBlock {

    private static final Map<Direction, VoxelShape> SHAPES = Shapes.rotateHorizontal(Shapes.or(Block.box(4, 0, 0, 12, 5, 16),
            Block.box(0, 0, 4, 3, 14, 12), Block.box(13, 0, 4, 16, 14, 12), Block.box(3, 12, 4, 13, 14, 12)));

    public BeltMeterBlock(BlockBehaviour.Properties props) {
        super(props);
        registerDefaultState(defaultBlockState().setValue(MK, 1));
    }

    /** A Name Tag names it for displays. Clicked with a belt of another Mk., it takes that Mk. and gives back a belt of its old one. */
    @Override
    protected InteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
        if (level.getBlockEntity(pos) instanceof BeltMeterBlockEntity meter && meter.port().nameWith(stack, player) instanceof InteractionResult named) return named;
        if (!(stack.getItem() instanceof BlockItem item) || !(item.getBlock() instanceof ConveyorBlock belt) || belt instanceof BeltWallBlock
                || belt.tier(belt.defaultBlockState()).ordinal() + 1 == state.getValue(MK)) return super.useItemOn(stack, state, level, pos, player, hand, hit);
        if (!level.isClientSide()) {
            Block old = List.of(ModBlocks.CONVEYOR_MK1.get(), ModBlocks.CONVEYOR_MK2.get(), ModBlocks.CONVEYOR_MK3.get(), ModBlocks.CONVEYOR_MK4.get(), ModBlocks.CONVEYOR_MK5.get())
                    .get(state.getValue(MK) - 1);
            level.setBlockAndUpdate(pos, state.setValue(MK, belt.tier(belt.defaultBlockState()).ordinal() + 1));
            if (!player.hasInfiniteMaterials()) {
                stack.shrink(1);
                player.getInventory().placeItemBackInInventory(new ItemStack(old), Prediction.SERVER_ONLY);
            }
        }
        return InteractionResult.SUCCESS;
    }

    @Override
    public @Nullable BlockEntity newBlockEntity(BlockPos pos, BlockState state) { return new BeltMeterBlockEntity(pos, state); }

    @Override
    public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext ctx) { return SHAPES.get(state.getValue(FACING)); }
}
