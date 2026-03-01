package com.kingcast25.satisfactorycraft.init;

import com.kingcast25.satisfactorycraft.SatisfactoryCraft;
import com.kingcast25.satisfactorycraft.block.entity.ConveyorBlockEntity;
import com.kingcast25.satisfactorycraft.block.entity.MinerBlockEntity;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

import java.util.Set;

public class ModBlockEntities {

    public static final DeferredRegister<BlockEntityType<?>> BLOCK_ENTITY_TYPES =
            DeferredRegister.create(Registries.BLOCK_ENTITY_TYPE, SatisfactoryCraft.MODID);

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<MinerBlockEntity>> MINER =
            BLOCK_ENTITY_TYPES.register("miner", () ->
                    new BlockEntityType<>(MinerBlockEntity::new, Set.of(ModBlocks.MINER_MK1.get())));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<ConveyorBlockEntity>> CONVEYOR =
            BLOCK_ENTITY_TYPES.register("conveyor", () ->
                    new BlockEntityType<>(ConveyorBlockEntity::new,
                            Set.of(ModBlocks.CONVEYOR_MK1.get(), ModBlocks.CONVEYOR_MK2.get())));
}
