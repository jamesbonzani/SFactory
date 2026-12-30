package com.kingcast25.sfactory.network;

import com.kingcast25.sfactory.SFactory;
import com.kingcast25.sfactory.block.entity.LauncherBlockEntity;
import com.kingcast25.sfactory.screen.multiblock.AbstractMachineMenu;
import io.netty.buffer.ByteBuf;
import net.minecraft.core.BlockPos;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;
import net.neoforged.neoforge.network.handling.IPayloadContext;

/** Aims a Launcher at a place {@code x} and {@code z} blocks from it, and says whether it only throws to a Catcher. */
public record LauncherPayload(BlockPos pos, int x, int z, boolean needsCatcher) implements CustomPacketPayload {

    public static final Type<LauncherPayload> TYPE = new Type<>(Identifier.fromNamespaceAndPath(SFactory.MODID, "launcher"));

    public static final StreamCodec<ByteBuf, LauncherPayload> CODEC = StreamCodec.composite(
            BlockPos.STREAM_CODEC, LauncherPayload::pos, ByteBufCodecs.VAR_INT, LauncherPayload::x, ByteBufCodecs.VAR_INT, LauncherPayload::z, ByteBufCodecs.BOOL, LauncherPayload::needsCatcher, LauncherPayload::new);

    @Override
    public Type<? extends CustomPacketPayload> type() { return TYPE; }

    public static void handle(LauncherPayload payload, IPayloadContext ctx) {
        ctx.enqueueWork(() -> {
            if (!(AbstractMachineMenu.isInReach(ctx.player(), payload.pos) && ctx.player().level().getBlockEntity(payload.pos) instanceof LauncherBlockEntity launcher)) return;
            launcher.setNeedsCatcher(payload.needsCatcher);
            launcher.aim(payload.x, payload.z);
        });
    }
}
