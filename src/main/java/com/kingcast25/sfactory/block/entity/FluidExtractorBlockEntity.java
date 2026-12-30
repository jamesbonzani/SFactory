package com.kingcast25.sfactory.block.entity;

import java.util.List;
import com.kingcast25.sfactory.world.Overview;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.block.entity.BlockEntityType;
import com.kingcast25.sfactory.init.ModBlockEntities;
import com.kingcast25.sfactory.screen.FluidExtractorMenu;
import com.kingcast25.sfactory.block.FluidExtractorBlock;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.transfer.ResourceHandler;
import net.neoforged.neoforge.transfer.ResourceHandlerUtil;
import net.neoforged.neoforge.transfer.fluid.FluidResource;
import net.neoforged.neoforge.transfer.fluid.FluidStacksResourceHandler;
import net.neoforged.neoforge.transfer.transaction.Transaction;
import net.neoforged.neoforge.transfer.transaction.TransactionContext;

/** Pumps up 120 buckets of water per minute (480 with Mk.2) while it has power and enough water around it. */
public class FluidExtractorBlockEntity extends BlockEntity implements MenuProvider, Clock.Owner, Monitored {

    /** Of a Mk.1, and of an Oil Extractor on a normal node. */
    public static final int FLUID_PER_TICK = 100;
    public static final int SOURCES_NEEDED = 2;
    public static final int MAX_FLUID      = 1_000;

    public final PowerBuffer energyCap = new PowerBuffer(this::setChanged);

    public final FluidStacksResourceHandler fluidCap = new FluidStacksResourceHandler(1, MAX_FLUID) {
        @Override
        public boolean isValid(int index, FluidResource resource) {
            return resource.getFluid() == fluid();
        }
        @Override
        public int insert(int index, FluidResource resource, int amount, TransactionContext transaction) { return 0; }
        @Override
        protected void onContentsChanged(int index, FluidStack previousContents) { setChanged(); }
    };

    private final Clock clock = new Clock(this::setChanged);
    private final Running running = new Running();

    /** What {@link #lookAround} found last. */
    protected int found = 0;

    public final ContainerData containerData = new ContainerData() {
        @Override public int get(int i) {
            return switch (i) {
                case 0 -> fluidCap.getAmountAsInt(0);
                case 1 -> MAX_FLUID;
                case 2 -> energyCap.getAmountAsInt();
                case 3 -> energyCap.getCapacityAsInt();
                case 4 -> found;
                default -> 0;
            };
        }
        @Override public void set(int i, int v) {
            switch (i) {
                case 0 -> {
                    if (v <= 0) fluidCap.set(0, FluidResource.EMPTY, 0);
                    else fluidCap.set(0, FluidResource.of(fluid()), Math.min(v, MAX_FLUID));
                }
                case 2 -> energyCap.set(v);
                case 4 -> found = v;
            }
        }
        @Override public int getCount() { return 5; }
    };

    public FluidExtractorBlockEntity(BlockPos pos, BlockState state) {
        this(ModBlockEntities.FLUID_EXTRACTOR.get(), pos, state);
    }

    protected FluidExtractorBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    @Override
    public Clock clock() { return clock; }

    @Override
    public Running running() { return running; }

    @Override
    public int mostPower() { return clock.power(powerPerTick()); }

    @Override
    public List<Overview.Flow> flows() { return List.of(Overview.Flow.of(new FluidStack(fluid(), 1), 1200.0 * perTick() * clock.speed() / Clock.NORMAL)); }

    /** Why there is nothing to pump. */
    protected Running.Stop noSource() { return Running.Stop.NO_SOURCES; }

    @Override
    public void preRemoveSideEffects(BlockPos pos, BlockState state) {
        super.preRemoveSideEffects(pos, state);
        clock.drop(level, pos);
    }

    protected Fluid fluid() { return Fluids.WATER; }

    private int powerPerTick() { return ((FluidExtractorBlock) getBlockState().getBlock()).powerPerTick; }

    /** How many sources of water there are beside it and in the 3x3 below. Checked once a second, and shown on the screen. */
    protected int lookAround() {
        found = 0;
        for (Direction side : Direction.Plane.HORIZONTAL) countSource(worldPosition.relative(side));
        countSource(worldPosition.above());
        BlockPos.betweenClosed(worldPosition.offset(-1, -1, -1), worldPosition.offset(1, -1, 1)).forEach(this::countSource);
        return found;
    }

