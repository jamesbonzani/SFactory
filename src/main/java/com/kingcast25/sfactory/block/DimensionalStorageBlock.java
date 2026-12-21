package com.kingcast25.sfactory.block;

import com.kingcast25.sfactory.block.entity.DimensionalStorageBlockEntity;
import com.kingcast25.sfactory.init.ModBlockEntities;
import com.kingcast25.sfactory.screen.StorageMenu;
import com.kingcast25.sfactory.world.DimensionalStorage;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import org.jetbrains.annotations.Nullable;

/** A Dimensional Input: takes items from belts into the storage of whoever placed it. Click it to look into yours. */
public class DimensionalStorageBlock extends BaseEntityBlock {

    /** How many items a minute it sends, and the power it takes while it does. */
    public final int perMinute, power;

    public DimensionalStorageBlock(BlockBehaviour.Properties props, int perMinute, int power) {
        super(props);
        this.perMinute = perMinute;
        this.power = power;
    }

    @Override
    public RenderShape getRenderShape(BlockState state) { return RenderShape.MODEL; }

    @Override
    public @Nullable BlockEntity newBlockEntity(BlockPos pos, BlockState state) { return new DimensionalStorageBlockEntity(pos, state); }

    @Override
    public @Nullable <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
        return level.isClientSide() ? null : createTickerHelper(type, ModBlockEntities.DIMENSIONAL_STORAGE.get(), DimensionalStorageBlockEntity::serverTick);
    }

    @Override
    public void setPlacedBy(Level level, BlockPos pos, BlockState state, @Nullable LivingEntity by, ItemStack stack) {
        if (by instanceof ServerPlayer player && level.getBlockEntity(pos) instanceof DimensionalStorageBlockEntity storage) storage.setOwner(player);
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (!(player instanceof ServerPlayer server) || !(level.getBlockEntity(pos) instanceof DimensionalStorageBlockEntity storage)) return InteractionResult.SUCCESS;
        if (storage.owner() == null) storage.setOwner(server); // placed by something that isn't a player
        if (storage.store() == DimensionalStorage.of(server)) {
            if (player.isShiftKeyDown()) {
                storage.clearKind();
                player.sendOverlayMessage(Component.literal(storage.kind().isEmpty() ? "It takes the next kind of item that comes in"
                        : "It sends what waits in it first"));
                return InteractionResult.SUCCESS;
            }
            String problem = storage.problem();
            player.sendOverlayMessage(problem != null ? Component.literal(problem) : storage.kind().isEmpty()
                    ? Component.literal("It takes the first kind of item that comes in")
                    : Component.literal("Takes only ").append(storage.kind().getHoverName()).append(". Sneak and click to change it"));
            StorageMenu.open(player, Component.literal("Dimensional Storage"), pos);
        } else {
            player.sendOverlayMessage(Component.literal("This belongs to someone else. Players on the same team share their storage"));
        }
        return InteractionResult.SUCCESS;
    }
}
