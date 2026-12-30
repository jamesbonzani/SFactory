package com.kingcast25.sfactory.block.entity;

import com.kingcast25.sfactory.block.entity.multiblock.AbstractGeneratorBE;
import com.kingcast25.sfactory.init.ModBlockEntities;
import com.kingcast25.sfactory.block.MachineFrameBlock;
import com.kingcast25.sfactory.block.MultiblockTemplate;
import com.kingcast25.sfactory.block.multiblock.AbstractMultiblockControllerBlock;
import com.kingcast25.sfactory.init.ModFluids;
import com.kingcast25.sfactory.init.ModItems;
import com.kingcast25.sfactory.screen.NuclearPowerPlantMenu;
import com.kingcast25.sfactory.world.Overview;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.transfer.fluid.FluidResource;
import net.neoforged.neoforge.transfer.fluid.FluidStacksResourceHandler;
import net.neoforged.neoforge.transfer.transaction.TransactionContext;
import org.jspecify.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Stream;

/**
 * Burns Uranium or Plutonium Fuel Rods with a lot of water, and stops when nothing takes its waste away.
 * It makes power or, once switched to that, as much steam as it takes water, for Steam Turbines.
 */
public class NuclearPowerPlantBlockEntity extends AbstractGeneratorBE {

    public static final int FE_PER_TICK = 12_500;
    /** Five minutes, for uranium. */
    public static final int ROD_TICKS = 6_000;
    public static final int WASTE_PER_ROD = 10;
    /** 240 buckets per minute. */
    public static final int WATER_PER_TICK = 200;
    private static final int FUEL = 0, WASTE = 1;
    private static final int MAX_WATER = 4_000;

    /** What it burns. Both leave {@link #WASTE_PER_ROD} waste, but not of the same kind, so the old waste has to go first. */
    private enum Rod {
        URANIUM(ModItems.URANIUM_FUEL_ROD, ModItems.URANIUM_WASTE, ROD_TICKS), PLUTONIUM(ModItems.PLUTONIUM_FUEL_ROD, ModItems.PLUTONIUM_WASTE, 2 * ROD_TICKS);

        final ItemLike item, waste;
        final int ticks;

        Rod(ItemLike item, ItemLike waste, int ticks) {
            this.item = item;
            this.waste = waste;
            this.ticks = ticks;
        }

        static @Nullable Rod of(ItemStack stack) { return Stream.of(values()).filter(rod -> stack.is(rod.item.asItem())).findFirst().orElse(null); }
    }

    public static boolean isRod(ItemStack stack) { return Rod.of(stack) != null; }

    /** Takes water in and gives nothing back. */
    public final FluidStacksResourceHandler fluidCap = new FluidStacksResourceHandler(1, MAX_WATER) {
        @Override public boolean isValid(int index, FluidResource resource) { return resource.getFluid() == Fluids.WATER; }
        @Override public int extract(int index, FluidResource resource, int amount, TransactionContext transaction) { return 0; }
        @Override protected void onContentsChanged(int index, FluidStack previousContents) { setChanged(); }
    };

    /** Holds steam, also after a switch back to power, until something takes it. */
    public final FluidStacksResourceHandler steamCap = SteamTurbineBlockEntity.outlet(MAX_WATER, this::setChanged);

    /** Ticks left of the rod inside, and which kind that is or was. */
    private int burnTime;
    private Rod burning = Rod.URANIUM;
    private boolean steam;

    public static final int DATA = 8;
    /** Numbers are sent as 16 bits, so the power in tens. */
    public final ContainerData containerData = new ContainerData() {
        @Override public int get(int i) {
            return switch (i) {
                case 0 -> burnTime;
                case 1 -> energyCap.getAmountAsInt() / 10;
                case 2 -> energyCap.getCapacityAsInt() / 10;
                case 3 -> fluidCap.getAmountAsInt(0);
                case 4 -> MAX_WATER;
                case 5 -> burning.ticks;
                case 6 -> steam ? 1 : 0;
                default -> steamCap.getAmountAsInt(0);
            };
        }
        @Override public void set(int i, int v) {}
        @Override public int getCount() { return DATA; }
    };

