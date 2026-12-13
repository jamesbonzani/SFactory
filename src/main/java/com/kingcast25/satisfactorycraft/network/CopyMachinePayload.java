package com.kingcast25.satisfactorycraft.network;

import com.kingcast25.satisfactorycraft.SatisfactoryCraft;
import com.kingcast25.satisfactorycraft.item.BuildGunItem;
import io.netty.buffer.ByteBuf;
import net.minecraft.core.BlockPos;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;
import net.neoforged.neoforge.network.handling.IPayloadContext;

/** Sent client → server when the player middle-clicks a block while holding a Build Gun. */
public record CopyMachinePayload(BlockPos pos) implements CustomPacketPayload {

    public static final Type<CopyMachinePayload> TYPE =
            new Type<>(Identifier.fromNamespaceAndPath(SatisfactoryCraft.MODID, "copy_machine"));

    public static final StreamCodec<ByteBuf, CopyMachinePayload> CODEC =
            BlockPos.STREAM_CODEC.map(CopyMachinePayload::new, CopyMachinePayload::pos);

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public static void handle(CopyMachinePayload payload, IPayloadContext ctx) {
        ctx.enqueueWork(() -> {
            // the range check also keeps a client from loading far-away chunks
            if (ctx.player().isWithinBlockInteractionRange(payload.pos(), 1.0)) {
                BuildGunItem.copy(ctx.player(), payload.pos());
            }
        });
    }
}
