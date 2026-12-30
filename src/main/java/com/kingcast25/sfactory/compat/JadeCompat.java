package com.kingcast25.sfactory.compat;

import com.kingcast25.sfactory.block.BreakerBlock;
import com.kingcast25.sfactory.block.entity.BreakerBlockEntity;
import net.minecraft.world.item.ItemStack;
import com.kingcast25.sfactory.block.MarketBlock;
import com.kingcast25.sfactory.block.PowerInterfaceBlock;
import com.kingcast25.sfactory.block.entity.PowerInterfaceBlockEntity;
import com.kingcast25.sfactory.block.CreeperRepellerBlock;
import com.kingcast25.sfactory.block.entity.CreeperRepellerBlockEntity;
import com.kingcast25.sfactory.block.FactoryBeaconBlock;
import com.kingcast25.sfactory.block.entity.MarketBlockEntity;
import com.kingcast25.sfactory.block.entity.FactoryBeaconBlockEntity;
import com.kingcast25.sfactory.block.DimensionalStorageBlock;
import com.kingcast25.sfactory.block.LinkBlock;
import com.kingcast25.sfactory.block.entity.DimensionalStorageBlockEntity;
import com.kingcast25.sfactory.block.entity.LinkEnd;
import com.kingcast25.sfactory.block.entity.LinkBlockEntity;
import com.kingcast25.sfactory.block.entity.PowerLinkBlockEntity;
import com.kingcast25.sfactory.block.entity.HypertubeGateBlockEntity;
import net.minecraft.server.level.ServerLevel;
import com.kingcast25.sfactory.SFactory;
import com.kingcast25.sfactory.block.AbstractPipeBlock;
import com.kingcast25.sfactory.block.MachineFrameBlock;
import com.kingcast25.sfactory.block.MinerBlock;
import com.kingcast25.sfactory.block.entity.Clock;
import com.kingcast25.sfactory.block.entity.MachineFrameBlockEntity;
import com.kingcast25.sfactory.block.entity.MinerBlockEntity;
import com.kingcast25.sfactory.block.entity.PipeBlockEntity;
import com.kingcast25.sfactory.block.entity.multiblock.AbstractMultiblockControllerBE;
import com.kingcast25.sfactory.block.entity.multiblock.MultiblockBE;
import com.kingcast25.sfactory.block.multiblock.AbstractMultiblockControllerBlock;
import com.kingcast25.sfactory.fluid.PipeNetworks;
import com.kingcast25.sfactory.recipe.RecipeInfo;
import net.minecraft.ChatFormatting;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.ComponentSerialization;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.block.entity.BlockEntity;
import snownee.jade.api.BlockAccessor;
import snownee.jade.api.IBlockComponentProvider;
import snownee.jade.api.ITooltip;
import snownee.jade.api.IWailaClientRegistration;
import snownee.jade.api.IWailaCommonRegistration;
import snownee.jade.api.IWailaPlugin;
import snownee.jade.api.StreamServerDataProvider;
import snownee.jade.api.WailaPlugin;
import snownee.jade.api.config.IPluginConfig;

import java.util.ArrayList;
import java.util.List;

/** What Jade says about a machine, miner or pipe. It shows power and tanks by itself. */
@WailaPlugin
public class JadeCompat implements IWailaPlugin {

    private static final Identifier ID = Identifier.fromNamespaceAndPath(SFactory.MODID, "status");
    /** Jade keeps one per id, so every block has to share them. */
    private static final Status STATUS = new Status();
    private static final Tooltip TOOLTIP = new Tooltip();

    @Override
    public void register(IWailaCommonRegistration registration) {
        for (Class<?> type : List.of(MultiblockBE.class, MachineFrameBlockEntity.class, MinerBlockEntity.class, PipeBlockEntity.class,
                LinkBlockEntity.class, PowerLinkBlockEntity.class, PowerInterfaceBlockEntity.class, HypertubeGateBlockEntity.class, DimensionalStorageBlockEntity.class,
                FactoryBeaconBlockEntity.class, CreeperRepellerBlockEntity.class, BreakerBlockEntity.class, MarketBlockEntity.class)) {
            registration.registerBlockDataProvider(STATUS, type);
        }
    }

