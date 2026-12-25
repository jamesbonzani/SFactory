package com.kingcast25.sfactory.block.entity;

import com.kingcast25.sfactory.Config;
import com.kingcast25.sfactory.block.PoweredBookshelfBlock;
import com.kingcast25.sfactory.init.ModBlockEntities;
import com.kingcast25.sfactory.init.ModItems;
import com.kingcast25.sfactory.world.Overview;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;

/** Uses the power; what it is worth is in the block. */
public class PoweredBookshelfBlockEntity extends BlockEntity implements Monitored {

    public static final int POWER = 20;

    public final PowerBuffer energyCap = new PowerBuffer(this::setChanged);
    private final Running running = new Running();

    public PoweredBookshelfBlockEntity(BlockPos pos, BlockState state) { super(ModBlockEntities.POWERED_BOOKSHELF.get(), pos, state); }

    @Override
    public Running running() { return running; }

    @Override
    public int mostPower() { return Config.powerUse(POWER); }

    @Override
    public List<Overview.Flow> flows() { return List.of(); }

    @Override
    public Component getDisplayName() { return getBlockState().getBlock().getName(); }

    public static void serverTick(Level level, BlockPos pos, BlockState state, PoweredBookshelfBlockEntity be) {
        int power = Config.powerUse(POWER);
        be.energyCap.fit(power);
        Transfer.pullEnergy(level, pos, be.energyCap);
        boolean powered = be.energyCap.getAmountAsInt() >= power;
        if (powered) be.energyCap.set(be.energyCap.getAmountAsInt() - power);
        be.running.tick(level, pos, state, powered ? null : Running.Stop.NO_POWER);
    }

    @Override
    public void preRemoveSideEffects(BlockPos pos, BlockState state) {
        super.preRemoveSideEffects(pos, state);
        int shards = state.getValue(PoweredBookshelfBlock.SHARDS);
        if (shards > 0) Block.popResource(level, pos, new ItemStack(ModItems.POWER_SHARD.get(), shards));
    }

    @Override
    protected void saveAdditional(ValueOutput output) {
        super.saveAdditional(output);
        energyCap.serialize(output);
    }

    @Override
    protected void loadAdditional(ValueInput input) {
        super.loadAdditional(input);
        energyCap.deserialize(input);
    }
}
