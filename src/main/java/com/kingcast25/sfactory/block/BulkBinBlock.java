package com.kingcast25.sfactory.block;

import com.kingcast25.sfactory.block.entity.BulkBinBlockEntity;
import com.kingcast25.sfactory.init.ModBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.util.Prediction;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.phys.BlockHitResult;
import org.jetbrains.annotations.Nullable;

/** One kind of item, a lot of it. Right-click puts in what is held, or with an empty hand all of that kind; a hit takes a stack, sneaking one. */
public class BulkBinBlock extends StorageContainerBlock {

    public BulkBinBlock(BlockBehaviour.Properties props) { super(props); }

    @Override
    protected InteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
        if (stack.isEmpty()) return InteractionResult.TRY_WITH_EMPTY_HAND;
        if (!(level.getBlockEntity(pos) instanceof BulkBinBlockEntity bin) || !bin.accepts(stack)) return InteractionResult.PASS; // blocks can be placed against it
        if (!level.isClientSide()) stack.shrink(bin.add(stack));
        return InteractionResult.SUCCESS;
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (level.isClientSide() || !(level.getBlockEntity(pos) instanceof BulkBinBlockEntity bin)) return InteractionResult.SUCCESS;
        Inventory inventory = player.getInventory();
        for (int slot = 0; slot < inventory.getContainerSize() && bin.count() > 0; slot++) {
            if (ItemStack.isSameItemSameComponents(inventory.getItem(slot), bin.item())) inventory.getItem(slot).shrink(bin.add(inventory.getItem(slot)));
        }
        player.sendOverlayMessage(describe(bin.item(), bin.count()));
        return InteractionResult.SUCCESS;
    }

    @Override
    protected void attack(BlockState state, Level level, BlockPos pos, Player player) {
        if (level.isClientSide() || !(level.getBlockEntity(pos) instanceof BulkBinBlockEntity bin) || bin.count() == 0) return;
        player.getInventory().placeItemBackInInventory(bin.take(player.isShiftKeyDown() ? 1 : bin.item().getMaxStackSize()), Prediction.SERVER_ONLY);
    }

    @Override
    protected int getAnalogOutputSignal(BlockState state, Level level, BlockPos pos, Direction side) {
        return level.getBlockEntity(pos) instanceof BulkBinBlockEntity bin && bin.count() > 0 ? 1 + (int) (14L * bin.count() / BulkBinBlockEntity.capacity(bin.item())) : 0;
    }

    /** For example "Cobblestone: 1200 of 8192". */
    public static Component describe(ItemStack item, int count) {
        return item.isEmpty() ? Component.literal("Empty, holds " + BulkBinBlockEntity.STACKS + " stacks of one item")
                : Component.empty().append(item.getHoverName()).append(": " + count + " of " + BulkBinBlockEntity.capacity(item));
    }

    @Override
    public @Nullable BlockEntity newBlockEntity(BlockPos pos, BlockState state) { return new BulkBinBlockEntity(pos, state); }

    @Override
    public @Nullable <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
        return level.isClientSide() ? null : createTickerHelper(type, ModBlockEntities.BULK_BIN.get(), BulkBinBlockEntity::serverTick);
    }
}
