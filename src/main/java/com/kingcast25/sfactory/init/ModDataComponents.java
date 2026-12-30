package com.kingcast25.sfactory.init;

import net.neoforged.neoforge.fluids.SimpleFluidContent;
import com.kingcast25.sfactory.SFactory;
import com.kingcast25.sfactory.entity.TruckRoute;
import com.kingcast25.sfactory.item.Blueprint;
import com.mojang.serialization.Codec;
import net.minecraft.core.GlobalPos;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.codec.ByteBufCodecs;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public class ModDataComponents {

    public static final DeferredRegister<DataComponentType<?>> DATA_COMPONENT_TYPES =
            DeferredRegister.create(Registries.DATA_COMPONENT_TYPE, SFactory.MODID);

    public static final DeferredHolder<DataComponentType<?>, DataComponentType<Integer>> BUILD_GUN_TEMPLATE =
            DATA_COMPONENT_TYPES.register("build_gun_template", () -> DataComponentType.<Integer>builder()
                    .persistent(Codec.INT)
                    .networkSynchronized(ByteBufCodecs.INT)
                    .build());

    public static final DeferredHolder<DataComponentType<?>, DataComponentType<Blueprint>> BLUEPRINT =
            DATA_COMPONENT_TYPES.register("blueprint", () -> DataComponentType.<Blueprint>builder()
                    .persistent(Blueprint.CODEC)
                    .networkSynchronized(ByteBufCodecs.fromCodecWithRegistriesTrusted(Blueprint.CODEC))
                    .build());

    /** Which of the Blueprints in a Blueprint Cache it builds. */
    public static final DeferredHolder<DataComponentType<?>, DataComponentType<Integer>> CHOSEN_BLUEPRINT =
            DATA_COMPONENT_TYPES.register("chosen_blueprint", () -> DataComponentType.<Integer>builder()
                    .persistent(Codec.INT)
                    .networkSynchronized(ByteBufCodecs.VAR_INT)
                    .build());

    /** The link end a Dimensional Wrench picked first. */
    public static final DeferredHolder<DataComponentType<?>, DataComponentType<GlobalPos>> WRENCH_PICK =
            DATA_COMPONENT_TYPES.register("wrench_pick", () -> DataComponentType.<GlobalPos>builder()
                    .persistent(GlobalPos.CODEC)
                    .networkSynchronized(GlobalPos.STREAM_CODEC)
                    .build());

    /** Ticks of flight left in a Jetpack. */
    public static final DeferredHolder<DataComponentType<?>, DataComponentType<Integer>> JETPACK_FUEL =
            DATA_COMPONENT_TYPES.register("jetpack_fuel", () -> DataComponentType.<Integer>builder()
                    .persistent(Codec.INT)
                    .networkSynchronized(ByteBufCodecs.VAR_INT)
                    .build());

    /** Furnace ticks of fuel in a Chainsaw. */
    /** Furnace ticks of fuel in a picked up truck. */
    public static final DeferredHolder<DataComponentType<?>, DataComponentType<Integer>> TRUCK_FUEL =
            DATA_COMPONENT_TYPES.register("truck_fuel", () -> DataComponentType.<Integer>builder()
                    .persistent(Codec.INT)
                    .networkSynchronized(ByteBufCodecs.VAR_INT)
                    .build());

    /** The route of a picked up truck, or in a Route Copier. */
    public static final DeferredHolder<DataComponentType<?>, DataComponentType<TruckRoute>> TRUCK_ROUTE =
            DATA_COMPONENT_TYPES.register("truck_route", () -> DataComponentType.<TruckRoute>builder()
                    .persistent(TruckRoute.CODEC)
                    .networkSynchronized(TruckRoute.STREAM_CODEC)
                    .build());

    /** The Tool Belt slot that the tool in hand came from. */
    public static final DeferredHolder<DataComponentType<?>, DataComponentType<Integer>> TOOL_BELT_OUT =
            DATA_COMPONENT_TYPES.register("tool_belt_out", () -> DataComponentType.<Integer>builder()
                    .persistent(Codec.INT)
                    .networkSynchronized(ByteBufCodecs.VAR_INT)
                    .build());

    public static final DeferredHolder<DataComponentType<?>, DataComponentType<Integer>> CHAINSAW_FUEL =
            DATA_COMPONENT_TYPES.register("chainsaw_fuel", () -> DataComponentType.<Integer>builder()
                    .persistent(Codec.INT)
                    .networkSynchronized(ByteBufCodecs.VAR_INT)
                    .build());

    /** FE in an item that runs on power. */
    public static final DeferredHolder<DataComponentType<?>, DataComponentType<Integer>> ENERGY =
            DATA_COMPONENT_TYPES.register("energy", () -> DataComponentType.<Integer>builder()
                    .persistent(Codec.INT)
                    .networkSynchronized(ByteBufCodecs.VAR_INT)
                    .build());

    /** What a Fluid Buffer holds while it is an item, and what is in a canister. */
    public static final DeferredHolder<DataComponentType<?>, DataComponentType<SimpleFluidContent>> FLUID =
            DATA_COMPONENT_TYPES.register("fluid", () -> DataComponentType.<SimpleFluidContent>builder()
                    .persistent(SimpleFluidContent.CODEC)
                    .networkSynchronized(SimpleFluidContent.STREAM_CODEC)
                    .build());
}
