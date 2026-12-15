package com.kingcast25.sfactory.network;

import com.kingcast25.sfactory.SFactory;
import com.kingcast25.sfactory.item.ConstructionToolItem;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.network.handling.IPayloadContext;

/** Sets how long the lines of the held Construction Tool are; 0 ends them where the player looks. */
public record ToolLengthPayload(int length) implements CustomPacketPayload {

    public static final Type<ToolLengthPayload> TYPE = new Type<>(Identifier.fromNamespaceAndPath(SFactory.MODID, "tool_length"));

    public static final StreamCodec<ByteBuf, ToolLengthPayload> CODEC = ByteBufCodecs.VAR_INT.map(ToolLengthPayload::new, ToolLengthPayload::length);

    @Override
    public Type<? extends CustomPacketPayload> type() { return TYPE; }

    public static void handle(ToolLengthPayload payload, IPayloadContext ctx) {
        ctx.enqueueWork(() -> {
            ItemStack tool = ctx.player().getMainHandItem();
            if (tool.getItem() instanceof ConstructionToolItem) ConstructionToolItem.setLength(tool, payload.length());
        });
    }
}
