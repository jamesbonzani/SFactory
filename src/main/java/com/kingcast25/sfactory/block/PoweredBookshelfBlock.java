package com.kingcast25.sfactory.block;

import com.kingcast25.sfactory.block.entity.PoweredBookshelfBlockEntity;
import com.kingcast25.sfactory.block.entity.Running;
import com.kingcast25.sfactory.init.ModBlockEntities;
import com.kingcast25.sfactory.init.ModItems;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Prediction;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.phys.BlockHitResult;
import org.jetbrains.annotations.Nullable;

/** With power it helps an enchanting table as much as many bookshelves, and more with Power Shards in it. */
public class PoweredBookshelfBlock extends BaseEntityBlock {

    public static final int MOST = 2;
    /** Power Shards in it. */
    public static final IntegerProperty SHARDS = IntegerProperty.create("shards", 0, MOST);
    /** As many bookshelves as it counts for, and as each shard adds. */
    public static final int WORTH = 5;

    public PoweredBookshelfBlock(BlockBehaviour.Properties props) {
        super(props);
        registerDefaultState(defaultBlockState().setValue(Running.LIT, false).setValue(SHARDS, 0));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) { builder.add(Running.LIT, SHARDS); }

    @Override
    public float getEnchantPowerBonus(BlockState state, BlockGetter level, BlockPos pos) { return state.getValue(Running.LIT) ? worth(state) : 0; }

    private static int worth(BlockState state) { return WORTH * (1 + state.getValue(SHARDS)); }

    @Override
    public RenderShape getRenderShape(BlockState state) { return RenderShape.MODEL; }

    @Override
    public @Nullable BlockEntity newBlockEntity(BlockPos pos, BlockState state) { return new PoweredBookshelfBlockEntity(pos, state); }

    @Override
    public @Nullable <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
        return level.isClientSide() ? RunningEffects.ticker(state) : createTickerHelper(type, ModBlockEntities.POWERED_BOOKSHELF.get(), PoweredBookshelfBlockEntity::serverTick);
    }

    @Override
    protected InteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
        if (!stack.is(ModItems.POWER_SHARD.get()) || state.getValue(SHARDS) == MOST) return super.useItemOn(stack, state, level, pos, player, hand, hit);
        if (!level.isClientSide()) {
            stack.consume(1, player);
            change(state.cycle(SHARDS), level, pos, player);
        }
        return InteractionResult.SUCCESS;
    }

    /** Sneaking takes a shard out. */
    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (level.isClientSide()) return InteractionResult.SUCCESS;
        if (player.isSecondaryUseActive() && state.getValue(SHARDS) > 0) {
            player.getInventory().placeItemBackInInventory(new ItemStack(ModItems.POWER_SHARD.get()), Prediction.SERVER_ONLY);
            change(state.setValue(SHARDS, state.getValue(SHARDS) - 1), level, pos, player);
        } else {
            tell(state, player);
        }
        return InteractionResult.SUCCESS;
    }

    private static void change(BlockState state, Level level, BlockPos pos, Player player) {
        level.setBlockAndUpdate(pos, state);
        level.playSound(null, pos, SoundEvents.AMETHYST_BLOCK_PLACE, SoundSource.BLOCKS, 1, 1);
        tell(state, player);
    }

    private static void tell(BlockState state, Player player) {
        player.sendOverlayMessage(Component.literal((state.getValue(Running.LIT) ? "Counts as " : "With power it counts as ") + worth(state) + " bookshelves, with "
                + state.getValue(SHARDS) + " of " + MOST + " Power Shards"));
    }
}