    /** Millibuckets at normal speed, as long as there is power. */
    protected int perTick() { return found >= SOURCES_NEEDED ? ((FluidExtractorBlock) getBlockState().getBlock()).fluidPerTick : 0; }

    private void countSource(BlockPos at) {
        if (level.isLoaded(at) && level.getFluidState(at).isSourceOfType(Fluids.WATER)) found++;
        level.getBlockEntity(at); // wakes up pipes from before they had block entities
    }

    public static void serverTick(Level level, BlockPos pos, BlockState state, FluidExtractorBlockEntity be) {
        boolean changed = false;
        int percent = 0;

        // Pull FE from adjacent energy sources (poles, generators)
        int power = be.clock.power(be.powerPerTick());
        be.energyCap.fit(power);
        Transfer.pullEnergy(level, pos, be.energyCap);

        if (level.getGameTime() % 20 == 0) be.found = be.lookAround();

        boolean stopped = level.hasNeighborSignal(pos);
        if (!stopped && be.energyCap.getAmountAsInt() >= power
                && be.perTick() > 0
                && be.fluidCap.getAmountAsInt(0) < MAX_FLUID) {
            be.energyCap.set(be.energyCap.getAmountAsInt() - power);
            int current = be.fluidCap.getAmountAsInt(0);
            int pumped = be.clock.work(be.perTick()), filled = Math.min(current + pumped, MAX_FLUID);
            percent = pumped == 0 ? 100 : 100 * (filled - current) / pumped;
            if (filled == 0) be.fluidCap.set(0, FluidResource.EMPTY, 0);
            else be.fluidCap.set(0, FluidResource.of(be.fluid()), filled);
            changed = true;
        }

        Running.Stop stop = stopped ? Running.Stop.REDSTONE : percent == 100 ? null : be.perTick() == 0 ? be.noSource()
                : changed || be.fluidCap.getAmountAsInt(0) >= MAX_FLUID ? Running.Stop.NO_ROOM : Running.Stop.NO_POWER;
        be.running.tick(level, pos, state, changed, percent, stop);
        // Pipes come and take the fluid themselves; anything else beside it gets it directly
        for (Direction side : Direction.values()) {
            if (be.fluidCap.getAmountAsInt(0) == 0) break;
            BlockPos beside = pos.relative(side);
            if (!level.isLoaded(beside) || level.getBlockEntity(beside) instanceof PipeBlockEntity) continue;
            ResourceHandler<FluidResource> tank = level.getCapability(Capabilities.Fluid.BLOCK, beside, side.getOpposite());
            if (tank == null) continue;
            try (Transaction tx = Transaction.openRoot()) {
                ResourceHandlerUtil.move(be.fluidCap, tank, fluid -> true, MAX_FLUID, tx);
                tx.commit();
            }
        }

        if (changed) be.setChanged();
    }

    // -------------------------------------------------------------------------
    // MenuProvider
    // -------------------------------------------------------------------------

    @Override
    public Component getDisplayName() {
        return getBlockState().getBlock().getName();
    }

    @Override
    public AbstractContainerMenu createMenu(int id, Inventory playerInv, Player player) {
        return new FluidExtractorMenu(id, playerInv, this.worldPosition, this.containerData);
    }

    // -------------------------------------------------------------------------
    // NBT
    // -------------------------------------------------------------------------

    @Override
    protected void saveAdditional(ValueOutput output) {
        super.saveAdditional(output);
        energyCap.serialize(output);
        clock.save(output);
        output.putInt("water_amount", fluidCap.getAmountAsInt(0));
    }

    @Override
    protected void loadAdditional(ValueInput input) {
        super.loadAdditional(input);
        energyCap.deserialize(input);
        clock.load(input);
        int water = input.getIntOr("water_amount", 0);
        if (water > 0) fluidCap.set(0, FluidResource.of(fluid()), Math.min(water, MAX_FLUID));
        else fluidCap.set(0, FluidResource.EMPTY, 0);
    }

    // -------------------------------------------------------------------------
    // Client sync
    // -------------------------------------------------------------------------

    @Override
    public ClientboundBlockEntityDataPacket getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }

    @Override
    public CompoundTag getUpdateTag(HolderLookup.Provider registries) {
        return saveCustomOnly(registries);
    }

    @Override
    public void handleUpdateTag(ValueInput input) {
        loadAdditional(input);
    }
}
