package com.kingcast25.sfactory.init;

import com.kingcast25.sfactory.SFactory;
import net.minecraft.core.registries.Registries;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.item.BucketItem;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.LiquidBlock;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.FlowingFluid;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.material.PushReaction;
import net.neoforged.neoforge.common.SoundActions;
import net.neoforged.neoforge.fluids.BaseFlowingFluid;
import net.neoforged.neoforge.fluids.FluidType;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.NeoForgeRegistries;

import java.util.List;

/** Crude oil and what the Refinery makes. Each has a source and a flowing fluid, a block and a bucket. */
public class ModFluids {

    public static final DeferredRegister<FluidType> FLUID_TYPES = DeferredRegister.create(NeoForgeRegistries.Keys.FLUID_TYPES, SFactory.MODID);
    public static final DeferredRegister<Fluid> FLUIDS = DeferredRegister.create(Registries.FLUID, SFactory.MODID);

    /** {@code color} tints the shared pale texture, also in pipes, buffers and buckets. */
    public record Oil(int color, DeferredHolder<Fluid, FlowingFluid> still, DeferredHolder<Fluid, FlowingFluid> flowing,
                      DeferredBlock<LiquidBlock> block, DeferredItem<BucketItem> bucket) {
        public Fluid get() { return still.get(); }
    }

    public static final Oil CRUDE_OIL = register("crude_oil", 0xFF46323E, MapColor.COLOR_BLACK, 3000);
    public static final Oil HEAVY_OIL_RESIDUE = register("heavy_oil_residue", 0xFF9A48A8, MapColor.COLOR_PURPLE, 4000);
    public static final Oil FUEL = register("fuel", 0xFFF0A020, MapColor.COLOR_ORANGE, 1000);
    public static final Oil TURBOFUEL = register("turbofuel", 0xFFE03A28, MapColor.COLOR_RED, 1000);
    public static final Oil ALUMINA_SOLUTION = register("alumina_solution", 0xFFD3E3EA, MapColor.ICE, 1500);

    /** What a Nuclear Power Plant can make instead of power. It has no bucket and no block, so it only exists in pipes and tanks. */
    public static final DeferredHolder<Fluid, FlowingFluid> STEAM, FLOWING_STEAM;
    public static final int STEAM_COLOR = 0xFFF2F6F8;

    static {
        var type = FLUID_TYPES.register("steam", () -> new FluidType(FluidType.Properties.create().descriptionId("block.sfactory.steam").density(-100).temperature(600)));
        BaseFlowingFluid.Properties props = new BaseFlowingFluid.Properties(type, () -> steam(true), () -> steam(false));
        STEAM = FLUIDS.register("steam", () -> new BaseFlowingFluid.Source(props));
        FLOWING_STEAM = FLUIDS.register("flowing_steam", () -> new BaseFlowingFluid.Flowing(props));
    }

    private static Fluid steam(boolean still) { return (still ? STEAM : FLOWING_STEAM).get(); }

    public static final List<Oil> ALL = List.of(CRUDE_OIL, HEAVY_OIL_RESIDUE, FUEL, TURBOFUEL, ALUMINA_SOLUTION);

    /** Thicker fluids (water is 1000) spread more slowly and less far. */
    private static Oil register(String name, int color, MapColor mapColor, int viscosity) {
        boolean thick = viscosity > 1000;
        var type = FLUID_TYPES.register(name, () -> new FluidType(FluidType.Properties.create()
                .descriptionId("block.sfactory." + name).density(900).viscosity(viscosity).motionScale(thick ? 0.005 : 0.014)
                .sound(SoundActions.BUCKET_FILL, SoundEvents.BUCKET_FILL).sound(SoundActions.BUCKET_EMPTY, SoundEvents.BUCKET_EMPTY)));
        // the fluid, its block and its bucket all need each other
        Oil[] self = new Oil[1];
        BaseFlowingFluid.Properties props = new BaseFlowingFluid.Properties(type, () -> self[0].still.get(), () -> self[0].flowing.get())
                .block(() -> self[0].block.get()).bucket(() -> self[0].bucket.get())
                .tickRate(viscosity / 200).levelDecreasePerBlock(thick ? 2 : 1);
        DeferredHolder<Fluid, FlowingFluid> still = FLUIDS.register(name, () -> new BaseFlowingFluid.Source(props));
        DeferredHolder<Fluid, FlowingFluid> flowing = FLUIDS.register("flowing_" + name, () -> new BaseFlowingFluid.Flowing(props));
        self[0] = new Oil(color, still, flowing,
                ModBlocks.BLOCKS.registerBlock(name, p -> new LiquidBlock(still.get(), p), () -> BlockBehaviour.Properties.of()
                        .mapColor(mapColor).replaceable().noCollision().strength(100).pushReaction(PushReaction.POPPED)
                        .noLootTable().liquid().sound(SoundType.EMPTY)),
                ModItems.ITEMS.registerItem(name + "_bucket", p -> new BucketItem(still.get(), p.craftRemainder(Items.BUCKET).stacksTo(1))));
        return self[0];
    }
}
