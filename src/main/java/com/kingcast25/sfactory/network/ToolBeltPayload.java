package com.kingcast25.sfactory.network;

import com.kingcast25.sfactory.SFactory;
import com.kingcast25.sfactory.item.ToolBeltItem;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;
import net.neoforged.neoforge.network.handling.IPayloadContext;

/** Swaps the held item with the tool in this slot of the player's Tool Belt. */
public record ToolBeltPayload(int slot) implements CustomPacketPayload {

    public static final Type<ToolBeltPayload> TYPE = new Type<>(Identifier.fromNamespaceAndPath(SFactory.MODID, "tool_belt"));

    public static final StreamCodec<ByteBuf, ToolBeltPayload> CODEC = ByteBufCodecs.VAR_INT.map(ToolBeltPayload::new, ToolBeltPayload::slot);

    @Override
    public Type<? extends CustomPacketPayload> type() { return TYPE; }

    public static void handle(ToolBeltPayload payload, IPayloadContext ctx) {
        ctx.enqueueWork(() -> ToolBeltItem.swap(ctx.player(), payload.slot()));
    }
}
