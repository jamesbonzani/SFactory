package com.kingcast25.sfactory.network;

import com.kingcast25.sfactory.SFactory;
import com.kingcast25.sfactory.item.BlueprintItem;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;
import net.neoforged.neoforge.network.handling.IPayloadContext;

/** Sent client → server when a button in the menu of the held Blueprint is pressed. {@code name} is the pasted text for {@code PASTE}, and a number for a cache. */
public record BlueprintPayload(BlueprintItem.Action action, String name) implements CustomPacketPayload {

    public static final Type<BlueprintPayload> TYPE = new Type<>(Identifier.fromNamespaceAndPath(SFactory.MODID, "blueprint"));

    public static final StreamCodec<ByteBuf, BlueprintPayload> CODEC = StreamCodec.composite(
            ByteBufCodecs.idMapper(i -> BlueprintItem.Action.values()[Math.floorMod(i, BlueprintItem.Action.values().length)], BlueprintItem.Action::ordinal), BlueprintPayload::action,
            ByteBufCodecs.stringUtf8(1 << 20), BlueprintPayload::name,
            BlueprintPayload::new);

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public static void handle(BlueprintPayload payload, IPayloadContext ctx) {
        ctx.enqueueWork(() -> BlueprintItem.act(ctx.player(), payload.action(), payload.name()));
    }
}
