package com.kingcast25.sfactory.block.entity;

import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import com.kingcast25.sfactory.init.ModItems;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

/**
 * The Data Cables of a block that takes them, and the name a display shows for it. Its block entity saves it, which also sends it to clients,
 * and calls {@link #removed} when its block goes. Each cable is kept at both of its ends.
 */
public final class DataPort {

    /** How long a cable may be. */
    public static final int RANGE = 16;

    /** A block entity with a port. */
    public interface End {
        DataPort port();
    }

    private final BlockEntity owner;
    private final Set<BlockPos> cables = new LinkedHashSet<>();
    private String name = "";

    public DataPort(BlockEntity owner) { this.owner = owner; }

    public Set<BlockPos> cables() { return cables; }

    /** What the player named it, or empty. */
    public String name() { return name; }

    public void add(BlockPos other) { if (cables.add(other.immutable())) changed(); }

    public void remove(BlockPos other) { if (cables.remove(other)) changed(); }

    private void changed() {
        owner.setChanged();
        Level level = owner.getLevel();
        if (level != null) level.sendBlockUpdated(owner.getBlockPos(), owner.getBlockState(), owner.getBlockState(), Block.UPDATE_CLIENTS);
    }

    public static @Nullable DataPort at(Level level, BlockPos pos) {
        return level.isLoaded(pos) && level.getBlockEntity(pos) instanceof End end ? end.port() : null;
    }

    /** Every block that cables join to {@code from}, through loaded blocks, {@code from} itself first. */
    public static List<BlockEntity> joined(Level level, BlockPos from) {
        Set<BlockPos> seen = new HashSet<>(Set.of(from));
        Deque<BlockPos> todo = new ArrayDeque<>(List.of(from));
        List<BlockEntity> found = new ArrayList<>();
        while (!todo.isEmpty()) {
            BlockPos at = todo.poll();
            if (!(at(level, at) instanceof DataPort port)) continue;
            found.add(port.owner);
            for (BlockPos next : port.cables) if (seen.add(next)) todo.add(next);
        }
        return found;
    }

    /** Takes the block's cables off the other ends and drops a Data Cable for each. */
    public void removed() {
        if (!(owner.getLevel() instanceof ServerLevel level) || cables.isEmpty()) return;
        for (BlockPos other : cables) if (at(level, other) instanceof DataPort port) port.remove(owner.getBlockPos());
        Block.popResource(level, owner.getBlockPos(), new ItemStack(ModItems.DATA_CABLE.get(), cables.size()));
        cables.clear();
    }

    /** A Name Tag with a name names it, without being used up. Null if the stack is no such tag. */
    public @Nullable InteractionResult nameWith(ItemStack stack, Player player) {
        if (!stack.is(Items.NAME_TAG) || !stack.has(DataComponents.CUSTOM_NAME)) return null;
        if (!owner.getLevel().isClientSide()) {
            name = stack.getHoverName().getString();
            changed();
            player.sendOverlayMessage(Component.literal("Named " + name));
        }
        return InteractionResult.SUCCESS;
    }

    public void save(ValueOutput output) {
        output.store("cables", BlockPos.CODEC.listOf(), List.copyOf(cables));
        if (!name.isEmpty()) output.putString("name", name);
    }

    public void load(ValueInput input) {
        cables.clear();
        input.read("cables", BlockPos.CODEC.listOf()).ifPresent(cables::addAll);
        name = input.getStringOr("name", "");
    }
}
