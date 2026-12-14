package com.kingcast25.sfactory.network;

import com.kingcast25.sfactory.SFactory;
import com.kingcast25.sfactory.SFactoryClient;
import com.kingcast25.sfactory.world.Overview;
import net.minecraft.core.BlockPos;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;
import net.neoforged.neoforge.network.handling.IPayloadContext;

/** Sent server → client: how the power line of a pole is doing. {@code open} is true when the player clicked the pole, false for news to an open screen. */
public record OverviewPayload(BlockPos pole, boolean open, Overview overview) implements CustomPacketPayload {

    public static final Type<OverviewPayload> TYPE = new Type<>(Identifier.fromNamespaceAndPath(SFactory.MODID, "overview"));

    public static final StreamCodec<RegistryFriendlyByteBuf, OverviewPayload> CODEC = StreamCodec.composite(
            BlockPos.STREAM_CODEC, OverviewPayload::pole, ByteBufCodecs.BOOL, OverviewPayload::open, Overview.STREAM_CODEC, OverviewPayload::overview, OverviewPayload::new);

    @Override
    public Type<? extends CustomPacketPayload> type() { return TYPE; }

    public static void handle(OverviewPayload payload, IPayloadContext ctx) { ctx.enqueueWork(() -> SFactoryClient.showOverview(payload)); }
}
