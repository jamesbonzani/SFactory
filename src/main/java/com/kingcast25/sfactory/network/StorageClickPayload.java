package com.kingcast25.sfactory.network;

import com.kingcast25.sfactory.SFactory;
import com.kingcast25.sfactory.screen.StorageMenu;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import net.neoforged.neoforge.transfer.item.ItemResource;

/** Sent client → server when the player clicks in their Dimensional Storage. {@code item} is empty for a click beside the items. */
public record StorageClickPayload(int menu, ItemStack item, Action action) implements CustomPacketPayload {

    /** A click with something on the cursor puts that away, all of it or one. */
    public enum Action { STACK, ONE, TO_INVENTORY }

    public static final Type<StorageClickPayload> TYPE = new Type<>(Identifier.fromNamespaceAndPath(SFactory.MODID, "storage_click"));

    public static final StreamCodec<RegistryFriendlyByteBuf, StorageClickPayload> CODEC = StreamCodec.composite(
            ByteBufCodecs.VAR_INT, StorageClickPayload::menu,
            ItemStack.OPTIONAL_STREAM_CODEC, StorageClickPayload::item,
            ByteBufCodecs.idMapper(i -> Action.values()[Math.floorMod(i, Action.values().length)], Action::ordinal), StorageClickPayload::action,
            StorageClickPayload::new);

    @Override
    public Type<? extends CustomPacketPayload> type() { return TYPE; }

    public static void handle(StorageClickPayload payload, IPayloadContext ctx) {
        ctx.enqueueWork(() -> {
            if (ctx.player() instanceof ServerPlayer player && player.containerMenu instanceof StorageMenu menu && menu.containerId == payload.menu) {
                menu.click(player, ItemResource.of(payload.item), payload.action);
            }
        });
    }
}
