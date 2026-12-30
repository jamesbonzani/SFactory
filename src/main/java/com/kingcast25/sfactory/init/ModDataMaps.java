package com.kingcast25.sfactory.init;

import net.minecraft.world.item.Item;
import java.util.Optional;
import com.mojang.serialization.codecs.RecordCodecBuilder;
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

    /** What the Market does with an item. {@code value} is in credits; without one, it comes from what the item is made of. */
    public record MarketValue(Optional<Double> value, boolean forSale) {
        public static final Codec<MarketValue> CODEC = RecordCodecBuilder.create(i -> i.group(
                Codec.doubleRange(1, 1_000_000).optionalFieldOf("value").forGetter(MarketValue::value),
                Codec.BOOL.optionalFieldOf("for_sale", true).forGetter(MarketValue::forSale)).apply(i, MarketValue::new));
    }

    /** {@code data/<namespace>/data_maps/item/market_value.json} */
    public static final DataMapType<Item, MarketValue> MARKET_VALUE = DataMapType.<MarketValue, Item>builder(
            Identifier.fromNamespaceAndPath(SFactory.MODID, "market_value"), Registries.ITEM, MarketValue.CODEC).build();

    /** Credits that a Matter Duplicator takes a copy of an item for, if the Market doesn't know its value or should not decide:
     *  {@code data/<namespace>/data_maps/item/duplicator_value.json}. With 0, it can't be copied. One Xenium copies 12,000 worth. */
    public static final DataMapType<Item, Integer> DUPLICATOR_VALUE = DataMapType.<Integer, Item>builder(
            Identifier.fromNamespaceAndPath(SFactory.MODID, "duplicator_value"), Registries.ITEM, Codec.intRange(0, 10_000_000)).build();
}
