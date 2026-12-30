package com.kingcast25.sfactory.item;

import java.util.ArrayList;
import net.minecraft.sounds.SoundSource;
import com.kingcast25.sfactory.init.ModSounds;
import com.kingcast25.sfactory.block.DimensionalStorageBlock;
import com.kingcast25.sfactory.block.LinkBlock;
import com.kingcast25.sfactory.Config;
import com.kingcast25.sfactory.SFactoryClient;
import com.kingcast25.sfactory.block.MachineTier;
import com.kingcast25.sfactory.init.ModDataComponents;
import com.kingcast25.sfactory.init.ModItems;
import net.minecraft.ChatFormatting;
import net.minecraft.advancements.triggers.CriteriaTriggers;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Vec3i;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Prediction;
import net.minecraft.util.StringUtil;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.item.component.TooltipDisplay;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import org.jetbrains.annotations.Nullable;

import java.util.List;
import java.util.Map;
import java.util.function.Consumer;

/**
 * Blueprint. While it is blank, clicking blocks marks an area around them, and its menu saves what is in there.
 * A saved one builds that again for its parts, as often as wanted. Both work from further away than usual. Sneaking and clicking opens the menu.
 */
public class BlueprintItem extends Item {

    private static final String TAG_FROM = "from", TAG_TO = "to", TAG_DIMENSION = "dimension";

    /** {@code TEXT} copies it to the clipboard and is only for the client. The last three are for a {@link BlueprintCacheItem}. */
    public enum Action { SAVE, RENAME, COPY, TEXT, PASTE, CLEAR, MIRROR, CHOOSE, STORE, TAKE }

    public BlueprintItem(Properties props) {
        super(props.stacksTo(1));
    }

    public static @Nullable Blueprint saved(ItemStack stack) { return sheet(stack).get(ModDataComponents.BLUEPRINT.get()); }

    /** The Blueprint itself, or a copy of the one that is chosen in a cache (empty if there is none). */
    public static ItemStack sheet(ItemStack stack) {
        if (!(stack.getItem() instanceof BlueprintCacheItem)) return stack;
        List<ItemStack> contents = BlueprintCacheItem.contents(stack);
        int chosen = BlueprintCacheItem.chosen(stack);
        return chosen < contents.size() ? contents.get(chosen) : ItemStack.EMPTY;
    }

    static void mirror(ItemStack sheet) { sheet.set(ModDataComponents.BLUEPRINT.get(), saved(sheet).mirrored()); }

    /** The Blueprint in either hand, or empty. */
    public static ItemStack heldBy(Player player) {
        if (player.getMainHandItem().getItem() instanceof BlueprintItem) return player.getMainHandItem();
        if (player.getOffhandItem().getItem() instanceof BlueprintItem) return player.getOffhandItem();
        return ItemStack.EMPTY;
    }

    // -------------------------------------------------------------------------
    // Marking an area
    // -------------------------------------------------------------------------