    @Override
    public void registerClient(IWailaClientRegistration registration) {
        for (var type : List.of(AbstractMultiblockControllerBlock.class, MachineFrameBlock.class, MinerBlock.class, AbstractPipeBlock.class, LinkBlock.class, DimensionalStorageBlock.class,
                FactoryBeaconBlock.class, CreeperRepellerBlock.class, BreakerBlock.class, MarketBlock.class, PowerInterfaceBlock.class)) {
            registration.registerBlockComponent(TOOLTIP, type);
        }
    }

    private static class Status implements StreamServerDataProvider<BlockAccessor, List<Component>> {

        @Override
        public Identifier getUid() { return ID; }

        @Override
        public List<Component> streamData(BlockAccessor accessor) {
            BlockEntity be = accessor.getBlockEntity();
            List<Component> lines = new ArrayList<>();
            if (be instanceof MachineFrameBlockEntity frame && accessor.getLevel().getBlockEntity(frame.controllerPos) instanceof MultiblockBE building) {
                lines.add(building.getDisplayName()); // the player sees the machine, not its frames
                be = building;
            }
            if (be instanceof LinkEnd) lines.add(LinkBlock.describe((ServerLevel) accessor.getLevel(), be.getBlockPos()));
            if (be instanceof DimensionalStorageBlockEntity storage && storage.problem() != null) lines.add(Component.literal(storage.problem()).withStyle(ChatFormatting.RED));
            if (be instanceof FactoryBeaconBlockEntity beacon) lines.add(Component.literal(beacon.describe()).withStyle(beacon.problem() == null ? ChatFormatting.GRAY : ChatFormatting.RED));
            if (be instanceof BreakerBlockEntity breaker) lines.add(breaker.describe());
            if (be instanceof CreeperRepellerBlockEntity repeller) lines.add(repeller.describe().copy().withStyle(ChatFormatting.GRAY));
            if (be instanceof MarketBlockEntity market) {
                if (market.buying() != null) lines.add(Component.literal("Buys ").append(new ItemStack(market.buying()).getHoverName()));
                if (market.problem() != MarketBlockEntity.Problem.NONE) lines.add(Component.literal(market.problem().text).withStyle(ChatFormatting.RED));
            }
            if (be instanceof PowerInterfaceBlockEntity power) lines.add(power.describe());
            if (be instanceof PipeBlockEntity pipe) lines.add(PipeNetworks.describe(pipe));
            if (be instanceof MinerBlockEntity miner) lines.add(Component.literal(RecipeInfo.withUnit(1200.0 * miner.clock().speed() / Clock.NORMAL / miner.containerData.get(1), false)));
            if (be instanceof AbstractMultiblockControllerBE machine) {
                RecipeInfo making = machine.making();
                if (making != null) {
                    int count = making.resultStack().getCount();
                    Component name = count > 0 ? making.resultStack().getHoverName() : making.fluidOut().getHoverName();
                    String rate = count > 0 ? making.resultRate() + RecipeInfo.unit(false) : making.fluidRate(making.fluidOut().getAmount()) + RecipeInfo.unit(true);
                    lines.add(Component.literal("Makes ").append(name).append(", " + rate));
                }
                String problem = machine.problem();
                if (problem != null) lines.add(Component.literal(problem).withStyle(ChatFormatting.RED));
            }
            if (be instanceof Clock.Owner owner && owner.clock().speed() != Clock.NORMAL) lines.add(Component.literal("Runs at " + RecipeInfo.rounded(owner.clock().speed() / 100.0, 100) + "%"));
            return lines;
        }

        @Override
        public StreamCodec<RegistryFriendlyByteBuf, List<Component>> streamCodec() {
            return ComponentSerialization.STREAM_CODEC.apply(ByteBufCodecs.list());
        }
    }

    private static class Tooltip implements IBlockComponentProvider {

        @Override
        public Identifier getUid() { return ID; }

        @Override
        public void appendTooltip(ITooltip tooltip, BlockAccessor accessor, IPluginConfig config) {
            STATUS.decodeFromData(accessor).ifPresent(tooltip::addAll);
        }
    }
}
