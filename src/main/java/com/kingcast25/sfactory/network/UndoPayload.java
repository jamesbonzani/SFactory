package com.kingcast25.sfactory.network;

import com.kingcast25.sfactory.SFactory;
import com.kingcast25.sfactory.item.Undo;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.network.handling.IPayloadContext;

/** Sent client → server when the player presses the undo key. */
public record UndoPayload() implements CustomPacketPayload {

    public static final Type<UndoPayload> TYPE = new Type<>(Identifier.fromNamespaceAndPath(SFactory.MODID, "undo"));

    public static final StreamCodec<ByteBuf, UndoPayload> CODEC = StreamCodec.unit(new UndoPayload());

    @Override
    public Type<? extends CustomPacketPayload> type() { return TYPE; }

    public static void handle(UndoPayload payload, IPayloadContext ctx) { ctx.enqueueWork(() -> Undo.press((ServerPlayer) ctx.player())); }
}