    /** The area that is marked in this level, or null. */
    public static @Nullable BoundingBox marked(ItemStack stack, Level level) {
        CompoundTag tag = stack.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY).copyTag();
        if (!tag.getStringOr(TAG_DIMENSION, "").equals(level.dimension().identifier().toString())) return null;
        return BoundingBox.fromCorners(BlockPos.of(tag.getLongOr(TAG_FROM, 0)), BlockPos.of(tag.getLongOr(TAG_TO, 0)));
    }

    /** The marked area, grown to hold the whole building at {@code clicked}. */
    public static BoundingBox grown(ItemStack stack, Level level, BlockPos clicked) {
        BoundingBox box = marked(stack, level);
        for (BlockPos pos : Blueprint.buildingAt(level, clicked)) {
            BoundingBox part = new BoundingBox(pos);
            box = box == null ? part : BoundingBox.encapsulating(box, part);
        }
        return box;
    }

    public static int maxSize(boolean aluminum) { return aluminum ? Config.BLUEPRINT_SIZE_ALUMINUM.get() : Config.BLUEPRINT_SIZE.get(); }

    public static boolean tooLarge(BoundingBox box, int max) { return Math.max(box.getXSpan(), Math.max(box.getYSpan(), box.getZSpan())) > max; }

    public static String describe(Vec3i size) { return size.getX() + " × " + size.getY() + " × " + size.getZ(); }

    private static void mark(ItemStack stack, Player player, BlockPos clicked) {
        Level level = player.level();
        BoundingBox box = grown(stack, level, clicked);
        int max = maxSize(BuildGunItem.isUnlocked(player, MachineTier.ALUMINUM));
        if (tooLarge(box, max)) {
            player.sendOverlayMessage(Component.literal("Too large, " + max + " blocks at most. Sneak and click to start over"));
            return;
        }
        CustomData.update(DataComponents.CUSTOM_DATA, stack, tag -> {
            tag.putString(TAG_DIMENSION, level.dimension().identifier().toString());
            tag.putLong(TAG_FROM, new BlockPos(box.minX(), box.minY(), box.minZ()).asLong());
            tag.putLong(TAG_TO, new BlockPos(box.maxX(), box.maxY(), box.maxZ()).asLong());
        });
        player.sendOverlayMessage(Component.literal("Marked " + box.getXSpan() + " × " + box.getYSpan() + " × " + box.getZSpan()
                + ". Click more blocks to grow it, sneak and click to save it"));
    }

    // -------------------------------------------------------------------------
    // The menu's buttons, on the server
    // -------------------------------------------------------------------------

    /** {@code name} is the pasted text for {@code PASTE}. */
    public static void act(Player player, Action action, String name) {
        ItemStack stack = heldBy(player);
        if (stack.isEmpty()) return;
        if (stack.getItem() instanceof BlueprintCacheItem) {
            BlueprintCacheItem.act(player, stack, action, name);
            return;
        }
        switch (action) {
            case SAVE -> save(player, stack, name);
            case RENAME -> rename(stack, name);
            case COPY -> copy(player, stack);
            case TEXT, CHOOSE, STORE, TAKE -> {}
            case MIRROR -> {
                if (saved(stack) != null) mirror(stack);
            }
            case PASTE -> paste(player, stack, name);
            case CLEAR -> {
                stack.remove(ModDataComponents.BLUEPRINT.get());
                stack.remove(DataComponents.CUSTOM_NAME);
                stack.remove(DataComponents.CUSTOM_DATA);
            }
        }
    }

    private static void save(Player player, ItemStack stack, String name) {
        BoundingBox box = marked(stack, player.level());
        if (box == null || saved(stack) != null || tooLarge(box, maxSize(BuildGunItem.isUnlocked(player, MachineTier.ALUMINUM)))) return;
        if (!player.level().hasChunksAt(box.minX(), box.minZ(), box.maxX(), box.maxZ())) {
            player.sendOverlayMessage(Component.literal("You are too far from the marked area"));
            return;
        }
        Blueprint blueprint = Blueprint.scan(player.level(), box, player.getDirection().getOpposite()).blueprint();
        if (blueprint.blocks().isEmpty()) {
            player.sendOverlayMessage(Component.literal("There is nothing here that can be saved"));
            return;
        }
        stack.set(ModDataComponents.BLUEPRINT.get(), blueprint);
        stack.remove(DataComponents.CUSTOM_DATA);
        rename(stack, name);
        player.sendOverlayMessage(Component.literal("Saved ").append(stack.getHoverName()));
    }

    private static void rename(ItemStack stack, String name) {
        String text = StringUtil.filterText(name.strip());
        if (text.isEmpty()) stack.remove(DataComponents.CUSTOM_NAME);
        else stack.set(DataComponents.CUSTOM_NAME, Component.literal(text.substring(0, Math.min(text.length(), 50))));
    }

    private static void paste(Player player, ItemStack stack, String text) {
        if (saved(stack) != null) return;
        int max = maxSize(BuildGunItem.isUnlocked(player, MachineTier.ALUMINUM));
        Blueprint.Text pasted = Blueprint.fromText(text, max);
        if (pasted == null) {
            player.sendOverlayMessage(Component.literal("The clipboard holds no blueprint of " + max + " blocks or less"));
            return;
        }
        stack.set(ModDataComponents.BLUEPRINT.get(), pasted.blueprint());
        stack.remove(DataComponents.CUSTOM_DATA);
        rename(stack, pasted.name());
        player.sendOverlayMessage(Component.literal("Pasted ").append(stack.getHoverName()));
    }

    private static void copy(Player player, ItemStack stack) {
        if (saved(stack) == null) return;
        ItemStack blank = player.getInventory().getNonEquipmentItems().stream()
                .filter(s -> s.is(stack.getItem()) && s.getComponentsPatch().isEmpty()).findFirst().orElse(ItemStack.EMPTY);
        if (blank.isEmpty() && !player.hasInfiniteMaterials()) {
            player.sendOverlayMessage(Component.literal("You need a blank Blueprint to copy it to"));
            return;
        }
        blank.consume(1, player);
        player.getInventory().placeItemBackInInventory(stack.copy(), Prediction.SERVER_ONLY);
    }

    // -------------------------------------------------------------------------
    // Building
    // -------------------------------------------------------------------------

    /** Where the front of a blueprint goes when this block is clicked. */
    public static BlockPos target(Level level, BlockPos clicked, Direction face) {
        return level.getBlockState(clicked).canBeReplaced() ? clicked : clicked.relative(face);
    }

    public static boolean canAfford(Player player, Blueprint blueprint) {
        return player.hasInfiniteMaterials() || blueprint.parts().entrySet().stream().allMatch(e -> BuildingStock.count(player, e.getKey()) >= e.getValue());
    }

    private static @Nullable String problem(Player player, Blueprint blueprint, Blueprint.Placement at) {
        if (!BuildGunItem.isUnlocked(player, blueprint.tier())) return blueprint.tier().hint;
        List<BlockPos> blocked = blueprint.blocked(player.level(), at);
        if (!blocked.isEmpty()) return "Something is in the way at " + blocked.getFirst().toShortString();
        if (player.level() instanceof ServerLevel level) {
            boolean[] allowed = {true};
            blueprint.forEach(at, (pos, state) -> allowed[0] &= player.mayInteract(level, pos));
            if (!allowed[0]) return "You cannot build here";
        }
        return canAfford(player, blueprint) ? null : "You do not have all the parts, sneak and click to see which";
    }

    private static InteractionResult build(Player player, ItemStack stack, Blueprint blueprint, Blueprint.Placement at) {
        String problem = problem(player, blueprint, at);
        if (problem != null) {
            player.sendOverlayMessage(Component.literal(problem));
            return InteractionResult.FAIL;
        }
        if (!player.hasInfiniteMaterials()) {
            blueprint.parts().forEach((item, count) -> BuildingStock.take(player, item, count));
        }
        blueprint.build(player.level(), at, !player.hasInfiniteMaterials());
        blueprint.forEachBlock(at, (pos, state) -> {
            if (state.getBlock() instanceof LinkBlock || state.getBlock() instanceof DimensionalStorageBlock) state.getBlock().setPlacedBy(player.level(), pos, state, player, stack);
        });
        List<BlockPos> placed = new ArrayList<>();
        blueprint.forEachBlock(at, (pos, state) -> placed.add(pos));
        Undo.remember(player, sheet(stack).getHoverName(), placed);
        player.level().playSound(null, at.origin(), ModSounds.BUILD.get(), SoundSource.BLOCKS, 1, 1);
        if (player instanceof ServerPlayer server) CriteriaTriggers.PLACED_BLOCK.trigger(server, at.origin(), stack);
        player.sendOverlayMessage(Component.empty().append(sheet(stack).getHoverName()).append(" built"));
        return InteractionResult.SUCCESS;
    }

    // -------------------------------------------------------------------------
    // Clicking
    // -------------------------------------------------------------------------

    /** Runs before the block's own click, so that marking a machine doesn't open its menu. */
    @Override
    public InteractionResult onItemUseFirst(ItemStack stack, UseOnContext ctx) {
        return ctx.getPlayer() == null ? InteractionResult.PASS : click(ctx.getLevel(), ctx.getPlayer(), ctx.getHand(), ctx.getClickedPos(), ctx.getClickedFace());
    }

    @Override
    public InteractionResult use(Level level, Player player, InteractionHand hand) {
        BlockHitResult hit = aim(player);
        return hit == null ? openMenu(level, player, hand) : click(level, player, hand, hit.getBlockPos(), hit.getDirection());
    }

    /** The block that the player looks at, up to 20 blocks away, or null. */
    public static @Nullable BlockHitResult aim(Player player) {
        return player.pick(20.0, 1.0f, false) instanceof BlockHitResult hit && hit.getType() == HitResult.Type.BLOCK ? hit : null;
    }

    private static InteractionResult click(Level level, Player player, InteractionHand hand, BlockPos pos, Direction face) {
        if (!player.mayBuild()) return InteractionResult.PASS;
        if (player.isShiftKeyDown() || player.getItemInHand(hand).getItem() instanceof BlueprintCacheItem && saved(player.getItemInHand(hand)) == null) return openMenu(level, player, hand);
        if (level.isClientSide()) return InteractionResult.SUCCESS;
        ItemStack stack = player.getItemInHand(hand);
        Blueprint blueprint = saved(stack);
        if (blueprint == null) {
            mark(stack, player, pos);
            return InteractionResult.SUCCESS;
        }
        return build(player, stack, blueprint, blueprint.placement(target(level, pos, face), PlacementRotation.facing(player)));
    }

    private static InteractionResult openMenu(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (level.isClientSide()) {
            SFactoryClient.openBlueprint(stack);
        }
        return InteractionResult.SUCCESS;
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, TooltipDisplay tooltipDisplay, Consumer<Component> tooltipAdder, TooltipFlag flag) {
        super.appendHoverText(stack, context, tooltipDisplay, tooltipAdder, flag);
        Blueprint blueprint = saved(stack);
        if (blueprint == null) {
            tooltipAdder.accept(Component.literal("Blank. Click blocks to mark an area").withStyle(ChatFormatting.GRAY));
            tooltipAdder.accept(Component.literal("Sneak and click to save it").withStyle(ChatFormatting.GRAY));
            return;
        }
        tooltipAdder.accept(Component.literal(describe(blueprint.size())).withStyle(ChatFormatting.GRAY));
        tooltipAdder.accept(Component.literal("Click to build it, sneak and click for its parts").withStyle(ChatFormatting.GRAY));
        tooltipAdder.accept(keys());
    }

    static Component keys() {
        return BuildGunItem.keyHint("key.sfactory.rotate", "Rotate  ").append(BuildGunItem.keyHint("key.sfactory.toggle_planner_mode", "Mirror  "))
                .append(BuildGunItem.keyHint("key.sfactory.undo", "Undo last build")).withStyle(ChatFormatting.DARK_GRAY);
    }
}
