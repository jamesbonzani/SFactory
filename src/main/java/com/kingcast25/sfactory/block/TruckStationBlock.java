package com.kingcast25.sfactory.block;

import com.kingcast25.sfactory.block.entity.TruckStationBlockEntity;
import com.kingcast25.sfactory.init.ModBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.phys.BlockHitResult;
import org.jetbrains.annotations.Nullable;

/**
 * Loads trucks parked beside it from what belts bring, unloads them onto a belt at its front,
 * or fills their tanks with the fuel in it. Sneak and use it to switch.
 */
public class TruckStationBlock extends StorageContainerBlock {

    public static final BooleanProperty UNLOADING = BooleanProperty.create("unloading"), REFUELING = BooleanProperty.create("refueling"); // never both

    public TruckStationBlock(BlockBehaviour.Properties props) {
        super(props);
        registerDefaultState(defaultBlockState().setValue(UNLOADING, false).setValue(REFUELING, false));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        super.createBlockStateDefinition(builder);
        builder.add(UNLOADING, REFUELING);
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (!player.isSecondaryUseActive()) return super.useWithoutItem(state, level, pos, player, hit);
        if (!level.isClientSide()) {
            boolean unload = !state.getValue(UNLOADING) && !state.getValue(REFUELING), refuel = state.getValue(UNLOADING);
            BlockState switched = state.setValue(UNLOADING, unload).setValue(REFUELING, refuel);
            level.setBlockAndUpdate(pos, switched);
            player.sendOverlayMessage(Component.literal(unload ? "Unloads trucks" : refuel ? "Refuels trucks" : "Loads trucks"));
        }
        return InteractionResult.SUCCESS;
    }

    @Override
    public @Nullable BlockEntity newBlockEntity(BlockPos pos, BlockState state) { return new TruckStationBlockEntity(pos, state); }

    @Override
    public @Nullable <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
        return level.isClientSide() ? null : createTickerHelper(type, ModBlockEntities.TRUCK_STATION.get(), TruckStationBlockEntity::serverTick);
    }
}
