package com.kingcast25.sfactory.block;

import com.kingcast25.sfactory.block.entity.PersonalPowerLinkBlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import org.jetbrains.annotations.Nullable;

/** Wire it to a pole, and it charges what the player who placed it carries, anywhere. */
public class PersonalPowerLinkBlock extends BaseEntityBlock {

    public PersonalPowerLinkBlock(BlockBehaviour.Properties props) { super(props); }

    @Override
    public RenderShape getRenderShape(BlockState state) { return RenderShape.MODEL; }

    @Override
    public @Nullable BlockEntity newBlockEntity(BlockPos pos, BlockState state) { return new PersonalPowerLinkBlockEntity(pos, state); }

    @Override
    public void setPlacedBy(Level level, BlockPos pos, BlockState state, @Nullable LivingEntity by, ItemStack stack) {
        if (!level.isClientSide() && by instanceof Player player && level.getBlockEntity(pos) instanceof PersonalPowerLinkBlockEntity link) link.setOwner(player.getUUID());
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (level.isClientSide() || !(level.getBlockEntity(pos) instanceof PersonalPowerLinkBlockEntity link)) return InteractionResult.SUCCESS;
        if (link.owner() == null) link.setOwner(player.getUUID()); // placed by something that is not a player
        String text = !player.getUUID().equals(link.owner()) ? "This charges the items of the player who placed it"
                : link.energyCap.getAmountAsInt() > 0 ? "Charges your items anywhere while this chunk is loaded"
                : "Needs power. Wire it to a powered pole";
        player.sendOverlayMessage(Component.literal(text));
        return InteractionResult.SUCCESS;
    }
}
