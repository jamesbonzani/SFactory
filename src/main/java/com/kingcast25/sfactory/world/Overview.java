package com.kingcast25.sfactory.world;

import com.kingcast25.sfactory.block.entity.MachineFrameBlockEntity;
import com.kingcast25.sfactory.block.entity.Monitored;
import com.kingcast25.sfactory.block.entity.PowerPoleBlockEntity;
import com.kingcast25.sfactory.block.entity.Running.Stop;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import net.minecraft.core.BlockPos;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.ComponentSerialization;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import com.kingcast25.sfactory.init.ModFluids;
import com.kingcast25.sfactory.init.ModItems;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.transfer.fluid.FluidResource;
import net.neoforged.neoforge.transfer.item.ItemResource;
import org.jetbrains.annotations.Nullable;

/** How everything on one power line is doing: its power, items and buildings. All amounts are averages over the last minute. */
public record Overview(Power power, List<Rate> rates, List<Group> groups, List<Integer> madeHistory, List<Integer> usedHistory) {

    /** An item or a fluid; the other one is empty. */
    public record Thing(ItemResource item, FluidResource fluid) {

        static final StreamCodec<RegistryFriendlyByteBuf, Thing> STREAM_CODEC = StreamCodec.composite(
                ByteBufCodecs.optional(ItemResource.STREAM_CODEC), t -> Optional.of(t.item).filter(i -> !i.isEmpty()),
                ByteBufCodecs.optional(FluidResource.STREAM_CODEC), t -> Optional.of(t.fluid).filter(f -> !f.isEmpty()),
                (item, fluid) -> new Thing(item.orElse(ItemResource.EMPTY), fluid.orElse(FluidResource.EMPTY)));

        public boolean isFluid() { return !fluid.isEmpty(); }

        public Component name() { return isFluid() ? fluid.toStack(1).getHoverName() : item.toStack().getHoverName(); }

        /** The item, or the bucket of the fluid. */
        public ItemStack icon() { return !isFluid() ? item.toStack() : fluid.is(ModFluids.STEAM.get()) ? new ItemStack(ModItems.STEAM_TURBINE.get()) : new ItemStack(fluid.getFluid().getBucket()); }
    }

    /** Something that a building makes, or uses if it is negative. In items or millibuckets. */
    public record Flow(Thing thing, double perMinute) {

        public static Flow of(ItemStack item, double perMinute) { return new Flow(new Thing(ItemResource.of(item), FluidResource.EMPTY), perMinute); }

        public static Flow of(FluidStack fluid, double perMinute) { return new Flow(new Thing(ItemResource.EMPTY, FluidResource.of(fluid)), perMinute); }
    }

    /** In FE per tick, and FE for what is stored. The most that others than {@link Monitored} ones make or use is what they did in their best second. */
    public record Power(int made, int mostMade, int used, int mostUsed, long stored, long capacity, int poles, int wires, int maxWires) {

        static final StreamCodec<RegistryFriendlyByteBuf, Power> STREAM_CODEC = StreamCodec.composite(
                ByteBufCodecs.VAR_INT, Power::made, ByteBufCodecs.VAR_INT, Power::mostMade, ByteBufCodecs.VAR_INT, Power::used, ByteBufCodecs.VAR_INT, Power::mostUsed,
                ByteBufCodecs.VAR_LONG, Power::stored, ByteBufCodecs.VAR_LONG, Power::capacity,
                ByteBufCodecs.VAR_INT, Power::poles, ByteBufCodecs.VAR_INT, Power::wires, ByteBufCodecs.VAR_INT, Power::maxWires, Power::new);
    }

    /** Per minute. {@code wanted} is what would be used if those that wait for something got all they can use. */
    public record Rate(Thing thing, double made, double used, double wanted) {

        static final StreamCodec<RegistryFriendlyByteBuf, Rate> STREAM_CODEC = StreamCodec.composite(
                Thing.STREAM_CODEC, Rate::thing, ByteBufCodecs.DOUBLE, Rate::made, ByteBufCodecs.DOUBLE, Rate::used, ByteBufCodecs.DOUBLE, Rate::wanted, Rate::new);

        /** How much more is needed, or 0. Something that is made faster than it is used isn't what they wait for. */
        public double missing() { return relevant(wanted - Math.max(used, made)); }

