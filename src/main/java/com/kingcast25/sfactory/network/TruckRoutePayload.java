package com.kingcast25.sfactory.network;

import com.kingcast25.sfactory.SFactory;
import com.kingcast25.sfactory.entity.Truck;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;
import net.neoforged.neoforge.network.handling.IPayloadContext;

/** Sent client → server when a truck's driver presses the record key. */
public record TruckRoutePayload() implements CustomPacketPayload {

    public static final Type<TruckRoutePayload> TYPE = new Type<>(Identifier.fromNamespaceAndPath(SFactory.MODID, "truck_route"));

    public static final StreamCodec<ByteBuf, TruckRoutePayload> CODEC = StreamCodec.unit(new TruckRoutePayload());

    @Override
    public Type<? extends CustomPacketPayload> type() { return TYPE; }

    public static void handle(TruckRoutePayload payload, IPayloadContext ctx) { ctx.enqueueWork(() -> { if (ctx.player().getControlledVehicle() instanceof Truck truck) truck.toggleRecording(ctx.player()); }); }
}
