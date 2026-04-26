package com.kingcast25.satisfactorycraft.item;

import com.kingcast25.satisfactorycraft.block.AssemblerBlock;
import com.kingcast25.satisfactorycraft.block.ConstructorBlock;
import com.kingcast25.satisfactorycraft.block.MachineTier;
import com.kingcast25.satisfactorycraft.block.MultiblockTemplate;
import com.kingcast25.satisfactorycraft.block.MultiblockTemplates;
import com.kingcast25.satisfactorycraft.block.SmelterBlock;
import com.kingcast25.satisfactorycraft.block.entity.multiblock.AbstractMultiblockControllerBE;
import com.kingcast25.satisfactorycraft.block.multiblock.AbstractMultiblockControllerBlock;
import com.kingcast25.satisfactorycraft.init.ModBlocks;
import com.kingcast25.satisfactorycraft.init.ModItems;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.item.component.TooltipDisplay;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;

import java.util.List;
import java.util.function.Consumer;

/**
 * Build Gun — right-click on a surface to instantly assemble the selected multiblock machine.
 * Press the cycle-machine keybind (default: N) while holding the gun to switch templates.
 * Press the cycle-tier keybind (default: T) while holding the gun to switch frame tiers.
 */
public class BuildGunItem extends Item {

    private static final String TAG_TEMPLATE = "template_idx";
    private static final String TAG_TIER = "tier_idx";

    public BuildGunItem(Properties props) {
        super(props);
        props.stacksTo(1);
    }

    // -------------------------------------------------------------------------
    // Template index NBT helpers
    // -------------------------------------------------------------------------

    public static int getTemplateIndex(ItemStack stack) {
        CustomData data = stack.get(DataComponents.CUSTOM_DATA);
        if (data == null) return 0;
        return data.copyTag().getIntOr(TAG_TEMPLATE, 0);
    }

    /**
     * Advances the template index by 1 (wrapping), persists to the item stack,
     * and returns the display name of the newly selected template.
     */
    public static String cycleTemplate(ItemStack stack) {
        int idx = (getTemplateIndex(stack) + 1) % MultiblockTemplates.ALL.size();
        CompoundTag tag = new CompoundTag();
        CustomData existing = stack.get(DataComponents.CUSTOM_DATA);
        if (existing != null) tag = existing.copyTag();
        tag.putInt(TAG_TEMPLATE, idx);
        stack.set(DataComponents.CUSTOM_DATA, CustomData.of(tag));
        return displayName(MultiblockTemplates.ALL.get(idx));
    }

    // -------------------------------------------------------------------------
    // Tier index NBT helpers
    // -------------------------------------------------------------------------

    public static int getTierIndex(ItemStack stack) {
        CustomData data = stack.get(DataComponents.CUSTOM_DATA);
        if (data == null) return 0;
        return data.copyTag().getIntOr(TAG_TIER, 0);
    }

    /**
     * Advances the tier index by 1 (wrapping), persists to the item stack,
     * and returns the display name of the newly selected tier.
     */
    public static String cycleTier(ItemStack stack) {
        MachineTier[] tiers = MachineTier.values();
        int idx = (getTierIndex(stack) + 1) % tiers.length;
        CompoundTag tag = new CompoundTag();
        CustomData existing = stack.get(DataComponents.CUSTOM_DATA);
        if (existing != null) tag = existing.copyTag();
        tag.putInt(TAG_TIER, idx);
        stack.set(DataComponents.CUSTOM_DATA, CustomData.of(tag));
        MachineTier tier = MachineTier.fromIndex(idx);
        return tierDisplayName(tier);
    }

    private static String tierDisplayName(MachineTier tier) {
        String n = tier.serialName();
        return Character.toUpperCase(n.charAt(0)) + n.substring(1);
    }

    private static String displayName(MultiblockTemplate t) {
        String n = t.name();
        return Character.toUpperCase(n.charAt(0)) + n.substring(1);
    }

    // -------------------------------------------------------------------------
    // Use — right-click on a surface to place the selected machine
    // -------------------------------------------------------------------------

