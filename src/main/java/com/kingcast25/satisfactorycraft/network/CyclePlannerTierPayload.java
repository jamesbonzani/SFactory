package com.kingcast25.satisfactorycraft.network;

import com.kingcast25.satisfactorycraft.SatisfactoryCraft;
import com.kingcast25.satisfactorycraft.item.ConveyorPlannerItem;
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
 * while holding a Conveyor Planner. Toggles between Mk.1 and Mk.2.
 */
public record CyclePlannerTierPayload() implements CustomPacketPayload {

    public static final Type<CyclePlannerTierPayload> TYPE =
            new Type<>(Identifier.fromNamespaceAndPath(SatisfactoryCraft.MODID, "cycle_planner_tier"));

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

            int newTier = 1 - ConveyorPlannerItem.getTier(stack); // toggle 0 ↔ 1
            ConveyorPlannerItem.setTier(stack, newTier);
            String tierName = newTier == 0 ? "Mk.1" : "Mk.2";
            player.displayClientMessage(
                    Component.literal("Planner: tier set to " + tierName), true);
        });
    }
}