        public double left() { return relevant(made - used); }

        /** Averages are never exact, so small differences don't count. */
        private double relevant(double difference) { return difference > 0.03 * Math.max(made, wanted) ? difference : 0; }

        private static Rate add(Rate a, Rate b) { return new Rate(a.thing, a.made + b.made, a.used + b.used, a.wanted + b.wanted); }
    }

    /**
     * Buildings of the same kind that make the same and stand still for the same reason, if they do.
     * Of those that aren't {@link Monitored}, such as all of other mods, only {@code power} is known: what they make per tick, or use if it is negative.
     */
    public record Group(ItemStack icon, Component name, Optional<Thing> product, double busy, Optional<Stop> stop, Optional<Integer> power, List<BlockPos> positions) {

        static final StreamCodec<RegistryFriendlyByteBuf, Group> STREAM_CODEC = StreamCodec.composite(
                ItemStack.STREAM_CODEC, Group::icon, ComponentSerialization.STREAM_CODEC, Group::name, ByteBufCodecs.optional(Thing.STREAM_CODEC), Group::product,
                ByteBufCodecs.DOUBLE, Group::busy, ByteBufCodecs.optional(ByteBufCodecs.idMapper(i -> Stop.values()[i], Stop::ordinal)), Group::stop,
                ByteBufCodecs.optional(ByteBufCodecs.VAR_INT), Group::power,
                BlockPos.STREAM_CODEC.apply(ByteBufCodecs.list()), Group::positions, Group::new);

        public boolean isBad() { return stop.isPresent() && stop.get().isBad(); }

        /** {@code b} is always a single building. */
        private static Group add(Group a, Group b) {
            int count = a.positions.size();
            a.positions.addAll(b.positions);
            return new Group(a.icon, a.name, a.product, (a.busy * count + b.busy) / (count + 1), a.stop, a.power.map(power -> power + b.power.orElse(0)), a.positions);
        }
    }

    public static final StreamCodec<RegistryFriendlyByteBuf, Overview> STREAM_CODEC = StreamCodec.composite(
            Power.STREAM_CODEC, Overview::power, Rate.STREAM_CODEC.apply(ByteBufCodecs.list()), Overview::rates,
            Group.STREAM_CODEC.apply(ByteBufCodecs.list()), Overview::groups,
            ByteBufCodecs.VAR_INT.apply(ByteBufCodecs.list()), Overview::madeHistory, ByteBufCodecs.VAR_INT.apply(ByteBufCodecs.list()), Overview::usedHistory, Overview::new);

    /** This pole and all loaded ones it shares power with. */
    public static List<PowerPoleBlockEntity> line(PowerPoleBlockEntity start) {
        Set<PowerPoleBlockEntity> seen = new LinkedHashSet<>(List.of(start));
        List<PowerPoleBlockEntity> poles = new ArrayList<>(seen);
        for (int i = 0; i < poles.size() && !start.isOpen(); i++) {
            for (BlockPos pos : poles.get(i).connections) {
                if (building(start.getLevel(), pos) instanceof PowerPoleBlockEntity next && !next.isOpen() && seen.add(next)) poles.add(next);
            }
        }
        return poles;
    }

