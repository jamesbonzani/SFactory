package com.kingcast25.sfactory.network;

import com.kingcast25.sfactory.SFactory;
import com.kingcast25.sfactory.entity.Truck;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;
import net.neoforged.neoforge.network.handling.IPayloadContext;

/** Sent client → server when a truck's driver presses the record key, or its rider the key that pauses the autopilot or the horn. */
public record TruckRoutePayload(int key) implements CustomPacketPayload {

    public static final int RECORD = 0, PAUSE = 1, HORN = 2;

    public static final Type<TruckRoutePayload> TYPE = new Type<>(Identifier.fromNamespaceAndPath(SFactory.MODID, "truck_route"));

    public static final StreamCodec<ByteBuf, TruckRoutePayload> CODEC = ByteBufCodecs.VAR_INT.map(TruckRoutePayload::new, TruckRoutePayload::key);

    @Override
    public Type<? extends CustomPacketPayload> type() { return TYPE; }

    public static void handle(TruckRoutePayload payload, IPayloadContext ctx) {
        ctx.enqueueWork(() -> {
            if (!(ctx.player().getVehicle() instanceof Truck truck)) return;
            switch (payload.key()) {
                case RECORD -> truck.toggleRecording(ctx.player());
                case PAUSE -> truck.togglePause(ctx.player());
                case HORN -> truck.honk();
            }
        });
    }
}
