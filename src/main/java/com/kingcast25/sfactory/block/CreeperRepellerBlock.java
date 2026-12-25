package com.kingcast25.sfactory.block;

import java.util.List;
import com.kingcast25.sfactory.network.MarkPayload;
import net.neoforged.neoforge.network.PacketDistributor;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.core.Vec3i;
import com.kingcast25.sfactory.block.entity.CreeperRepellerBlockEntity;
import com.kingcast25.sfactory.block.entity.Running;
import com.kingcast25.sfactory.init.ModBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.phys.BlockHitResult;
import org.jetbrains.annotations.Nullable;

/** Keeps creepers away from a factory while it has power, see {@link CreeperRepellerBlockEntity}. */
public class CreeperRepellerBlock extends BaseEntityBlock {

    public CreeperRepellerBlock(BlockBehaviour.Properties props) {
        super(props);
        registerDefaultState(defaultBlockState().setValue(Running.LIT, false));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) { builder.add(Running.LIT); }

    @Override
    public RenderShape getRenderShape(BlockState state) { return RenderShape.MODEL; }

    @Override
    public @Nullable BlockEntity newBlockEntity(BlockPos pos, BlockState state) { return new CreeperRepellerBlockEntity(pos, state); }

    @Override
    public @Nullable <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
        return level.isClientSide() ? RunningEffects.ticker(state) : createTickerHelper(type, ModBlockEntities.CREEPER_REPELLER.get(), CreeperRepellerBlockEntity::serverTick);
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (!level.isClientSide() && level.getBlockEntity(pos) instanceof CreeperRepellerBlockEntity repeller) {
            player.sendOverlayMessage(repeller.describe());
            Vec3i range = new Vec3i(CreeperRepellerBlockEntity.RANGE, CreeperRepellerBlockEntity.RANGE, CreeperRepellerBlockEntity.RANGE);
            PacketDistributor.sendToPlayer((ServerPlayer) player, new MarkPayload(List.of(pos.subtract(range), pos.offset(range)), true));
        }
        return InteractionResult.SUCCESS;
    }
}
