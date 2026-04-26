package com.kingcast25.satisfactorycraft.network;

import com.kingcast25.satisfactorycraft.SatisfactoryCraft;
import com.kingcast25.satisfactorycraft.item.BuildGunItem;
import net.minecraft.network.chat.Component;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.network.handling.IPayloadContext;

import io.netty.buffer.ByteBuf;

/**
 * Sent client → server when the player presses the "cycle machine tier" keybind while
 * holding a Build Gun. The server increments the tier index stored in the item's
 * custom data and sends an action bar message confirming the new selection.
 */
public record CycleMachineTierPayload() implements CustomPacketPayload {

    public static final Type<CycleMachineTierPayload> TYPE =
            new Type<>(Identifier.fromNamespaceAndPath(SatisfactoryCraft.MODID, "cycle_machine_tier"));

    public static final StreamCodec<ByteBuf, CycleMachineTierPayload> CODEC =
            StreamCodec.unit(new CycleMachineTierPayload());

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public static void handle(CycleMachineTierPayload payload, IPayloadContext ctx) {
        ctx.enqueueWork(() -> {
            Player player = ctx.player();
            ItemStack main = player.getMainHandItem();
            ItemStack off  = player.getOffhandItem();

            ItemStack gun = main.getItem() instanceof BuildGunItem ? main
                          : off.getItem()  instanceof BuildGunItem ? off
                          : ItemStack.EMPTY;

            if (gun.isEmpty()) return;

            String tierName = BuildGunItem.cycleTier(gun);
            player.displayClientMessage(
                    Component.literal("Build Gun tier: " + tierName), true);
        });
    }
}
