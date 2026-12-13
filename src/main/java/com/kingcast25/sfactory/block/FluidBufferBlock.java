package com.kingcast25.sfactory.block;

import com.kingcast25.sfactory.init.ModItems;
import com.kingcast25.sfactory.block.entity.FluidBufferBlockEntity;
import com.kingcast25.sfactory.init.ModBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.transfer.ResourceHandlerUtil;
import net.neoforged.neoforge.transfer.fluid.FluidUtil;
import org.jetbrains.annotations.Nullable;

/** A tank that stores one fluid, also while it is carried around. */
public class FluidBufferBlock extends BaseEntityBlock {

    /** In buckets. */
    public final int capacity;

    public FluidBufferBlock(BlockBehaviour.Properties props, int capacity) {
        super(props);
        this.capacity = capacity;
    }

    @Override
    protected InteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player,
                                          InteractionHand hand, BlockHitResult hit) {
        if (FluidUtil.getFirstStackContained(stack).isEmpty() && !stack.is(Items.BUCKET) && !stack.is(ModItems.FLUID_CANISTER.get())) {
            return super.useItemOn(stack, state, level, pos, player, hand, hit);
        }
        if (!level.isClientSide()) FluidUtil.interactWithFluidHandler(player, hand, level, pos, hit.getDirection(), null);
        return InteractionResult.SUCCESS;
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (!player.getMainHandItem().isEmpty()) return InteractionResult.PASS;
        if (!level.isClientSide() && level.getBlockEntity(pos) instanceof FluidBufferBlockEntity buffer) {
            player.sendOverlayMessage(describe(buffer.contents(), capacity));
        }
        return InteractionResult.SUCCESS;
    }

    /** For example "Water: 120 of 400 buckets". */
    public static Component describe(FluidStack contents, int capacity) {
        return contents.isEmpty() ? Component.literal("Empty, holds " + capacity + " buckets")
                : Component.empty().append(contents.getHoverName()).append(": " + contents.getAmount() / 1000 + " of " + capacity + " buckets");
    }

    @Override
    protected boolean hasAnalogOutputSignal(BlockState state) { return true; }

    @Override
    protected int getAnalogOutputSignal(BlockState state, Level level, BlockPos pos, Direction side) {
        return level.getBlockEntity(pos) instanceof FluidBufferBlockEntity buffer ? ResourceHandlerUtil.getRedstoneSignalFromResourceHandler(buffer.tank) : 0;
    }

    @Override
    public RenderShape getRenderShape(BlockState state) { return RenderShape.MODEL; }

    @Override
    public @Nullable BlockEntity newBlockEntity(BlockPos pos, BlockState state) { return new FluidBufferBlockEntity(pos, state); }

    @Override
    public @Nullable <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
        return level.isClientSide() ? null : createTickerHelper(type, ModBlockEntities.FLUID_BUFFER.get(), FluidBufferBlockEntity::serverTick);
    }
}
