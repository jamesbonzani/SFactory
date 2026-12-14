package com.kingcast25.sfactory.item;

import com.kingcast25.sfactory.init.ModBuilding;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;

/** Clicking a painted building block with a dye gives it that colour. The dye isn't used up, or a hall would take hundreds. Sneak to click as usual. */
public final class Painting {

    public static void onClickBlock(PlayerInteractEvent.RightClickBlock event) {
        if (!tryPaint(event.getEntity(), event.getItemStack(), event.getLevel(), event.getPos())) return;
        event.setCancellationResult(InteractionResult.SUCCESS);
        event.setCanceled(true);
    }

    public static boolean tryPaint(Player player, ItemStack stack, Level level, BlockPos pos) {
        DyeColor colour = stack.get(DataComponents.DYE);
        if (colour == null || player.isShiftKeyDown() || !player.mayBuild()) return false;
        Block old = level.getBlockState(pos).getBlock(), painted = ModBuilding.painted(old, colour);
        if (painted == null || painted == old) return false;
        if (!(level instanceof ServerLevel server)) return true;
        if (!player.mayInteract(server, pos)) return false;
        MarkUpgrade.swap(level, pos, painted);
        level.playSound(null, pos, SoundEvents.DYE_USE, SoundSource.BLOCKS, 1, 1);
        return true;
    }

    private Painting() {}
}
