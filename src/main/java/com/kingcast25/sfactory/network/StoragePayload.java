package com.kingcast25.sfactory.network;

import com.kingcast25.sfactory.SFactory;
import com.kingcast25.sfactory.world.DimensionalStorage;
import java.util.List;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import net.neoforged.neoforge.transfer.item.ItemResource;

/** Sent server → client: everything in the player's Dimensional Storage, and how many kinds of items fit. */
// ponytail: always the whole list, 27 short entries per block; send only what changed if someone builds dozens
public record StoragePayload(List<DimensionalStorage.Entry> items, int kinds) implements CustomPacketPayload {

    public static final Type<StoragePayload> TYPE = new Type<>(Identifier.fromNamespaceAndPath(SFactory.MODID, "storage"));

    public static final StreamCodec<RegistryFriendlyByteBuf, StoragePayload> CODEC = StreamCodec.composite(
            DimensionalStorage.Entry.STREAM_CODEC.apply(ByteBufCodecs.list()), StoragePayload::items,
            ByteBufCodecs.VAR_INT, StoragePayload::kinds,
            StoragePayload::new);

    @Override
    public Type<? extends CustomPacketPayload> type() { return TYPE; }

    public int count(ItemResource item) { return items.stream().filter(e -> e.item().equals(item)).mapToInt(DimensionalStorage.Entry::count).sum(); }

    public static void handle(StoragePayload payload, IPayloadContext ctx) { ctx.enqueueWork(() -> DimensionalStorage.client = payload); }
}
