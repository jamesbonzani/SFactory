package com.kingcast25.sfactory.item;

import com.kingcast25.sfactory.block.MinerBlock;
import com.kingcast25.sfactory.block.ResourceNodeBlock;
import com.kingcast25.sfactory.init.ModBlocks;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.SectionPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.item.component.TooltipDisplay;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.chunk.LevelChunkSection;
import net.neoforged.neoforge.registries.DeferredBlock;
import org.jetbrains.annotations.Nullable;

import java.util.List;
import java.util.function.Consumer;

/**
 * Finds the nearest resource node that has no Miner or Oil Extractor yet, and points to it while held.
 * Use it to scan, sneak and use it to choose the resource.
 */
public class NodeScannerItem extends Item {

    /** In chunks, in every direction. */
    private static final int RANGE = 8;
    private static final int COOLDOWN_TICKS = 20;
    private static final String TAG_RESOURCE = "resource", TAG_TARGET = "target";

    /** What it can look for, in the order a factory needs them. */
    private static final List<DeferredBlock<ResourceNodeBlock>> NODES = List.of(
            ModBlocks.IRON_RESOURCE_NODE, ModBlocks.COPPER_RESOURCE_NODE, ModBlocks.LIMESTONE_RESOURCE_NODE, ModBlocks.COAL_RESOURCE_NODE,
            ModBlocks.AURITE_RESOURCE_NODE, ModBlocks.RAW_QUARTZ_RESOURCE_NODE, ModBlocks.BAUXITE_RESOURCE_NODE,
            ModBlocks.OIL_RESOURCE_NODE, ModBlocks.SULFUR_RESOURCE_NODE, ModBlocks.UMBRITE_RESOURCE_NODE);

    public NodeScannerItem(Properties props) {
        super(props);
    }

    @Override
    public InteractionResult use(Level level, Player player, InteractionHand hand) {
        if (!(level instanceof ServerLevel server)) return InteractionResult.SUCCESS;
        ItemStack stack = player.getItemInHand(hand);
        if (player.isShiftKeyDown()) {
            CustomData.update(DataComponents.CUSTOM_DATA, stack, tag -> {
                tag.putInt(TAG_RESOURCE, (tag.getIntOr(TAG_RESOURCE, 0) + 1) % NODES.size());
                tag.remove(TAG_TARGET);
            });
            player.sendOverlayMessage(Component.literal("Looking for: ").append(node(stack).getName()));
            return InteractionResult.SUCCESS;
        }
        BlockPos found = findNearest(server, player.blockPosition(), node(stack));
        CustomData.update(DataComponents.CUSTOM_DATA, stack, tag -> {
            if (found == null) tag.remove(TAG_TARGET);
            else tag.putLong(TAG_TARGET, found.asLong());
        });
        player.getCooldowns().addCooldown(stack, COOLDOWN_TICKS);
        player.sendOverlayMessage(found != null ? directions(player, found, node(stack).getName())
                : Component.literal("No free ").append(node(stack).getName()).append(" within " + RANGE * 16 + " blocks"));
        return InteractionResult.SUCCESS;
    }

    /** Keeps pointing at the node that was found. */
    @Override
    public void inventoryTick(ItemStack stack, ServerLevel level, Entity owner, @Nullable EquipmentSlot slot) {
        if (slot == null || slot.getType() != EquipmentSlot.Type.HAND || level.getGameTime() % 5 != 0 || !(owner instanceof Player player)) return;
        BlockPos target = target(stack);
        if (target == null) return;
        if (level.isLoaded(target) && !isFree(level, target, node(stack))) {
            CustomData.update(DataComponents.CUSTOM_DATA, stack, tag -> tag.remove(TAG_TARGET));
            return;
        }
        player.sendOverlayMessage(directions(player, target, node(stack).getName()));
    }

    /** The position the last scan found, or null. */
    public static @Nullable BlockPos target(ItemStack stack) {
        return stack.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY).copyTag().getLong(TAG_TARGET).map(BlockPos::of).orElse(null);
    }

    private static ResourceNodeBlock node(ItemStack stack) {
        int index = stack.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY).copyTag().getIntOr(TAG_RESOURCE, 0);
        return NODES.get(Math.floorMod(index, NODES.size())).get();
    }

    private static boolean isFree(ServerLevel level, BlockPos pos, ResourceNodeBlock node) {
        return level.getBlockState(pos).is(node) && !(level.getBlockState(pos.above()).getBlock() instanceof MinerBlock || level.getBlockState(pos.above()).is(ModBlocks.OIL_EXTRACTOR.get()));
    }

    /** Looks only through loaded chunks, and skips every section that doesn't contain the node at all. */
    private static @Nullable BlockPos findNearest(ServerLevel level, BlockPos from, ResourceNodeBlock node) {
        BlockPos best = null;
        int cx = SectionPos.blockToSectionCoord(from.getX()), cz = SectionPos.blockToSectionCoord(from.getZ());
        for (int x = cx - RANGE; x <= cx + RANGE; x++) {
            for (int z = cz - RANGE; z <= cz + RANGE; z++) {
                LevelChunk chunk = level.getChunkSource().getChunkNow(x, z);
                if (chunk == null) continue;
                for (int i = 0; i < chunk.getSectionsCount(); i++) {
                    LevelChunkSection section = chunk.getSection(i);
                    if (!section.maybeHas(state -> state.is(node))) continue;
                    BlockPos corner = SectionPos.of(x, chunk.getSectionYFromSectionIndex(i), z).origin();
                    for (BlockPos pos : BlockPos.betweenClosed(corner, corner.offset(15, 15, 15))) {
                        if ((best == null || pos.distSqr(from) < best.distSqr(from)) && isFree(level, pos, node)) best = pos.immutable();
                    }
                }
            }
        }
        return best;
    }

    /** For example "Aurite Resource Node: 64 blocks ahead, 30 below". */
    public static Component directions(Player player, BlockPos target, Component name) {
        double dx = target.getX() + 0.5 - player.getX(), dz = target.getZ() + 0.5 - player.getZ();
        int distance = (int) Math.round(Math.sqrt(dx * dx + dz * dz)), up = target.getY() + 1 - player.getBlockY();
        double turn = Mth.wrapDegrees(Math.toDegrees(Math.atan2(-dx, dz)) - player.getYRot()); // 0 is straight ahead, 90 is right
        String side = new String[]{"behind you", "behind you on the left", "to the left", "ahead on the left", "ahead", "ahead on the right",
                "to the right", "behind you on the right"}[Math.floorMod((int) Math.round(turn / 45) + 4, 8)];
        String height = up == 0 ? "" : Math.abs(up) + (up > 0 ? " above" : " below");
        String where = distance < 2 ? height.isEmpty() ? "right here" : "straight " + (up > 0 ? "up" : "down") + ", " + height
                : distance + " blocks " + side + (height.isEmpty() ? "" : ", " + height);
        return Component.empty().append(name).append(": " + where);
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, TooltipDisplay display, Consumer<Component> lines, TooltipFlag flag) {
        lines.accept(Component.literal("Looking for: ").append(node(stack).getName()).withStyle(ChatFormatting.GRAY));
        lines.accept(Component.literal("[Use] Scan   [Sneak + Use] Next resource").withStyle(ChatFormatting.DARK_GRAY));
    }
}
