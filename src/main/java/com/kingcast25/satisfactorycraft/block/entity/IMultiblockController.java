package com.kingcast25.satisfactorycraft.block.entity;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.transfer.energy.SimpleEnergyHandler;
import org.jetbrains.annotations.Nullable;

/**
 * Common interface for multiblock controller block entities (Smelter, Constructor, etc.).
 * Allows MachineFrameBlockEntity to interact with any controller type without casting.
 */
public interface IMultiblockController extends MenuProvider {

    boolean isFormed();

    void disassemble(Level level);

    /** Returns the machine's inventory (slot 0 = first input, slot 1 = output). */
    SimpleContainer getInventory();

    /**
     * Returns this machine's energy handler so that adjacent MachineFrameBlockEntity blocks
     * can expose it as a capability, allowing power poles to deliver FE through any frame block.
     */
    @Nullable
    default SimpleEnergyHandler getEnergyHandler() { return null; }

    /**
     * Server-side: write any extra data into the menu-open packet after the BlockPos.
     * Override in concrete controllers that need to push data to the client (e.g. recipe lists).
     */
    default void writeMenuOpenData(FriendlyByteBuf buf, Level level) {}
}
