package com.kingcast25.sfactory.entity;

import com.kingcast25.sfactory.init.ModDataComponents;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

import java.util.List;
import java.util.function.Consumer;

/** A loop of points about a block apart, on a picked up truck or a Route Copier. */
public record TruckRoute(ResourceKey<Level> dimension, List<Vec3> points) {

    public static final Codec<TruckRoute> CODEC = RecordCodecBuilder.create(i -> i.group(
            Level.RESOURCE_KEY_CODEC.fieldOf("dimension").forGetter(TruckRoute::dimension),
            Vec3.CODEC.listOf(1, Integer.MAX_VALUE).fieldOf("points").forGetter(TruckRoute::points)).apply(i, TruckRoute::new));

    public static final StreamCodec<RegistryFriendlyByteBuf, TruckRoute> STREAM_CODEC = StreamCodec.composite(
            ResourceKey.streamCodec(Registries.DIMENSION), TruckRoute::dimension, Vec3.STREAM_CODEC.apply(ByteBufCodecs.list()), TruckRoute::points, TruckRoute::new);

    public static void tooltip(ItemStack stack, Consumer<Component> lines) {
        TruckRoute route = stack.get(ModDataComponents.TRUCK_ROUTE);
        if (route != null) lines.accept(Component.literal("Route: " + route.points.size() + " blocks, starts at " + BlockPos.containing(route.points.getFirst()).toShortString()).withStyle(ChatFormatting.GRAY));
    }
}
