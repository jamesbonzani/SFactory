package com.kingcast25.sfactory.network;

import com.kingcast25.sfactory.SFactory;
import com.kingcast25.sfactory.SFactoryClient;
import io.netty.buffer.ByteBuf;
import net.minecraft.core.BlockPos;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;
import net.neoforged.neoforge.network.handling.IPayloadContext;

import java.util.List;

/** Sent server → client: outline these blocks for a while. With {@code area} they are two corners, of one large box. */
public record MarkPayload(List<BlockPos> blocks, boolean area) implements CustomPacketPayload {

    public static final Type<MarkPayload> TYPE = new Type<>(Identifier.fromNamespaceAndPath(SFactory.MODID, "mark"));

    public static final StreamCodec<ByteBuf, MarkPayload> CODEC = StreamCodec.composite(
            BlockPos.STREAM_CODEC.apply(ByteBufCodecs.list()), MarkPayload::blocks, ByteBufCodecs.BOOL, MarkPayload::area, MarkPayload::new);

    @Override
    public Type<? extends CustomPacketPayload> type() { return TYPE; }

    public static void handle(MarkPayload payload, IPayloadContext ctx) { ctx.enqueueWork(() -> SFactoryClient.mark(payload.blocks(), payload.area())); }
}
