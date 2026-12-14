package com.kingcast25.sfactory.block.entity;

import com.kingcast25.sfactory.block.ValveBlock;
import com.kingcast25.sfactory.fluid.PipeNetworks;
import com.kingcast25.sfactory.init.ModBlockEntities;
import com.kingcast25.sfactory.screen.ValveMenu;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;

public class ValveBlockEntity extends PipeBlockEntity implements MenuProvider {

    private int limit = super.flowPerMinute();

    public ValveBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.VALVE.get(), pos, state);
    }

    @Override
    public int flowPerMinute() { return isClosed() ? 0 : limit; }

    public int limit() { return limit; }

    /** Whether redstone closes it. */
    public boolean isClosed() { return getBlockState().getValue(ValveBlock.POWERED); }

    public void setLimit(int buckets) {
        limit = Mth.clamp(buckets, 0, super.flowPerMinute());
        setChanged();
        PipeNetworks.changed(this);
    }

    @Override
    public Component getDisplayName() { return getBlockState().getBlock().getName(); }

    @Override
    public AbstractContainerMenu createMenu(int id, Inventory playerInv, Player player) { return new ValveMenu(id, this); }

    @Override
    protected void saveAdditional(ValueOutput output) {
        super.saveAdditional(output);
        output.putInt("limit", limit);
    }

    @Override
    protected void loadAdditional(ValueInput input) {
        super.loadAdditional(input);
        limit = input.getIntOr("limit", super.flowPerMinute());
    }
}
