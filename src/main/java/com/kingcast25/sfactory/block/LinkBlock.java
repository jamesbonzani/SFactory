package com.kingcast25.sfactory.block;

import com.kingcast25.sfactory.block.entity.LinkEnd;
import com.kingcast25.sfactory.item.PlacementRotation;
import com.kingcast25.sfactory.world.Links;
import java.util.function.BiFunction;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.GlobalPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.Items;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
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
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.phys.BlockHitResult;
import org.jetbrains.annotations.Nullable;

/** One end of a link: things go in at its back, and out at the front of the other end. Click it to see where that is. */
public class LinkBlock extends BaseEntityBlock {

    public static final EnumProperty<Direction> FACING = BlockStateProperties.HORIZONTAL_FACING;

    private final BiFunction<BlockPos, BlockState, BlockEntity> factory;

    public LinkBlock(BlockBehaviour.Properties props, BiFunction<BlockPos, BlockState, BlockEntity> factory) {
        super(props);
        this.factory = factory;
        registerDefaultState(defaultBlockState().setValue(FACING, Direction.NORTH));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) { builder.add(FACING); }

    @Override
    public @Nullable BlockState getStateForPlacement(BlockPlaceContext ctx) { return defaultBlockState().setValue(FACING, PlacementRotation.facing(ctx)); }

    @Override
    public RenderShape getRenderShape(BlockState state) { return RenderShape.MODEL; }

    @Override
    public @Nullable BlockEntity newBlockEntity(BlockPos pos, BlockState state) { return factory.apply(pos, state); }

    @Override
    public @Nullable <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
        return level.isClientSide() ? null : (l, pos, s, be) -> ((LinkEnd) be).tick();
    }

    @Override
    public void setPlacedBy(Level level, BlockPos pos, BlockState state, @Nullable LivingEntity by, ItemStack stack) {
        if (!(level instanceof ServerLevel server) || by == null) return;
        Links.place(server, pos, this, by.getUUID());
        if (stack.has(DataComponents.CUSTOM_NAME)) Links.setName(server, pos, stack.getHoverName().getString());
        if (by instanceof Player player) player.sendOverlayMessage(describe(server, pos));
    }

    /** A Name Tag names it, without being used up. */
    @Override
    protected InteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
        if (!stack.is(Items.NAME_TAG) || !stack.has(DataComponents.CUSTOM_NAME)) return super.useItemOn(stack, state, level, pos, player, hand, hit);
        if (level instanceof ServerLevel server && Links.isKnown(server, pos)) {
            Links.setName(server, pos, stack.getHoverName().getString());
            player.sendOverlayMessage(Component.literal("Named " + stack.getHoverName().getString()));
        }
        return InteractionResult.SUCCESS;
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (!(level instanceof ServerLevel server)) return InteractionResult.SUCCESS;
        if (!Links.isKnown(server, pos)) Links.place(server, pos, this, player.getUUID()); // placed by something that isn't a player
        player.sendOverlayMessage(describe(server, pos));
        return InteractionResult.SUCCESS;
    }

    public static Component describe(ServerLevel level, BlockPos pos) {
        GlobalPos other = Links.partner(level, pos);
        if (other == null) return Component.literal("Place another ").append(level.getBlockState(pos).getBlock().getName()).append(" to link it to this one");
        String problem = level.getBlockEntity(pos) instanceof LinkEnd end ? end.problem() : null;
        return Component.literal("Linked to " + Links.describe(other, level) + (problem == null ? "" : ", " + problem));
    }
}
