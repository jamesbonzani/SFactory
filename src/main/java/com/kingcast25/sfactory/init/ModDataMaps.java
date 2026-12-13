package com.kingcast25.sfactory.init;

import com.kingcast25.sfactory.SFactory;
import com.mojang.serialization.Codec;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.util.ExtraCodecs;
import net.minecraft.world.level.material.Fluid;
import net.neoforged.neoforge.registries.datamaps.DataMapType;

public class ModDataMaps {

    /** Buckets per minute that a Fuel Generator burns of a fluid: {@code data/<namespace>/data_maps/fluid/generator_fuel.json}. */
    public static final DataMapType<Fluid, Float> GENERATOR_FUEL = DataMapType.<Float, Fluid>builder(
            Identifier.fromNamespaceAndPath(SFactory.MODID, "generator_fuel"), Registries.FLUID, ExtraCodecs.POSITIVE_FLOAT).build();
}
