package com.kingcast25.satisfactorycraft.network;

import com.kingcast25.satisfactorycraft.SatisfactoryCraft;
import com.kingcast25.satisfactorycraft.item.BuildGunItem;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.network.handling.IPayloadContext;

/** Sent client → server when the player picks a machine or tier for the Build Gun they are holding. */
public record SelectMachinePayload(int template, int tier, boolean wholeLines) implements CustomPacketPayload {

    public static final Type<SelectMachinePayload> TYPE =
            new Type<>(Identifier.fromNamespaceAndPath(SatisfactoryCraft.MODID, "select_machine"));

    public static final StreamCodec<ByteBuf, SelectMachinePayload> CODEC = StreamCodec.composite(
            ByteBufCodecs.VAR_INT, SelectMachinePayload::template,
            ByteBufCodecs.VAR_INT, SelectMachinePayload::tier,
            ByteBufCodecs.BOOL, SelectMachinePayload::wholeLines,
            SelectMachinePayload::new);

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public static void handle(SelectMachinePayload payload, IPayloadContext ctx) {
        ctx.enqueueWork(() -> {
            ItemStack gun = BuildGunItem.heldBy(ctx.player());
            if (gun.isEmpty()) return;
            BuildGunItem.select(gun, payload.template(), payload.tier());
            BuildGunItem.setWholeLines(gun, payload.wholeLines());
            ctx.player().sendOverlayMessage(BuildGunItem.describe(gun));
        });
    }
}
