package com.kingcast25.sfactory.item;

import com.kingcast25.sfactory.block.entity.BeltBlockEntity;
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
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import org.jetbrains.annotations.Nullable;

import java.util.List;

/** Clicking a painted building block, or a belt or lift for its whole line, with a dye gives it that colour. A wet sponge takes it off belts. The dye isn't used up, or a hall would take hundreds. Sneak to click as usual. */
public final class Painting {

    public static void onClickBlock(PlayerInteractEvent.RightClickBlock event) {
        if (!tryPaint(event.getEntity(), event.getItemStack(), event.getLevel(), event.getPos())) return;
        event.setCancellationResult(InteractionResult.SUCCESS);
        event.setCanceled(true);
    }

    public static boolean tryPaint(Player player, ItemStack stack, Level level, BlockPos pos) {
        DyeColor colour = stack.get(DataComponents.DYE);
        boolean clean = stack.is(Items.WET_SPONGE);
        if (colour == null && !clean || player.isShiftKeyDown() || !player.mayBuild()) return false;
        Block old = level.getBlockState(pos).getBlock(), painted = clean ? null : ModBuilding.painted(old, colour);
        if (painted == null && level.getBlockEntity(pos) instanceof BeltBlockEntity belt) return paintLine(player, colour, level, belt);
        if (painted == null || painted == old) return false;
        if (!(level instanceof ServerLevel server)) return true;
        if (!player.mayInteract(server, pos)) return false;
        MarkUpgrade.swap(level, pos, painted);
        level.playSound(null, pos, SoundEvents.DYE_USE, SoundSource.BLOCKS, 1, 1);
        return true;
    }

    private static boolean paintLine(Player player, @Nullable DyeColor colour, Level level, BeltBlockEntity clicked) {
        List<BeltBlockEntity> belts = clicked.line().stream().map(level::getBlockEntity).filter(BeltBlockEntity.class::isInstance).map(BeltBlockEntity.class::cast)
                .filter(belt -> belt.colour() != colour).toList();
        if (belts.isEmpty()) return false;
        if (!(level instanceof ServerLevel server)) return true;
        if (!player.mayInteract(server, clicked.getBlockPos())) return false;
        for (BeltBlockEntity belt : belts) if (player.mayInteract(server, belt.getBlockPos())) belt.setColour(colour);
        level.playSound(null, clicked.getBlockPos(), colour == null ? SoundEvents.SPONGE_ABSORB : SoundEvents.DYE_USE, SoundSource.BLOCKS, 1, 1);
        return true;
    }

    private Painting() {}
}
