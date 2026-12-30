package com.kingcast25.sfactory.network;

import com.kingcast25.sfactory.SFactory;
import com.kingcast25.sfactory.block.entity.DronePortBlockEntity;
import com.kingcast25.sfactory.entity.TruckTransit;
import net.minecraft.core.BlockPos;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.ComponentSerialization;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.neoforged.neoforge.client.network.ClientPacketDistributor;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.function.Consumer;

/** Sent server → client: every truck and drone of the player's dimension, for a map mod. Only sent to games that ask for it. */
public record VehiclesPayload(List<Vehicle> vehicles) implements CustomPacketPayload {

    /** {@code colour} is that of a dyed truck, else -1. */
    public record Vehicle(boolean drone, Optional<Component> name, BlockPos pos, int colour) {
        static final StreamCodec<RegistryFriendlyByteBuf, Vehicle> CODEC = StreamCodec.composite(ByteBufCodecs.BOOL, Vehicle::drone,
                ByteBufCodecs.optional(ComponentSerialization.STREAM_CODEC), Vehicle::name, BlockPos.STREAM_CODEC, Vehicle::pos, ByteBufCodecs.INT, Vehicle::colour, Vehicle::new);
    }

    /** Set by a map mod's plugin, if there is one. */
    public static @Nullable Consumer<List<Vehicle>> map;

    public static final Type<VehiclesPayload> TYPE = new Type<>(Identifier.fromNamespaceAndPath(SFactory.MODID, "vehicles"));

    public static final StreamCodec<RegistryFriendlyByteBuf, VehiclesPayload> CODEC = Vehicle.CODEC.apply(ByteBufCodecs.list()).map(VehiclesPayload::new, VehiclesPayload::vehicles);

    @Override
    public Type<? extends CustomPacketPayload> type() { return TYPE; }

    public static void handle(VehiclesPayload payload, IPayloadContext ctx) {
        ctx.enqueueWork(() -> {
            if (map != null) map.accept(payload.vehicles);
        });
    }

    /** Called on the client every tick. */
    public static void ask(long time) {
        if (map != null && time % 10 == 0) ClientPacketDistributor.sendToServer(new Request());
    }

    public static List<Vehicle> in(ServerLevel level) {
        List<Vehicle> all = new ArrayList<>(TruckTransit.trucks(level));
        DronePortBlockEntity.drones(level).forEach(all::add);
        return all;
    }

    public record Request() implements CustomPacketPayload {

        public static final Type<Request> TYPE = new Type<>(Identifier.fromNamespaceAndPath(SFactory.MODID, "vehicles_request"));

        public static final StreamCodec<RegistryFriendlyByteBuf, Request> CODEC = StreamCodec.unit(new Request());

        @Override
        public Type<? extends CustomPacketPayload> type() { return TYPE; }

        public static void handle(Request request, IPayloadContext ctx) {
            ctx.enqueueWork(() -> {
                if (ctx.player().level() instanceof ServerLevel level) ctx.reply(new VehiclesPayload(in(level)));
            });
        }
    }
}
