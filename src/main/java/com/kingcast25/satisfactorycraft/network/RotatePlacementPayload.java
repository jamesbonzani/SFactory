package com.kingcast25.satisfactorycraft.network;

import com.kingcast25.satisfactorycraft.SatisfactoryCraft;
import com.kingcast25.satisfactorycraft.item.PlacementRotation;
import io.netty.buffer.ByteBuf;
import net.minecraft.core.Direction;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;
import net.neoforged.neoforge.network.handling.IPayloadContext;

import java.util.Optional;

/** Sent client → server when the player turns what they are about to build, or puts it away (empty). */
public record RotatePlacementPayload(Optional<Direction> facing) implements CustomPacketPayload {

    public static final Type<RotatePlacementPayload> TYPE =
            new Type<>(Identifier.fromNamespaceAndPath(SatisfactoryCraft.MODID, "rotate_placement"));

    public static final StreamCodec<ByteBuf, RotatePlacementPayload> CODEC = StreamCodec.composite(
            ByteBufCodecs.optional(Direction.STREAM_CODEC), RotatePlacementPayload::facing,
            RotatePlacementPayload::new);

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public static void handle(RotatePlacementPayload payload, IPayloadContext ctx) {
        Direction facing = payload.facing().orElse(null);
        if (facing != null && facing.getAxis().isVertical()) return;
        ctx.enqueueWork(() -> PlacementRotation.choose(ctx.player(), facing));
    }
}
