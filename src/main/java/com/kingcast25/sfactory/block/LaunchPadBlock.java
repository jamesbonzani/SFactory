package com.kingcast25.sfactory.block;

import com.kingcast25.sfactory.block.entity.LaunchPadBlockEntity;
import com.kingcast25.sfactory.block.multiblock.GeneratorBlock;
import com.kingcast25.sfactory.client.renderer.LaunchEffects;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;

/** The middle of the pad that the rocket stands on. */
public class LaunchPadBlock extends GeneratorBlock {

    public LaunchPadBlock(Properties props) { super(props, MultiblockTemplates.LAUNCH_PAD, MachineTier.ALUMINUM, LaunchPadBlockEntity::new); }

    @Override
    public @Nullable <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
        return level.isClientSide() ? (l, pos, s, be) -> LaunchEffects.tick(l, (LaunchPadBlockEntity) be) : super.getTicker(level, state, type);
    }
}