    public NuclearPowerPlantBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.NUCLEAR_POWER_PLANT.get(), pos, state, 2, FE_PER_TICK, 100_000);
    }

    @Override
    protected boolean accepts(int slot, ItemStack stack) { return slot == FUEL && isRod(stack); }

    @Override
    public int outputSlot() { return WASTE; }

    @Override
    public @Nullable FluidStacksResourceHandler tank(boolean output) { return output ? steamCap : fluidCap; }

    /** Between power and steam. */
    public void toggleSteam() {
        steam = !steam;
        // plants from before there was steam have no port for it
        AbstractMultiblockControllerBlock block = (AbstractMultiblockControllerBlock) getBlockState().getBlock();
        for (MultiblockTemplate.WorldEntry entry : block.getTemplate(getBlockState()).getWorldEntries(worldPosition, getBlockState().getValue(AbstractMultiblockControllerBlock.FACING))) {
            BlockState frame = level.getBlockState(entry.pos());
            if (entry.role() == MultiblockTemplate.BlockRole.FLUID_OUT && frame.hasProperty(MachineFrameBlock.PORT_TYPE)) {
                level.setBlockAndUpdate(entry.pos(), frame.setValue(MachineFrameBlock.PORT_TYPE, MachineFrameBlock.PortType.FLUID_OUT));
            }
        }
        setChanged();
    }

    @Override
    protected boolean hasRoom() { return steam ? steamCap.getAmountAsInt(0) + WATER_PER_TICK <= MAX_WATER : super.hasRoom(); }

    @Override
    protected void store() {
        if (steam) steamCap.set(0, FluidResource.of(ModFluids.STEAM.get()), steamCap.getAmountAsInt(0) + WATER_PER_TICK);
        else super.store();
    }

    @Override
    protected int made() { return steam ? 0 : super.made(); }

    /** Whether the waste of the rod inside, or else of the next one, finds no room. */
    private boolean isFull() {
        ItemStack waste = inventory.getItem(WASTE);
        Rod rod = burnTime > 0 ? burning : Rod.of(inventory.getItem(FUEL));
        return waste.getCount() >= waste.getMaxStackSize() || !waste.isEmpty() && rod != null && !waste.is(rod.waste.asItem());
    }

    @Override
    protected Running.@Nullable Stop lacking() {
        return isFull() ? Running.Stop.NO_ROOM : fluidCap.getAmountAsInt(0) < WATER_PER_TICK ? Running.Stop.WATER : burnTime > 0 ? null : Running.Stop.FUEL;
    }

    @Override
    protected List<Overview.Flow> burned() {
        double rods = 1200.0 / burning.ticks;
        List<Overview.Flow> flows = new ArrayList<>(List.of(Overview.Flow.of(new ItemStack(burning.item), -rods), Overview.Flow.of(new ItemStack(burning.waste), rods * WASTE_PER_ROD),
                Overview.Flow.of(new FluidStack(Fluids.WATER, 1), -WATER_PER_TICK * 1200)));
        if (steam) flows.add(Overview.Flow.of(new FluidStack(ModFluids.STEAM.get(), 1), WATER_PER_TICK * 1200));
        return flows;
    }

    @Override
    protected boolean burn() {
        // the reaction waits while there is too little water, no room for waste or nothing uses the power or steam
        int water = fluidCap.getAmountAsInt(0);
        if (isFull() || water < WATER_PER_TICK || !hasRoom()) return burnTime > 0;
        if (burnTime == 0) {
            ItemStack rod = inventory.getItem(FUEL);
            if (!accepts(FUEL, rod)) return false;
            burning = Rod.of(rod);
            rod.shrink(1);
            burnTime = burning.ticks;
        }
        burnTime--;
        fluidCap.set(0, water == WATER_PER_TICK ? FluidResource.EMPTY : FluidResource.of(Fluids.WATER), water - WATER_PER_TICK);
        makePower();
        if (burnTime % (burning.ticks / WASTE_PER_ROD) == 0) {
            ItemStack waste = inventory.getItem(WASTE);
            if (waste.isEmpty()) inventory.setItem(WASTE, new ItemStack(burning.waste));
            else waste.grow(1);
        }
        setChanged();
        return true;
    }

    @Override
    public AbstractContainerMenu createMenu(int id, Inventory playerInv, Player player) {
        return new NuclearPowerPlantMenu(id, playerInv, worldPosition, inventory, containerData);
    }

    @Override
    protected void saveAdditional(ValueOutput output) {
        super.saveAdditional(output);
        output.putInt("burn_time", burnTime);
        output.putInt("water_amount", fluidCap.getAmountAsInt(0));
        output.putInt("steam_amount", steamCap.getAmountAsInt(0));
        output.putBoolean("plutonium", burning == Rod.PLUTONIUM);
        output.putBoolean("steam", steam);
    }

    @Override
    protected void loadAdditional(ValueInput input) {
        super.loadAdditional(input);
        burnTime = input.getIntOr("burn_time", 0);
        int water = Math.min(input.getIntOr("water_amount", 0), MAX_WATER);
        fluidCap.set(0, water > 0 ? FluidResource.of(Fluids.WATER) : FluidResource.EMPTY, water);
        int kept = Math.min(input.getIntOr("steam_amount", 0), MAX_WATER);
        steamCap.set(0, kept > 0 ? FluidResource.of(ModFluids.STEAM.get()) : FluidResource.EMPTY, kept);
        burning = input.getBooleanOr("plutonium", false) ? Rod.PLUTONIUM : Rod.URANIUM;
        steam = input.getBooleanOr("steam", false);
    }
}
