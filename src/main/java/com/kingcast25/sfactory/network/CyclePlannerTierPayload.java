package com.kingcast25.sfactory.network;

import com.kingcast25.sfactory.SFactory;
import com.kingcast25.sfactory.block.ConveyorBlock;
import com.kingcast25.sfactory.item.ConveyorPlannerItem;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.network.handling.IPayloadContext;

/**
 * Sent client → server when the player presses the cycle-planner-tier keybind (default R)
 * while holding a Conveyor Planner. Switches to the next belt tier.
 */
public record CyclePlannerTierPayload() implements CustomPacketPayload {

    public static final Type<CyclePlannerTierPayload> TYPE =
            new Type<>(Identifier.fromNamespaceAndPath(SFactory.MODID, "cycle_planner_tier"));

    public static final StreamCodec<ByteBuf, CyclePlannerTierPayload> CODEC =
            StreamCodec.unit(new CyclePlannerTierPayload());

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public static void handle(CyclePlannerTierPayload payload, IPayloadContext ctx) {
        ctx.enqueueWork(() -> {
            Player player = ctx.player();
            ItemStack stack = player.getMainHandItem();
            if (!(stack.getItem() instanceof ConveyorPlannerItem)) {
                stack = player.getOffhandItem();
            }
            if (!(stack.getItem() instanceof ConveyorPlannerItem)) return;

            int newTier = (ConveyorPlannerItem.getTier(stack) + 1) % ConveyorBlock.Tier.values().length;
            ConveyorPlannerItem.setTier(stack, newTier);
            String tierName = ConveyorPlannerItem.tierName(newTier);
            player.sendOverlayMessage(
                    Component.literal("Planner: tier set to " + tierName));
        });
    }
}
