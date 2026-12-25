package com.kingcast25.sfactory.network;

import com.kingcast25.sfactory.SFactory;
import com.kingcast25.sfactory.item.ConstructionToolItem;
import com.kingcast25.sfactory.item.ConveyorPlannerItem;
import com.kingcast25.sfactory.routing.RouteMode;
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
 * while holding a Conveyor Planner or a Construction Tool. Switches to its next mode.
 */
public record TogglePlannerModePayload() implements CustomPacketPayload {

    public static final Type<TogglePlannerModePayload> TYPE =
            new Type<>(Identifier.fromNamespaceAndPath(SFactory.MODID, "toggle_planner_mode"));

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
            if (stack.getItem() instanceof ConstructionToolItem) {
                ConstructionToolItem.nextMode(stack);
                player.sendOverlayMessage(Component.literal("Construction Tool: " + ConstructionToolItem.mode(stack).displayName));
                return;
            }
            if (!(stack.getItem() instanceof ConveyorPlannerItem)) {
                stack = player.getOffhandItem();
            }
            if (!(stack.getItem() instanceof ConveyorPlannerItem)) return;

            RouteMode mode = RouteMode.fromIndex(ConveyorPlannerItem.getMode(stack).ordinal() + 1);
            // while a line is being built, only turn it up or back down
            if (ConveyorPlannerItem.hasStart(stack) && mode == RouteMode.DEFAULT) mode = RouteMode.ZOOP;
            ConveyorPlannerItem.setMode(stack, mode);
            player.sendOverlayMessage(
                    Component.literal("Planner route: " + mode.displayName));
        });
    }
}
