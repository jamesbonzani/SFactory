package com.kingcast25.satisfactorycraft.block;

import com.kingcast25.satisfactorycraft.world.Purity;
import net.minecraft.core.BlockPos;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.phys.BlockHitResult;

/**
 * An infinite resource node, analogous to resource nodes in Satisfactory.
 *
 * Unlike regular ore blocks, resource nodes:
 * - Cannot be productively mined by hand (no loot table = drops nothing)
 * - Require a Miner machine placed on them to extract resources
 * - Are infinite — the Miner produces items indefinitely
 * - Have a PURITY blockstate (IMPURE / NORMAL / PURE) that the Miner reads
 *   to determine its extraction rate (0.5x / 1.0x / 2.0x base rate)
 *
 * Purity is set during world generation via the blockstate's Properties field
 * in the ConfiguredFeature JSON.
 */
public class ResourceNodeBlock extends Block {

    public static final EnumProperty<Purity> PURITY =
            EnumProperty.create("purity", Purity.class);

    public ResourceNodeBlock(BlockBehaviour.Properties properties) {
        super(properties);
        this.registerDefaultState(this.stateDefinition.any().setValue(PURITY, Purity.NORMAL));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(PURITY);
    }

    /** Empty-handed click: the patches look alike, so say how rich this one is. */
    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (!player.getMainHandItem().isEmpty()) return InteractionResult.PASS;
        if (!level.isClientSide()) {
            String purity = state.getValue(PURITY).getSerializedName();
            player.sendOverlayMessage(getName().append(": " + purity + ", miners run at " + (int) (getExtractionMultiplier(state) * 100) + "%"));
        }
        return InteractionResult.SUCCESS;
    }

    /** Returns the extraction rate multiplier for the Miner machine to use. */
    public float getExtractionMultiplier(BlockState state) {
        return state.getValue(PURITY).getExtractionMultiplier();
    }
}
