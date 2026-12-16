package com.kingcast25.sfactory.item;

import com.kingcast25.sfactory.Config;
import com.kingcast25.sfactory.SFactory;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.TagKey;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * Places many decorative blocks at once, of the kind held in the off hand.
 * Default: every connected block of the clicked kind in the clicked face's plane grows by a layer.
 * Zoop and Vertical: the first click marks a start, the second places a line to where the player looks.
 */
public class ConstructionToolItem extends Item {

    public enum Mode {
        DEFAULT("Default"), ZOOP("Zoop"), VERTICAL("Vertical");

        public final String displayName;

        Mode(String displayName) { this.displayName = displayName; }
    }

    public static final TagKey<Block> BUILDING = TagKey.create(Registries.BLOCK, Identifier.fromNamespaceAndPath(SFactory.MODID, "building"));
    private static final String TAG_MODE = "mode", TAG_START = "start", TAG_LENGTH = "length";

    public ConstructionToolItem(Properties props) { super(props.stacksTo(1)); }

    // ---------------------------------------------------------------- settings on the item

    public static Mode mode(ItemStack tool) {
        return Mode.values()[Math.floorMod(data(tool).getIntOr(TAG_MODE, 0), Mode.values().length)];
    }

    public static void nextMode(ItemStack tool) {
        int next = (mode(tool).ordinal() + 1) % Mode.values().length;
        CustomData.update(DataComponents.CUSTOM_DATA, tool, tag -> {
            tag.putInt(TAG_MODE, next);
            tag.remove(TAG_START);
        });
    }

    /** How long a line is, or 0 to end it where the player looks. */
    public static int length(ItemStack tool) { return Math.clamp(data(tool).getIntOr(TAG_LENGTH, 0), 0, Config.CONSTRUCTION_TOOL_LINE.get()); }

    public static void setLength(ItemStack tool, int length) {
        CustomData.update(DataComponents.CUSTOM_DATA, tool, tag -> {
            tag.putInt(TAG_LENGTH, Math.clamp(length, 0, Config.CONSTRUCTION_TOOL_LINE.get()));
            tag.remove(TAG_START);
        });
    }

    public static @Nullable BlockPos start(ItemStack tool) { return data(tool).getLong(TAG_START).map(BlockPos::of).orElse(null); }

    private static void setStart(ItemStack tool, @Nullable BlockPos start) {
        CustomData.update(DataComponents.CUSTOM_DATA, tool, tag -> {
            if (start == null) tag.remove(TAG_START);
            else tag.putLong(TAG_START, start.asLong());
        });
    }

