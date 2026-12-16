package com.kingcast25.sfactory.block.entity;

import com.kingcast25.sfactory.block.TruckStationBlock;
import com.kingcast25.sfactory.entity.Truck;
import com.kingcast25.sfactory.init.ModBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.Container;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.HopperBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;

/** A Storage Container that fills or empties the trucks beside it. */
public class TruckStationBlockEntity extends StorageContainerBlockEntity {

    /** Items moved to or from each truck in a tick. */
    public static final int PER_TICK = 16;
    /** How far from the station a truck's middle may be, sideways. */
    private static final double REACH = 2.5;

    public TruckStationBlockEntity(BlockPos pos, BlockState state) { super(ModBlockEntities.TRUCK_STATION.get(), pos, state); }

    public static void serverTick(Level level, BlockPos pos, BlockState state, TruckStationBlockEntity station) {
        boolean unloading = state.getValue(TruckStationBlock.UNLOADING);
        for (Truck truck : level.getEntitiesOfClass(Truck.class, new AABB(pos).inflate(REACH, 1, REACH))) {
            if (move(unloading ? truck : station, unloading ? station : truck, PER_TICK) > 0) truck.hold();
        }
        if (unloading) StorageContainerBlockEntity.serverTick(level, pos, state, station); // onto the belt at the front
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
