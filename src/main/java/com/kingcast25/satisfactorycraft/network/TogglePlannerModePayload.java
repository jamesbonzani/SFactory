package com.kingcast25.satisfactorycraft.network;

import com.kingcast25.satisfactorycraft.SatisfactoryCraft;
import com.kingcast25.satisfactorycraft.item.ConveyorPlannerItem;
import com.kingcast25.satisfactorycraft.routing.RouteMode;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.network.handling.IPayloadContext;

/**
 * Sent client → server when the player presses the toggle-planner-mode keybind (default M)
 * while holding a Conveyor Planner. Switches to the next RouteMode.
 */
public record TogglePlannerModePayload() implements CustomPacketPayload {

    public static final Type<TogglePlannerModePayload> TYPE =
            new Type<>(Identifier.fromNamespaceAndPath(SatisfactoryCraft.MODID, "toggle_planner_mode"));

    public static final StreamCodec<ByteBuf, TogglePlannerModePayload> CODEC =
            StreamCodec.unit(new TogglePlannerModePayload());

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public static void handle(TogglePlannerModePayload payload, IPayloadContext ctx) {
        ctx.enqueueWork(() -> {
            Player player = ctx.player();
            ItemStack stack = player.getMainHandItem();
            if (!(stack.getItem() instanceof ConveyorPlannerItem)) {
                stack = player.getOffhandItem();
            }
            if (!(stack.getItem() instanceof ConveyorPlannerItem)) return;

            RouteMode mode = RouteMode.fromIndex(ConveyorPlannerItem.getMode(stack).ordinal() + 1);
            ConveyorPlannerItem.setMode(stack, mode);
            player.sendOverlayMessage(
                    Component.literal("Planner route: " + mode.displayName));
        });
    }
}
