package com.kingcast25.sfactory.item;

import net.minecraft.world.level.levelgen.structure.BoundingBox;
import java.util.HashMap;
import java.util.Map;
import java.util.HashSet;
import java.util.Set;
import net.minecraft.sounds.SoundSource;
import com.kingcast25.sfactory.init.ModSounds;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.advancements.AdvancementHolder;
import net.minecraft.advancements.triggers.CriteriaTriggers;
import net.minecraft.world.level.block.LiquidBlock;
import com.kingcast25.sfactory.recipe.RecipeInfo;
import com.kingcast25.sfactory.SFactory;
import com.kingcast25.sfactory.block.MachineTier;
import com.kingcast25.sfactory.block.MultiblockTemplate;
import com.kingcast25.sfactory.block.MultiblockTemplates;
import com.kingcast25.sfactory.block.PowerPoleBlock;
import com.kingcast25.sfactory.block.ResourceNodeBlock;
import com.kingcast25.sfactory.block.entity.BeltBlockEntity;
import com.kingcast25.sfactory.block.entity.MachineFrameBlockEntity;
import com.kingcast25.sfactory.block.entity.multiblock.AbstractMultiblockControllerBE;
import com.kingcast25.sfactory.block.entity.multiblock.MultiblockBE;
import com.kingcast25.sfactory.block.multiblock.AbstractMultiblockControllerBlock;
import com.kingcast25.sfactory.init.ModBlocks;
import com.kingcast25.sfactory.init.ModItems;
import com.kingcast25.sfactory.recipe.MachineRecipe;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Prediction;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.item.component.TooltipDisplay;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import org.jetbrains.annotations.Nullable;

import java.util.List;
import java.util.function.Consumer;

/**
 * Build Gun — right-click on a surface to instantly assemble the selected multiblock machine.
 * Its menu (default: N) picks the machine and tier; B steps through the tiers.
 * Middle-clicking a machine copies it, including its recipe. Holding X takes a building down for a full refund.
 */
public class BuildGunItem extends Item {

    private static final String TAG_TEMPLATE = "template_idx";
    private static final String TAG_TIER = "tier_idx";
    private static final String TAG_SINGLE_BELTS = "single_belts";
    private static final String TAG_RECIPE = "recipe";
    private static final String TAG_RECIPE_RESULT = "recipe_result";

    public BuildGunItem(Properties props) {
        super(props.stacksTo(1));
    }

    // -------------------------------------------------------------------------
    // What the gun is set to build (stored on the item)
    // -------------------------------------------------------------------------