    private static CompoundTag data(ItemStack tool) {
        return tool.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY).copyTag();
    }

    /** The decorative block in the off hand, or null. */
    public static @Nullable BlockItem block(Player player) {
        return player.getOffhandItem().getItem() instanceof BlockItem item && item.getBlock().defaultBlockState().is(BUILDING) ? item : null;
    }

    /** How many of it the player can place: what {@link BuildingStock} finds, then the off hand. */
    public static int available(Player player, BlockItem item) {
        return player.hasInfiniteMaterials() ? Integer.MAX_VALUE : player.getOffhandItem().getCount() + BuildingStock.count(player, item);
    }

    // ---------------------------------------------------------------- where blocks go (also the preview)

    /** The free spaces that a click with this aim fills, nearest first, no more than one click may place. Empty if it does nothing. */
    public static List<BlockPos> targets(Player player, ItemStack tool, @Nullable HitResult aim) {
        List<BlockPos> all = spaces(player, tool, aim);
        return all.subList(0, Math.min(all.size(), Config.CONSTRUCTION_TOOL_BLOCKS.get()));
    }

    private static List<BlockPos> spaces(Player player, ItemStack tool, @Nullable HitResult aim) {
        Level level = player.level();
        BlockPos start = start(tool);
        Mode mode = mode(tool);
        if (mode == Mode.DEFAULT) {
            return aim instanceof BlockHitResult hit && hit.getType() == HitResult.Type.BLOCK ? layer(level, hit.getBlockPos(), hit.getDirection()) : List.of();
        }
        Vec3 look = player.getLookAngle();
        int length = length(tool);
        if (start == null || length > 0) {
            BlockPos spot = aim instanceof BlockHitResult hit && hit.getType() == HitResult.Type.BLOCK ? spot(level, hit) : null;
            if (spot == null || length == 0) return spot == null ? List.of() : List.of(spot);
            start = spot;
        }
        Direction axis = mode == Mode.VERTICAL ? Direction.UP : Direction.getApproximateNearest(look.x, 0, look.z);
        int along = length > 0 ? (mode == Mode.VERTICAL && look.y < 0 ? 1 - length : length - 1) : reach(start, axis, player.getEyePosition(), look);
        List<BlockPos> line = new ArrayList<>();
        for (int i = 0; i <= Math.abs(along); i++) {
            BlockPos pos = start.relative(axis, Integer.signum(along) * i);
            if (level.getBlockState(pos).canBeReplaced()) line.add(pos);
        }
        return line;
    }

    /** Where a block would go for a click on this face. */
    private static @Nullable BlockPos spot(Level level, BlockHitResult hit) {
        BlockPos pos = level.getBlockState(hit.getBlockPos()).canBeReplaced() ? hit.getBlockPos() : hit.getBlockPos().relative(hit.getDirection());
        return level.getBlockState(pos).canBeReplaced() ? pos : null;
    }

    /** The spaces in front of every block of the clicked kind that joins the clicked one in the plane of the face. */
    private static List<BlockPos> layer(Level level, BlockPos clicked, Direction face) {
        Block kind = level.getBlockState(clicked).getBlock();
        if (!level.getBlockState(clicked).is(BUILDING)) return List.of();
        List<BlockPos> spaces = new ArrayList<>();
        Set<BlockPos> seen = new HashSet<>(List.of(clicked));
        Deque<BlockPos> next = new ArrayDeque<>(List.of(clicked));
        while (!next.isEmpty() && spaces.size() < Config.CONSTRUCTION_TOOL_BLOCKS.get()) {
            BlockPos pos = next.poll();
            if (!level.getBlockState(pos.relative(face)).canBeReplaced()) continue;
            spaces.add(pos.relative(face));
            for (Direction side : Direction.values()) {
                BlockPos near = pos.relative(side);
                if (side.getAxis() != face.getAxis() && level.isLoaded(near) && level.getBlockState(near).is(kind) && seen.add(near)) next.add(near);
            }
        }
        return spaces;
    }

    /** How many blocks along {@code axis} from {@code start} the look ray passes closest, within the longest line either way. */
    static int reach(BlockPos start, Direction axis, Vec3 eye, Vec3 look) {
        Vec3 d = Vec3.atLowerCornerOf(axis.getUnitVec3i()), w = Vec3.atCenterOf(start).subtract(eye);
        double b = d.dot(look), denominator = 1 - b * b;
        if (denominator < 1e-6) return 0; // looking along the line
        double t = (b * look.dot(w) - d.dot(w)) / denominator;
        int most = Config.CONSTRUCTION_TOOL_LINE.get() - 1;
        return (int) Math.clamp(Math.round(t), -most, most);
    }

    // ---------------------------------------------------------------- clicking

    @Override
    public InteractionResult useOn(UseOnContext ctx) {
        if (ctx.getPlayer() == null) return InteractionResult.PASS;
        return click(ctx.getPlayer(), ctx.getItemInHand(), new BlockHitResult(ctx.getClickLocation(), ctx.getClickedFace(), ctx.getClickedPos(), ctx.isInside()));
    }

    /** A line may end in the air. */
    @Override
    public InteractionResult use(Level level, Player player, InteractionHand hand) {
        ItemStack tool = player.getItemInHand(hand);
        if (mode(tool) == Mode.DEFAULT || start(tool) == null || length(tool) > 0) return InteractionResult.PASS;
        return click(player, tool, null);
    }

    private static InteractionResult click(Player player, ItemStack tool, @Nullable BlockHitResult hit) {
        if (player.level().isClientSide()) return InteractionResult.SUCCESS;
        BlockItem item = block(player);
        if (item == null) {
            player.sendOverlayMessage(Component.literal("Hold a building block in your off hand"));
            return InteractionResult.FAIL;
        }
        if (mode(tool) != Mode.DEFAULT && length(tool) == 0 && start(tool) == null) {
            BlockPos spot = hit == null ? null : spot(player.level(), hit);
            if (spot == null) return InteractionResult.FAIL;
            setStart(tool, spot);
            player.sendOverlayMessage(Component.literal("Click where the line ends"));
            return InteractionResult.SUCCESS;
        }
        List<BlockPos> targets = targets(player, tool, hit);
        setStart(tool, null);
        Vec3 offset = hit == null ? new Vec3(0.5, 0.5, 0.5) : hit.getLocation().subtract(Vec3.atLowerCornerOf(hit.getBlockPos()));
        Direction face = hit == null ? Direction.UP : hit.getDirection();
        List<BlockPos> placed = place((ServerPlayer) player, item, targets, face, offset);
        player.sendOverlayMessage(Component.literal(placed.size() < targets.size() ? "Placed " + placed.size() + " of " + targets.size() + ", the rest are missing or blocked"
                : "Placed " + placed.size()));
        if (!placed.isEmpty()) Undo.remember(player, item.getBlock().getName(), placed);
        return InteractionResult.SUCCESS;
    }

    /**
     * Places one block at each spot as if the player clicked it there, so that it faces their way and protection applies,
     * as long as there are blocks to take.
     */
    private static List<BlockPos> place(ServerPlayer player, BlockItem item, List<BlockPos> targets, Direction face, Vec3 offset) {
        ServerLevel level = player.level();
        List<BlockPos> placed = new ArrayList<>();
        for (BlockPos pos : targets) {
            if (available(player, item) <= 0) break;
            if (!level.getBlockState(pos).canBeReplaced() || !player.mayInteract(level, pos)) continue;
            ItemStack one = new ItemStack(item);
            BlockHitResult at = new BlockHitResult(Vec3.atLowerCornerOf(pos).add(offset), face, pos, false);
            if (!one.useOn(new UseOnContext(level, player, InteractionHand.OFF_HAND, one, at)).consumesAction() || !level.getBlockState(pos).is(item.getBlock())) continue;
            placed.add(pos);
            if (player.hasInfiniteMaterials()) continue;
            // the off hand last, so that it still says what to build with
            if (BuildingStock.count(player, item) > 0) BuildingStock.take(player, item, 1);
            else player.getOffhandItem().shrink(1);
        }
        return placed;
    }
}
