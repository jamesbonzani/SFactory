package com.kingcast25.sfactory.network;

import com.kingcast25.sfactory.SFactory;
import com.kingcast25.sfactory.block.entity.PowerPoleBlockEntity;
import io.netty.buffer.ByteBuf;
import net.minecraft.core.BlockPos;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.network.handling.IPayloadContext;

/** Sent client → server once a second while the overview of a pole's power line is open. */
public record OverviewRequestPayload(BlockPos pole) implements CustomPacketPayload {

    /** How much further than usual the foot of the pole may be. */
    public static final double REACH = 4;

    public static final Type<OverviewRequestPayload> TYPE = new Type<>(Identifier.fromNamespaceAndPath(SFactory.MODID, "overview_request"));

    public static final StreamCodec<ByteBuf, OverviewRequestPayload> CODEC = BlockPos.STREAM_CODEC.map(OverviewRequestPayload::new, OverviewRequestPayload::pole);

    @Override
    public Type<? extends CustomPacketPayload> type() { return TYPE; }

    public static void handle(OverviewRequestPayload payload, IPayloadContext ctx) {
        ctx.enqueueWork(() -> {
            // the range check also keeps a client from loading far-away chunks
            if (ctx.player() instanceof ServerPlayer player && player.isWithinBlockInteractionRange(payload.pole, REACH)
                    && player.level().getBlockEntity(payload.pole) instanceof PowerPoleBlockEntity pole) pole.sendOverview(player, false);
        });
    }
}
