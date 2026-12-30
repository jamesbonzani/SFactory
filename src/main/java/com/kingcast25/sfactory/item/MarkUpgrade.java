package com.kingcast25.sfactory.item;

import com.kingcast25.sfactory.block.PowerPoleBlock;
import com.kingcast25.sfactory.init.ModBlocks;
import net.minecraft.advancements.triggers.CriteriaTriggers;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Prediction;
import net.minecraft.util.ProblemReporter;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.TagValueInput;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;

import java.util.List;

/** Clicking a belt, miner, pipe, pump or power pole with a higher Mk. of the same puts that in its place. Sneak to place it beside instead. */
public final class MarkUpgrade {

    /** Lowest first. All blocks in a row share their block entity and properties. */
    private static List<List<? extends Block>> families() {
        return List.of(List.of(ModBlocks.CONVEYOR_MK1.get(), ModBlocks.CONVEYOR_MK2.get(), ModBlocks.CONVEYOR_MK3.get(), ModBlocks.CONVEYOR_MK4.get(), ModBlocks.CONVEYOR_MK5.get()),
                List.of(ModBlocks.MINER_MK1.get(), ModBlocks.MINER_MK2.get(), ModBlocks.MINER_MK3.get()),
                List.of(ModBlocks.LAUNCHER.get(), ModBlocks.LAUNCHER_MK2.get()),
                List.of(ModBlocks.FACTORY_BEACON.get(), ModBlocks.FACTORY_BEACON_MK2.get()),
                List.of(ModBlocks.FLUID_EXTRACTOR.get(), ModBlocks.FLUID_EXTRACTOR_MK2.get()),
                List.of(ModBlocks.PIPE.get(), ModBlocks.PIPE_MK2.get()),
                List.of(ModBlocks.PUMP.get(), ModBlocks.PUMP_MK2.get()),
                List.of(ModBlocks.POWER_POLE.get(), ModBlocks.POWER_POLE_MK2.get(), ModBlocks.POWER_POLE_MK3.get()),
                List.of(ModBlocks.POWER_CONNECTOR.get(), ModBlocks.POWER_CONNECTOR_MK2.get(), ModBlocks.POWER_CONNECTOR_MK3.get()),
                List.of(ModBlocks.POWER_PASS_THROUGH.get(), ModBlocks.POWER_PASS_THROUGH_MK2.get(), ModBlocks.POWER_PASS_THROUGH_MK3.get()),
                List.of(ModBlocks.DIMENSIONAL_STORAGE.get(), ModBlocks.DIMENSIONAL_STORAGE_MK2.get(), ModBlocks.DIMENSIONAL_STORAGE_MK3.get()));
    }

    /** An event, because otherwise a click on a miner opens its menu. */
    public static void onClickBlock(PlayerInteractEvent.RightClickBlock event) {
        if (!tryUpgrade(event.getEntity(), event.getItemStack(), event.getLevel(), event.getPos())
                && !BuildGunItem.tryUpgrade(event.getEntity(), event.getItemStack(), event.getLevel(), event.getPos())) return;
        event.setCancellationResult(InteractionResult.SUCCESS);
        event.setCanceled(true);
    }

    public static boolean tryUpgrade(Player player, ItemStack stack, Level level, BlockPos pos) {
        BlockState clicked = level.getBlockState(pos);
        if (clicked.getBlock() instanceof PowerPoleBlock) pos = PowerPoleBlock.bottomPosOf(pos, clicked.getValue(PowerPoleBlock.PART));
        if (player.isShiftKeyDown() || !player.mayBuild() || !(stack.getItem() instanceof BlockItem item)) return false;
        BlockState old = level.getBlockState(pos);
        if (families().stream().noneMatch(family -> family.contains(old.getBlock())
                && family.indexOf(item.getBlock()) > family.indexOf(old.getBlock()))) return false;
        if (!(level instanceof ServerLevel server)) return true;
        if (!player.mayInteract(server, pos)) return false;

        BlockState upgraded = swap(level, pos, item.getBlock());
        SoundType sound = upgraded.getSoundType();
        level.playSound(null, pos, sound.getPlaceSound(), SoundSource.BLOCKS, sound.getVolume(), sound.getPitch());
        if (player instanceof ServerPlayer serverPlayer) CriteriaTriggers.PLACED_BLOCK.trigger(serverPlayer, pos, stack);
        if (!player.hasInfiniteMaterials()) {
            stack.shrink(1);
            player.getInventory().placeItemBackInInventory(new ItemStack(old.getBlock()), Prediction.SERVER_ONLY);
        }
        return true;
    }

    /** Puts another block of the same kind in the place of one, with its direction and contents. */
    static BlockState swap(Level level, BlockPos pos, Block block) {
        BlockEntity before = level.getBlockEntity(pos);
        CompoundTag contents = before == null ? new CompoundTag() : before.saveWithoutMetadata(level.registryAccess());
        BlockState swapped = block.withPropertiesOf(level.getBlockState(pos));
        level.setBlock(pos, swapped, Block.UPDATE_ALL | Block.UPDATE_SKIP_BLOCK_ENTITY_SIDEEFFECTS); // the contents stay, so don't drop them
        if (block instanceof PowerPoleBlock) { // three blocks high
            level.setBlock(pos.above(), swapped.setValue(PowerPoleBlock.PART, PowerPoleBlock.Part.MIDDLE), Block.UPDATE_ALL);
            level.setBlock(pos.above(2), swapped.setValue(PowerPoleBlock.PART, PowerPoleBlock.Part.TOP), Block.UPDATE_ALL);
        }
        if (level.getBlockEntity(pos) instanceof BlockEntity after) {
            after.loadWithComponents(TagValueInput.create(ProblemReporter.DISCARDING, level.registryAccess(), contents));
            after.setChanged();
            level.sendBlockUpdated(pos, swapped, swapped, Block.UPDATE_CLIENTS);
        }
        return swapped;
    }

    private MarkUpgrade() {}
}