    private static CompoundTag data(ItemStack gun) {
        return gun.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY).copyTag();
    }

    public static int getTemplateIndex(ItemStack gun) { return data(gun).getIntOr(TAG_TEMPLATE, 0); }

    public static int getTierIndex(ItemStack gun) { return data(gun).getIntOr(TAG_TIER, 0); }

    /** Whether dismantling a belt takes the whole line it is part of. */
    public static boolean takesWholeLines(ItemStack gun) { return !data(gun).getBooleanOr(TAG_SINGLE_BELTS, false); }

    public static void setWholeLines(ItemStack gun, boolean wholeLines) {
        CustomData.update(DataComponents.CUSTOM_DATA, gun, tag -> tag.putBoolean(TAG_SINGLE_BELTS, !wholeLines));
    }

    /** What the copied recipe makes, or empty if no recipe was copied. */
    public static ItemStack getRecipeResult(ItemStack gun) {
        Identifier id = Identifier.tryParse(data(gun).getStringOr(TAG_RECIPE_RESULT, ""));
        return id == null ? ItemStack.EMPTY : new ItemStack(BuiltInRegistries.ITEM.getValue(id));
    }

    /** Picks a machine and tier. A copied recipe is kept only while the machine stays the same. */
    public static void select(ItemStack gun, int template, int tier) {
        int machine = Math.clamp(template, 0, MultiblockTemplates.ALL.size() - 1);
        CustomData.update(DataComponents.CUSTOM_DATA, gun, tag -> {
            if (tag.getIntOr(TAG_TEMPLATE, 0) != machine) {
                tag.remove(TAG_RECIPE);
                tag.remove(TAG_RECIPE_RESULT);
            }
            tag.putInt(TAG_TEMPLATE, machine);
            tag.putInt(TAG_TIER, MachineTier.fromIndex(tier).ordinal());
        });
    }

    /** Sets the held gun to build the same machine as the one at {@code pos}, with its tier and recipe. */
    public static void copy(Player player, BlockPos pos) {
        ItemStack gun = heldBy(player);
        if (gun.isEmpty()) return;
        Level level = player.level();
        if (level.getBlockEntity(pos) instanceof MachineFrameBlockEntity frame) pos = frame.controllerPos;
        if (!(level.getBlockEntity(pos) instanceof MultiblockBE building) || !building.isFormed()) return;

        MultiblockTemplate template = ((AbstractMultiblockControllerBlock) building.getBlockState().getBlock()).getTemplate();
        select(gun, MultiblockTemplates.ALL.indexOf(template), building.tier.ordinal());
        AbstractMultiblockControllerBE machine = building instanceof AbstractMultiblockControllerBE m ? m : null;
        MachineRecipe recipe = machine == null ? null : machine.currentRecipe();
        Identifier recipeId = machine == null ? null : machine.getSelectedRecipe();
        CustomData.update(DataComponents.CUSTOM_DATA, gun, tag -> {
            tag.remove(TAG_RECIPE);
            tag.remove(TAG_RECIPE_RESULT);
            if (recipe != null && recipeId != null) {
                tag.putString(TAG_RECIPE, recipeId.toString());
                tag.putString(TAG_RECIPE_RESULT, BuiltInRegistries.ITEM.getKey(RecipeInfo.of(recipe, 1).icon().getItem()).toString());
            }
        });
        player.sendOverlayMessage(Component.literal("Copied ").append(describe(gun)));
    }

    /** What dismantling {@code pos} would take down: one building, or a line of belts. Empty if there is nothing. */
    public static List<BlockPos> dismantleTargets(Level level, BlockPos pos, ItemStack gun) {
        if (takesWholeLines(gun) && level.getBlockEntity(pos) instanceof BeltBlockEntity belt) return belt.line();
        BlockPos target = dismantleTarget(level, pos);
        return target == null ? List.of() : List.of(target);
    }

    /**
     * The block that stands for the building at {@code pos}: a machine's controller, the bottom of a pole,
     * otherwise the block itself. Null if there is nothing to dismantle, such as an ore or a resource node.
     */
    private static @Nullable BlockPos dismantleTarget(Level level, BlockPos pos) {
        if (level.getBlockEntity(pos) instanceof MachineFrameBlockEntity frame
                && level.getBlockEntity(frame.controllerPos) instanceof MultiblockBE) return frame.controllerPos;
        BlockState state = level.getBlockState(pos);
        Block block = state.getBlock();
        if (block instanceof PowerPoleBlock) return PowerPoleBlock.bottomPosOf(pos, state.getValue(PowerPoleBlock.PART));
        return isBuilding(block) ? pos : null;
    }

    static boolean isBuilding(Block block) {
        return BuiltInRegistries.BLOCK.getKey(block).getNamespace().equals(SFactory.MODID)
                && block.getClass() != Block.class && !(block instanceof ResourceNodeBlock) && !(block instanceof LiquidBlock); // ores are plain blocks
    }

    /** Takes down the building at {@code pos}. Its parts and contents go to the player, except in creative. */
    public static void dismantle(Player player, BlockPos pos) {
        if (heldBy(player).isEmpty() || !player.mayBuild() || !(player.level() instanceof ServerLevel level)) return;
        List<BlockPos> targets = dismantleTargets(level, pos, heldBy(player)).stream().filter(p -> player.mayInteract(level, p)).toList();
        if (targets.isEmpty()) return;
        Component name = targets.size() > 1 ? Component.literal(targets.size() + " belts")
                : level.getBlockState(targets.getFirst()).getBlock().getName();
        takeDown(player, level, targets);
        player.sendOverlayMessage(Component.literal("Dismantled ").append(name));
    }

    /**
     * Takes down whatever is at these places and gives it to the player, with what was inside. Our buildings drop everything
     * they should when broken. Of other blocks, such as glass or stone, a player gets back what a Blueprint takes for them.
     */
    static void takeDown(Player player, ServerLevel level, List<BlockPos> blocks) {
        AABB around = AABB.of(BoundingBox.encapsulatingPositions(blocks).orElseThrow()).inflate(5);
        Set<ItemEntity> before = new HashSet<>(level.getEntitiesOfClass(ItemEntity.class, around));
        Map<Item, Integer> parts = new HashMap<>();

        // all at once, or one half of a bed would drop the bed too
        List<BlockPos> others = blocks.stream().filter(pos -> !level.getBlockState(pos).isAir() && dismantleTarget(level, pos) == null).toList();
        for (BlockPos pos : others) {
            BlockState state = level.getBlockState(pos);
            Blueprint.addParts(state, parts);
            level.setBlock(pos, state.getFluidState().createLegacyBlock(), Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE | Block.UPDATE_SUPPRESS_DROPS);
        }
        for (BlockPos pos : others) {
            level.getBlockState(pos).updateNeighbourShapes(level, pos, Block.UPDATE_CLIENTS);
            level.updateNeighborsAt(pos, level.getBlockState(pos).getBlock(), null);
        }
        for (BlockPos pos : blocks) {
            BlockPos target = dismantleTarget(level, pos);
            if (target != null) breakBuilding(player, level, target);
        }

        boolean refund = !player.isCreative();
        for (ItemEntity drop : level.getEntitiesOfClass(ItemEntity.class, around, e -> !before.contains(e))) {
            if (refund) player.getInventory().placeItemBackInInventory(drop.getItem().copy(), Prediction.SERVER_ONLY);
            drop.discard();
        }
        if (refund) parts.forEach((item, count) -> {
            for (int left = count; left > 0; left -= item.getDefaultMaxStackSize()) {
                player.getInventory().placeItemBackInInventory(new ItemStack(item, Math.min(left, item.getDefaultMaxStackSize())), Prediction.SERVER_ONLY);
            }
        });
    }

    private static void breakBuilding(Player player, ServerLevel level, BlockPos target) {
        BlockPos point = WireItem.connectionPoint(level, target);
        int wires = point == null ? 0 : WireItem.disconnect(level, point);
        if (wires > 0) Block.popResource(level, target, new ItemStack(ModItems.POWER_WIRE.get(), wires));
        // the pole has no loot table, it drops itself when mined
        if (level.getBlockState(target).getBlock() instanceof PowerPoleBlock pole) Block.popResource(level, target, new ItemStack(pole));
        level.destroyBlock(target, true, player);
    }

    /** The Build Gun in either hand, or empty. */
    public static ItemStack heldBy(Player player) {
        if (player.getMainHandItem().getItem() instanceof BuildGunItem) return player.getMainHandItem();
        if (player.getOffhandItem().getItem() instanceof BuildGunItem) return player.getOffhandItem();
        return ItemStack.EMPTY;
    }

    /** e.g. "Steel Constructor (Iron Plate)" */
    public static Component describe(ItemStack gun) {
        MultiblockTemplate template = MultiblockTemplates.ALL.get(getTemplateIndex(gun));
        String tier = machineBlock(template).hasOneTier() ? "" : MachineTier.fromIndex(getTierIndex(gun)).displayName() + " ";
        MutableComponent text = Component.literal(tier + displayName(template));
        ItemStack result = getRecipeResult(gun);
        return result.isEmpty() ? text : text.append(" (").append(result.getHoverName()).append(")");
    }

    public static String displayName(MultiblockTemplate t) {
        String n = t.name();
        return Character.toUpperCase(n.charAt(0)) + n.substring(1);
    }

    public static AbstractMultiblockControllerBlock machineBlock(MultiblockTemplate template) {
        return (AbstractMultiblockControllerBlock) ((BlockItem) controllerItem(template)).getBlock();
    }

    public static boolean isUnlocked(Player player, MachineTier tier) {
        if (tier == MachineTier.BASIC || player.isCreative() || !(player instanceof ServerPlayer server)) return true;
        AdvancementHolder needed = server.level().getServer().getAdvancements().get(tier.advancement());
        return needed != null && server.getAdvancements().getOrStartProgress(needed).isDone();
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
        if (player.isSecondaryUseActive() && player instanceof ServerPlayer server && LinkedStorage.canLink(level, ctx.getClickedPos())) {
            LinkedStorage.toggle(server, ctx.getClickedPos());
            return InteractionResult.SUCCESS;
        }

        ItemStack stack = ctx.getItemInHand();
        int idx = getTemplateIndex(stack);
        MultiblockTemplate template = MultiblockTemplates.ALL.get(idx);
        MachineTier tier = MachineTier.fromIndex(getTierIndex(stack));

        Direction facing = PlacementRotation.facing(player);
        BlockPos controllerPos = template.controllerPosFor(ctx.getClickedPos().relative(ctx.getClickedFace()), facing);

        List<MultiblockTemplate.WorldEntry> entries = template.getWorldEntries(controllerPos, facing);

        AbstractMultiblockControllerBlock machineBlock = machineBlock(template);
        if (!machineBlock.canUse(tier)) {
            player.sendOverlayMessage(Component.literal(
                    displayName(template) + " needs " + machineBlock.getMinTier().displayName() + " tier" + (machineBlock.hasOneTier() ? "" : " or better")));
            return InteractionResult.FAIL;
        }

        if (!isUnlocked(player, tier)) {
            player.sendOverlayMessage(Component.literal(tier.hint));
            return InteractionResult.FAIL;
        }

        // Check every required position is free
        for (MultiblockTemplate.WorldEntry entry : entries) {
            if (level.isOutsideBuildHeight(entry.pos()) || !level.getBlockState(entry.pos()).canBeReplaced()) {
                player.sendOverlayMessage(
                        Component.literal("Not enough space to build " + displayName(template) + "!"));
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
                player.sendOverlayMessage(Component.literal(need));
                return InteractionResult.FAIL;
            }
            consumeMaterials(player, template, tier, (int) frameCount);
        }

        assemble(level, machineBlock.defaultBlockState().setValue(AbstractMultiblockControllerBlock.FACING, facing), controllerPos, tier);
        level.playSound(null, controllerPos, ModSounds.BUILD.get(), SoundSource.BLOCKS, 1, 1);
        Identifier recipe = Identifier.tryParse(data(stack).getStringOr(TAG_RECIPE, ""));
        if (recipe != null && level.getBlockEntity(controllerPos) instanceof AbstractMultiblockControllerBE machine) machine.selectRecipe(recipe);
        Undo.remember(player, describe(stack), List.of(controllerPos));

        if (player instanceof ServerPlayer server) CriteriaTriggers.PLACED_BLOCK.trigger(server, controllerPos, stack);
        player.sendOverlayMessage(
                Component.empty().append(describe(stack)).append(" built"));
        return InteractionResult.SUCCESS;
    }

    /** The machine at {@code pos} if the gun is set to a better tier of the same one, otherwise null. */
    public static @Nullable MultiblockBE upgradeTarget(Level level, BlockPos pos, ItemStack gun) {
        if (!(gun.getItem() instanceof BuildGunItem)) return null;
        if (level.getBlockEntity(pos) instanceof MachineFrameBlockEntity frame) pos = frame.controllerPos;
        if (!(level.getBlockEntity(pos) instanceof MultiblockBE building)
                || !(building.getBlockState().getBlock() instanceof AbstractMultiblockControllerBlock block)
                || !building.getBlockState().getValue(AbstractMultiblockControllerBlock.FORMED)) return null;
        MachineTier tier = MachineTier.fromIndex(getTierIndex(gun));
        return block.getTemplate() == MultiblockTemplates.ALL.get(getTemplateIndex(gun)) && block.canUse(tier)
                && tier.ordinal() > building.getBlockState().getValue(AbstractMultiblockControllerBlock.TIER).ordinal() ? building : null;
    }

    /** Swaps the frames of a machine for better ones. It keeps its recipe, contents, speed and wires. Returns whether the click was meant for this. */
    public static boolean tryUpgrade(Player player, ItemStack gun, Level level, BlockPos pos) {
        MultiblockBE building = player.isShiftKeyDown() || !player.mayBuild() ? null : upgradeTarget(level, pos, gun);
        if (building == null) return false;
        if (!(level instanceof ServerLevel server)) return true;
        BlockPos controller = building.getBlockPos();
        if (!player.mayInteract(server, controller)) return false;

        AbstractMultiblockControllerBlock block = (AbstractMultiblockControllerBlock) building.getBlockState().getBlock();
        MachineTier tier = MachineTier.fromIndex(getTierIndex(gun)), old = building.tier;
        List<BlockPos> frames = List.copyOf(building.structurePositions);
        Item frame = ModItems.frameItemForTier(tier);
        if (!isUnlocked(player, tier)) {
            player.sendOverlayMessage(Component.literal(tier.hint));
            return true;
        }
        if (!player.isCreative()) {
            if (BuildingStock.count(player, frame) < frames.size()) {
                player.sendOverlayMessage(Component.literal("The upgrade needs " + frames.size() + " " + tier.displayName() + " Machine Frames!"));
                return true;
            }
            BuildingStock.take(player, frame, frames.size());
            player.getInventory().placeItemBackInInventory(new ItemStack(ModItems.frameItemForTier(old), frames.size()), Prediction.SERVER_ONLY);
        }
        building.formed = false; // or it would come apart without its old frames
        for (BlockPos at : frames) MarkUpgrade.swap(level, at, ModBlocks.frameBlockForTier(tier));
        block.tryForm(level, controller, building.getBlockState().getValue(AbstractMultiblockControllerBlock.FACING), building);
        level.playSound(null, controller, ModSounds.BUILD.get(), SoundSource.BLOCKS, 1, 1);
        if (player instanceof ServerPlayer serverPlayer) CriteriaTriggers.PLACED_BLOCK.trigger(serverPlayer, controller, gun);
        player.sendOverlayMessage(Component.literal("Upgraded to " + tier.displayName()));
        return true;
    }

    /** Places the blocks of a machine and forms it. {@code machine} says which way it faces and whether it is mirrored. */
    static void assemble(Level level, BlockState machine, BlockPos controllerPos, MachineTier tier) {
        AbstractMultiblockControllerBlock machineBlock = (AbstractMultiblockControllerBlock) machine.getBlock();
        Direction facing = machine.getValue(AbstractMultiblockControllerBlock.FACING);
        for (MultiblockTemplate.WorldEntry entry : machineBlock.getTemplate(machine).getWorldEntries(controllerPos, facing)) {
            BlockPos wp = entry.pos();
            if (entry.role() == MultiblockTemplate.BlockRole.CONTROLLER) {
                level.setBlock(wp, machine, 3);
            } else {
                level.setBlock(wp, ModBlocks.frameBlockForTier(tier).defaultBlockState(), 3);
            }
        }
        if (level.getBlockEntity(controllerPos) instanceof MultiblockBE building) machineBlock.tryForm(level, controllerPos, facing, building);
    }

    // -------------------------------------------------------------------------
    // Per-template placement and material helpers
    // -------------------------------------------------------------------------

    private static boolean hasMaterials(Player player, MultiblockTemplate template, MachineTier tier, int frameCount) {
        Item controllerItem = controllerItem(template);
        return controllerItem != null && BuildingStock.count(player, controllerItem) >= 1
                && BuildingStock.count(player, ModItems.frameItemForTier(tier)) >= frameCount;
    }

    private static void consumeMaterials(Player player, MultiblockTemplate template, MachineTier tier, int frameCount) {
        Item controllerItem = controllerItem(template);
        if (controllerItem != null) BuildingStock.take(player, controllerItem, 1);
        BuildingStock.take(player, ModItems.frameItemForTier(tier), frameCount);
    }

    private static Item controllerItem(MultiblockTemplate template) {
        if (template == MultiblockTemplates.SMELTER)      return ModItems.SMELTER_MK1.get();
        if (template == MultiblockTemplates.CONSTRUCTOR)   return ModItems.CONSTRUCTOR_MK1.get();
        if (template == MultiblockTemplates.ASSEMBLER)     return ModItems.ASSEMBLER_MK1.get();
        if (template == MultiblockTemplates.FOUNDRY)       return ModItems.FOUNDRY.get();
        if (template == MultiblockTemplates.MANUFACTURER)       return ModItems.MANUFACTURER.get();
        if (template == MultiblockTemplates.REFINERY)       return ModItems.REFINERY.get();
        if (template == MultiblockTemplates.GREENHOUSE)     return ModItems.GREENHOUSE.get();
        if (template == MultiblockTemplates.BLOCK_CUTTER)   return ModItems.BLOCK_CUTTER.get();
        if (template == MultiblockTemplates.BLENDER)        return ModItems.BLENDER.get();
        if (template == MultiblockTemplates.BIOMASS_BURNER) return ModItems.BIOMASS_BURNER.get();
        if (template == MultiblockTemplates.COAL_GENERATOR) return ModItems.COAL_GENERATOR.get();
        if (template == MultiblockTemplates.FUEL_GENERATOR) return ModItems.FUEL_GENERATOR.get();
        if (template == MultiblockTemplates.NUCLEAR_POWER_PLANT) return ModItems.NUCLEAR_POWER_PLANT.get();
        if (template == MultiblockTemplates.STEAM_TURBINE)  return ModItems.STEAM_TURBINE.get();
        if (template == MultiblockTemplates.POWER_STORAGE)  return ModItems.POWER_STORAGE.get();
        if (template == MultiblockTemplates.LAUNCH_PAD)     return ModItems.LAUNCH_PAD.get();
        return null;
    }

    private static String needsMessage(MultiblockTemplate template, MachineTier tier, int frameCount) {
        return "Need 1 " + displayName(template) + " + " + frameCount + " "
                + tier.displayName() + " Machine Frames!";
    }

    // -------------------------------------------------------------------------
    // Tooltip — show currently selected machine and tier
    // -------------------------------------------------------------------------

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, TooltipDisplay tooltipDisplay, Consumer<Component> tooltipAdder, TooltipFlag flag) {
        super.appendHoverText(stack, context, tooltipDisplay, tooltipAdder, flag);

        tooltipAdder.accept(Component.literal("Selected: ").append(describe(stack)).withStyle(ChatFormatting.GRAY));
        tooltipAdder.accept(Component.empty().append(keyHint("key.sfactory.build_menu", "Build menu  "))
                .append(keyHint("key.sfactory.cycle_machine_tier", "Cycle tier  "))
                .append(keyHint("key.sfactory.rotate", "Rotate")).withStyle(ChatFormatting.DARK_GRAY));
        tooltipAdder.accept(Component.literal("Click the same machine of a lower tier to upgrade it").withStyle(ChatFormatting.DARK_GRAY));
        tooltipAdder.accept(keyHint("key.pickItem", COPY_HINT).withStyle(ChatFormatting.DARK_GRAY));
        tooltipAdder.accept(keyHint("key.sfactory.dismantle", "Hold to dismantle  ").append(keyHint("key.sfactory.undo", "Undo last build")).withStyle(ChatFormatting.DARK_GRAY));
    }

    public static final String COPY_HINT = "Copy the machine you look at";

    /** e.g. "[N] Build menu", with whatever key the player has set. */
    public static MutableComponent keyHint(String key, String action) {
        return Component.literal("[").append(Component.keybind(key)).append("] " + action);
    }

}
