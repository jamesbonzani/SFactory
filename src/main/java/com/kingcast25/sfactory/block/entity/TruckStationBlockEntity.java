package com.kingcast25.sfactory.block.entity;

import com.kingcast25.sfactory.block.TruckStationBlock;
import com.kingcast25.sfactory.entity.Truck;
import com.kingcast25.sfactory.entity.TruckTransit;
import com.kingcast25.sfactory.init.ModBlockEntities;
import com.kingcast25.sfactory.item.ChainsawItem;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.Container;
import net.minecraft.world.item.ItemStack;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.HopperBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;

import java.util.function.Consumer;

/** A Storage Container that fills or empties the trucks beside it, or puts the fuel in it into their tanks. With a redstone signal it keeps them there. */
public class TruckStationBlockEntity extends StorageContainerBlockEntity {

    /** Items moved to or from each truck in a tick. */
    public static final int PER_TICK = 16;
    /** How far from the station a truck may be, sideways. */
    private static final double REACH = 2.5;

    public TruckStationBlockEntity(BlockPos pos, BlockState state) { super(ModBlockEntities.TRUCK_STATION.get(), pos, state); }

    public static void serverTick(Level level, BlockPos pos, BlockState state, TruckStationBlockEntity station) {
        boolean unloading = state.getValue(TruckStationBlock.UNLOADING);
        boolean powered = level.hasNeighborSignal(pos);
        Consumer<Truck> serve = truck -> {
            if (powered) truck.hold();
            if (state.getValue(TruckStationBlock.REFUELING)) {
                truck.setFuel(station.refuel((ServerLevel) level, truck.fuel()));
                truck.setRefuelStop(pos);
            }
            else if (move(unloading ? truck : station, unloading ? station : truck, PER_TICK) > 0) truck.hold();
        };
        level.getEntitiesOfClass(Truck.class, area(pos)).forEach(serve);
        TruckTransit.at((ServerLevel) level, area(pos), serve);
        if (unloading) StorageContainerBlockEntity.serverTick(level, pos, state, station); // onto the belt at the front
    }

    /** A truck that touches this is served. */
    public static AABB area(BlockPos pos) { return new AABB(pos).inflate(REACH, 1, REACH); }

    /** Fills a tank that has {@code tank} in it, and says what it has then. */
    public int refuel(ServerLevel level, int tank) {
        for (int slot = 0; slot < getContainerSize(); slot++) {
            ItemStack fuel = getItem(slot);
            if (fuel.isEmpty() || fuel.getCraftingRemainder() != null) continue; // a lava bucket's bucket would be lost
            int used = Truck.fits(level, fuel, tank);
            tank += used * ChainsawItem.burnTime(level, fuel);
            removeItem(slot, used);
        }
        return tank;
    }

    /** Moves up to {@code most} items, the first ones that fit, and says how many. */
    static int move(Container from, Container to, int most) {
        int wanted = most;
        for (int slot = 0; slot < from.getContainerSize() && most > 0; slot++) {
            ItemStack stack = from.getItem(slot);
            if (stack.isEmpty()) continue;
            ItemStack part = stack.copyWithCount(Math.min(most, stack.getCount()));
            int moved = part.getCount() - HopperBlockEntity.addItem(from, to, part, null).getCount();
            if (moved > 0) {
                from.removeItem(slot, moved);
                most -= moved;
            }
        }
        return wanted - most;
    }

    @Override
    protected Component getDefaultName() { return Component.translatable("block.sfactory.truck_station"); }
}
