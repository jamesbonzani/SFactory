package com.kingcast25.sfactory.item;

import com.kingcast25.sfactory.block.LinkBlock;
import com.kingcast25.sfactory.SFactory;
import com.kingcast25.sfactory.block.BeltJunctionBlock;
import com.kingcast25.sfactory.block.ConveyorBlock;
import com.kingcast25.sfactory.block.LiftBlock;
import com.kingcast25.sfactory.block.MinerBlock;
import com.kingcast25.sfactory.block.PackagerBlock;
import com.kingcast25.sfactory.block.XeniumMachineBlock;
import net.minecraft.core.Direction;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.block.Block;
import net.neoforged.neoforge.attachment.AttachmentType;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.NeoForgeRegistries;
import org.jetbrains.annotations.Nullable;

/**
 * Which way a building will face. It faces the player until they press the rotate key; from then on it keeps
 * the chosen direction, wherever they look, until they hold something else.
 */
public final class PlacementRotation {

    public static final DeferredRegister<AttachmentType<?>> ATTACHMENTS =
            DeferredRegister.create(NeoForgeRegistries.Keys.ATTACHMENT_TYPES, SFactory.MODID);

    /** 2D data value of the chosen direction, or -1 if none is chosen. */
    private static final DeferredHolder<AttachmentType<?>, AttachmentType<Integer>> CHOSEN = ATTACHMENTS.register(
            "placement_rotation", () -> AttachmentType.builder(() -> -1)
                    .sync((holder, to) -> holder == to, ByteBufCodecs.VAR_INT).build());

    public static @Nullable Direction chosen(Player player) {
        int value = player.getData(CHOSEN);
        return value < 0 ? null : Direction.from2DDataValue(value);
    }

    public static void choose(Player player, @Nullable Direction facing) {
        player.setData(CHOSEN, facing == null ? -1 : facing.get2DDataValue());
    }

    public static Direction facing(Player player) {
        Direction chosen = chosen(player);
        return chosen != null ? chosen : player.getDirection().getOpposite();
    }

    public static Direction facing(BlockPlaceContext ctx) {
        return ctx.getPlayer() != null ? facing(ctx.getPlayer()) : ctx.getHorizontalDirection().getOpposite();
    }

    /** Whether the rotate key does anything for this item. */
    public static boolean applies(ItemStack stack) {
        if (!(stack.getItem() instanceof BlockItem item)) return stack.getItem() instanceof BuildGunItem || BlueprintItem.saved(stack) != null;
        Block block = item.getBlock();
        return block instanceof ConveyorBlock || block instanceof BeltJunctionBlock || block instanceof MinerBlock || block instanceof PackagerBlock || block instanceof XeniumMachineBlock || block instanceof LinkBlock || block instanceof LiftBlock;
    }

    private PlacementRotation() {}
}
