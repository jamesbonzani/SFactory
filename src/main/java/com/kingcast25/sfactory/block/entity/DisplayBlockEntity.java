package com.kingcast25.sfactory.block.entity;

import com.kingcast25.sfactory.block.DisplayBlock;
import com.kingcast25.sfactory.init.ModBlockEntities;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.ComponentSerialization;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

/** Once a second, reads the meters that the cables of its screen reach and sends what it shows to clients. Only the top left display of a screen does. */
public class DisplayBlockEntity extends BlockEntity implements DataPort.End {

    /** How many meters fit on it. */
    public static final int LINES = 8;

    /** One meter: its name, and items or buckets per minute. */
    public record Line(Component name, int perMinute, boolean fluid) {
        static final Codec<Line> CODEC = RecordCodecBuilder.create(i -> i.group(
                ComponentSerialization.CODEC.fieldOf("name").forGetter(Line::name),
                Codec.INT.fieldOf("per_minute").forGetter(Line::perMinute),
                Codec.BOOL.fieldOf("fluid").forGetter(Line::fluid)).apply(i, Line::new));
    }

    private final DataPort port = new DataPort(this);
    private List<Line> lines = List.of();
    /** How many meters were found, also those that don't fit. */
    private int found;

    public DisplayBlockEntity(BlockPos pos, BlockState state) { super(ModBlockEntities.DISPLAY.get(), pos, state); }

    @Override
    public DataPort port() { return port; }

    public List<Line> lines() { return lines; }

    public int found() { return found; }

    public static void serverTick(Level level, BlockPos pos, BlockState state, DisplayBlockEntity display) {
        if (level.getGameTime() % 20 != 0 || !DisplayBlock.origin(level, pos).equals(pos)) return;
        Set<BlockEntity> reached = new LinkedHashSet<>();
        for (List<BlockPos> row : DisplayBlock.screen(level, pos)) for (BlockPos part : row) reached.addAll(DataPort.joined(level, part));
        List<Line> now = new ArrayList<>();
        for (BlockEntity joined : reached) {
            Line line = switch (joined) {
                case PipeMeterBlockEntity meter -> new Line(name(meter, meter.port()), meter.flow(), true);
                case BeltMeterBlockEntity meter -> new Line(name(meter, meter.port()), meter.perMinute(), false);
                default -> null;
            };
            if (line != null) now.add(line);
        }
        if (now.size() == display.found && now.subList(0, Math.min(LINES, now.size())).equals(display.lines)) return;
        display.found = now.size();
        display.lines = List.copyOf(now.subList(0, Math.min(LINES, now.size())));
        level.sendBlockUpdated(pos, state, state, Block.UPDATE_CLIENTS);
    }

    private static Component name(BlockEntity meter, DataPort port) {
        return port.name().isEmpty() ? meter.getBlockState().getBlock().getName() : Component.literal(port.name());
    }

    @Override
    public void preRemoveSideEffects(BlockPos pos, BlockState state) {
        super.preRemoveSideEffects(pos, state);
        port.removed();
    }

    @Override
    protected void saveAdditional(ValueOutput output) {
        super.saveAdditional(output);
        port.save(output);
        output.store("lines", Line.CODEC.listOf(), lines);
        output.putInt("found", found);
    }

    @Override
    protected void loadAdditional(ValueInput input) {
        super.loadAdditional(input);
        port.load(input);
        lines = input.read("lines", Line.CODEC.listOf()).orElse(List.of());
        found = input.getIntOr("found", 0);
    }

    @Override
    public ClientboundBlockEntityDataPacket getUpdatePacket() { return ClientboundBlockEntityDataPacket.create(this); }

    @Override
    public CompoundTag getUpdateTag(HolderLookup.Provider registries) { return saveCustomOnly(registries); }
}