    /** Looks at everything that is loaded and wired to this pole, directly or through other poles, or gets power beside one of them. */
    public static Overview of(PowerPoleBlockEntity start) {
        Level level = start.getLevel();
        List<PowerPoleBlockEntity> poles = line(start);
        Set<Monitored> buildings = new LinkedHashSet<>();
        Map<BlockPos, double[]> others = new LinkedHashMap<>(); // average, highest and lowest power
        Map<List<Object>, Group> groups = new LinkedHashMap<>();
        double made = 0, used = 0;
        long stored = 0, capacity = 0;
        for (int i = 0; i < poles.size(); i++) {
            PowerPoleBlockEntity pole = poles.get(i);
            made += pole.madePower.get();
            used += pole.usedPower.get();
            stored += pole.energyCap.getAmountAsInt();
            capacity += pole.energyCap.getCapacityAsInt();
            if (pole.isOverloaded()) {
                Block block = pole.getBlockState().getBlock();
                groups.merge(List.of(block), new Group(new ItemStack(block), block.getName(), Optional.empty(), 1, Optional.of(Stop.OVERLOADED), Optional.empty(), new ArrayList<>(List.of(pole.getBlockPos()))), Group::add);
            }
            pole.meters.forEach((pos, meter) -> {
                if (building(level, pos) instanceof Monitored building) buildings.add(building);
                else if (level.isLoaded(pos) && !level.getBlockState(pos).isAir()) {
                    others.merge(pos, new double[]{meter.power.get(), meter.power.peak(), meter.power.low()}, (a, b) -> new double[]{a[0] + b[0], a[1] + b[1], a[2] + b[2]});
                }
            });
        }

        int mostMade = 0, mostUsed = 0;
        Map<Thing, Rate> rates = new LinkedHashMap<>();
        for (Monitored building : buildings) {
            int most = building.mostPower();
            if (most < 0) mostMade -= most;
            else mostUsed += most;
            double busy = building.running().busy();
            Stop stop = building.running().stop();
            List<Flow> flows = building.flows();
            for (Flow flow : flows) {
                double full = Math.abs(flow.perMinute), now = full * busy;
                Rate rate = flow.perMinute > 0 ? new Rate(flow.thing, now, 0, 0)
                        : new Rate(flow.thing, 0, now, stop == null || stop.hungry ? full : now);
                rates.merge(flow.thing, rate, Rate::add);
            }
            BlockEntity be = (BlockEntity) building;
            Component name = building.getDisplayName();
            Optional<Thing> product = flows.stream().limit(1).filter(f -> f.perMinute > 0).map(Flow::thing).findFirst();
            groups.merge(List.of(name, product, Optional.ofNullable(stop)),
                    new Group(new ItemStack(be.getBlockState().getBlock()), name, product, busy, Optional.ofNullable(stop), Optional.empty(), new ArrayList<>(List.of(be.getBlockPos()))),
                    Group::add);
        }
        for (var other : others.entrySet()) {
            mostMade += Math.max(0, (int) Math.round(other.getValue()[1]));
            mostUsed -= Math.min(0, (int) Math.round(other.getValue()[2]));
            int power = (int) Math.round(other.getValue()[0]);
            Block block = level.getBlockState(other.getKey()).getBlock();
            groups.merge(List.of(block, Integer.signum(power)),
                    new Group(new ItemStack(block), block.getName(), Optional.empty(), power == 0 ? 0 : 1, Optional.empty(), Optional.of(power), new ArrayList<>(List.of(other.getKey()))),
                    Group::add);
        }
        return new Overview(
                new Power((int) Math.round(made), mostMade, (int) Math.round(used), mostUsed, stored, capacity, poles.size(), start.connections.size(), start.maxWires()),
                rates.values().stream().filter(r -> r.made > 0 || r.wanted > 0).sorted(Comparator.comparing((Rate r) -> r.missing() == 0).thenComparing(r -> r.thing.name().getString())).toList(),
                groups.values().stream().sorted(Comparator.comparing((Group g) -> !g.isBad()).thenComparing(Group::busy).thenComparing(g -> g.name.getString())).toList(),
                history(poles, true), history(poles, false));
    }

    /** FE per tick that came into the line, or left it, in each finished step of the graph, oldest first. */
    private static List<Integer> history(List<PowerPoleBlockEntity> poles, boolean made) {
        long now = poles.getFirst().getLevel().getGameTime() / PowerPoleBlockEntity.STEP;
        List<Integer> steps = new ArrayList<>();
        for (long step = now - PowerPoleBlockEntity.STEPS + 1; step < now; step++) {
            long sum = 0;
            for (PowerPoleBlockEntity pole : poles) sum += pole.inStep(step, made);
            steps.add((int) (sum / PowerPoleBlockEntity.STEP));
        }
        return steps;
    }

    /** A machine's frame stands for the machine. */
    public static @Nullable BlockEntity building(Level level, BlockPos pos) {
        if (!level.isLoaded(pos)) return null;
        BlockEntity be = level.getBlockEntity(pos);
        return be instanceof MachineFrameBlockEntity frame && level.isLoaded(frame.controllerPos) ? level.getBlockEntity(frame.controllerPos) : be;
    }
}
