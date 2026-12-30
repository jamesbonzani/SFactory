package com.kingcast25.sfactory.block;

import com.kingcast25.sfactory.block.entity.PowerPoleBlockEntity;
import com.kingcast25.sfactory.block.entity.TransformerBlockEntity;
import com.kingcast25.sfactory.init.ModBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jetbrains.annotations.Nullable;

/** Joins a line of Transmission Towers of its kind (MV or HV) to ordinary poles and machines: one wire from a tower, the rest to those. */
public class TransformerBlock extends BaseEntityBlock {

    private static final VoxelShape SHAPE = box(1, 0, 1, 15, 14, 15);

    public final int maxWires, capacity;
    /** As in {@link PowerPoleBlock#towerRange}. */
    public final int towerRange;

    public TransformerBlock(BlockBehaviour.Properties props, int maxWires, int capacity, int towerRange) {
        super(props);
        this.maxWires = maxWires;
        this.capacity = capacity;
        this.towerRange = towerRange;
    }

    @Override
    public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext ctx) { return SHAPE; }

    @Override
    public RenderShape getRenderShape(BlockState state) { return RenderShape.MODEL; }

    @Override
    public @Nullable BlockEntity newBlockEntity(BlockPos pos, BlockState state) { return new TransformerBlockEntity(pos, state); }

    @Override
    public @Nullable <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
        return level.isClientSide() ? null : createTickerHelper(type, ModBlockEntities.TRANSFORMER.get(), PowerPoleBlockEntity::serverTick);
    }

    /** Like a power pole. */
    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (!player.getMainHandItem().isEmpty()) return InteractionResult.PASS;
        if (player instanceof ServerPlayer server && level.getBlockEntity(pos) instanceof PowerPoleBlockEntity pole) pole.sendOverview(server, true);
        return InteractionResult.SUCCESS;
    }
}