    @Override
    public InteractionResult useOn(UseOnContext ctx) {
        Level level = ctx.getLevel();
        if (level.isClientSide()) return InteractionResult.SUCCESS;

        Player player = ctx.getPlayer();
        if (player == null) return InteractionResult.FAIL;

        ItemStack stack = ctx.getItemInHand();
        int idx = getTemplateIndex(stack);
        MultiblockTemplate template = MultiblockTemplates.ALL.get(idx);
        MachineTier tier = MachineTier.fromIndex(getTierIndex(stack));

        // Shift controllerPos up so the template's lowest block starts at the clicked face,
        // not below it (needed when the controller is not at y=0 in the template).
        BlockPos clickFacePos = ctx.getClickedPos().relative(ctx.getClickedFace());
        int minY = template.entries().stream().mapToInt(e -> e.offset().getY()).min().orElse(0);
        BlockPos controllerPos = minY < 0 ? clickFacePos.above(-minY) : clickFacePos;
        Direction facing = player.getDirection().getOpposite();

        List<MultiblockTemplate.WorldEntry> entries = template.getWorldEntries(controllerPos, facing);

        // Check every required position is free
        for (MultiblockTemplate.WorldEntry entry : entries) {
            if (!level.getBlockState(entry.pos()).canBeReplaced()) {
                player.displayClientMessage(
                        Component.literal("Not enough space to build " + displayName(template) + "!"), true);
                return InteractionResult.FAIL;
            }
        }

        // Survival material check
        if (!player.isCreative()) {
            long frameCount = entries.stream()
                    .filter(e -> e.role() != MultiblockTemplate.BlockRole.CONTROLLER)
                    .count();
            if (!hasMaterials(player, template, tier, (int) frameCount)) {
                String need = needsMessage(template, tier, (int) frameCount);
                player.displayClientMessage(Component.literal(need), true);
                return InteractionResult.FAIL;
            }
            consumeMaterials(player, template, tier, (int) frameCount);
        }

        // Place blocks
        for (MultiblockTemplate.WorldEntry entry : entries) {
            BlockPos wp = entry.pos();
            if (entry.role() == MultiblockTemplate.BlockRole.CONTROLLER) {
                placeController(level, wp, facing, template);
            } else {
                level.setBlock(wp, ModBlocks.frameBlockForTier(tier).defaultBlockState(), 3);
            }
        }

        // Wire up block entities
        if (level.getBlockState(controllerPos).getBlock() instanceof AbstractMultiblockControllerBlock machineBlock
                && level.getBlockEntity(controllerPos) instanceof AbstractMultiblockControllerBE machine) {
            machineBlock.tryForm(level, controllerPos, facing, machine);
        }

        player.displayClientMessage(
                Component.literal(displayName(template) + " assembled!"), true);
        return InteractionResult.SUCCESS;
    }

    // -------------------------------------------------------------------------
    // Per-template placement and material helpers
    // -------------------------------------------------------------------------

    private static void placeController(Level level, BlockPos pos, Direction facing, MultiblockTemplate template) {
        if (template == MultiblockTemplates.SMELTER) {
            level.setBlock(pos, ModBlocks.SMELTER_MK1.get().defaultBlockState()
                    .setValue(SmelterBlock.FACING, facing), 3);
        } else if (template == MultiblockTemplates.CONSTRUCTOR) {
            level.setBlock(pos, ModBlocks.CONSTRUCTOR_MK1.get().defaultBlockState()
                    .setValue(ConstructorBlock.FACING, facing), 3);
        } else if (template == MultiblockTemplates.ASSEMBLER) {
            level.setBlock(pos, ModBlocks.ASSEMBLER_MK1.get().defaultBlockState()
                    .setValue(AssemblerBlock.FACING, facing), 3);
        }
    }

    private static boolean hasMaterials(Player player, MultiblockTemplate template, MachineTier tier, int frameCount) {
        int controllers = 0, frames = 0;
        Item controllerItem = controllerItem(template);
        Item frameItem = ModItems.frameItemForTier(tier);
        for (ItemStack s : player.getInventory().getNonEquipmentItems()) {
            if (controllerItem != null && s.is(controllerItem)) controllers += s.getCount();
            if (s.is(frameItem)) frames += s.getCount();
        }
        return controllers >= 1 && frames >= frameCount;
    }

    private static void consumeMaterials(Player player, MultiblockTemplate template, MachineTier tier, int frameCount) {
        Item controllerItem = controllerItem(template);
        if (controllerItem != null) shrinkFromInventory(player, controllerItem, 1);
        shrinkFromInventory(player, ModItems.frameItemForTier(tier), frameCount);
    }

    private static Item controllerItem(MultiblockTemplate template) {
        if (template == MultiblockTemplates.SMELTER)      return ModItems.SMELTER_MK1.get();
        if (template == MultiblockTemplates.CONSTRUCTOR)   return ModItems.CONSTRUCTOR_MK1.get();
        if (template == MultiblockTemplates.ASSEMBLER)     return ModItems.ASSEMBLER_MK1.get();
        return null;
    }

    private static String needsMessage(MultiblockTemplate template, MachineTier tier, int frameCount) {
        return "Need 1 " + displayName(template) + " + " + frameCount + " "
                + tierDisplayName(tier) + " Machine Frames!";
    }

    private static void shrinkFromInventory(Player player, Item item, int count) {
        int remaining = count;
        for (ItemStack s : player.getInventory().getNonEquipmentItems()) {
            if (remaining <= 0) break;
            if (s.is(item)) {
                int n = Math.min(remaining, s.getCount());
                s.shrink(n);
                remaining -= n;
            }
        }
    }

    // -------------------------------------------------------------------------
    // Tooltip — show currently selected machine and tier
    // -------------------------------------------------------------------------

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, TooltipDisplay tooltipDisplay, Consumer<Component> tooltipAdder, TooltipFlag flag) {
        super.appendHoverText(stack, context, tooltipDisplay, tooltipAdder, flag);

        int idx = getTemplateIndex(stack);
        MultiblockTemplate t = MultiblockTemplates.ALL.get(idx);
        tooltipAdder.accept(Component.literal("Selected: " + displayName(t))
                .withStyle(ChatFormatting.GRAY));
        tooltipAdder.accept(Component.literal("Press [N] to cycle machines")
                .withStyle(ChatFormatting.DARK_GRAY));

        MachineTier tier = MachineTier.fromIndex(getTierIndex(stack));
        tooltipAdder.accept(Component.literal("Tier: " + tierDisplayName(tier))
                .withStyle(ChatFormatting.GRAY));
        tooltipAdder.accept(Component.literal("Press [T] to cycle tier")
                .withStyle(ChatFormatting.DARK_GRAY));
    }

}
