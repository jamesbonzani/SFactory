package com.kingcast25.sfactory.item;

import com.kingcast25.sfactory.entity.Truck;
import com.kingcast25.sfactory.entity.TruckRoute;
import com.kingcast25.sfactory.init.ModDataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.TooltipDisplay;

import java.util.function.Consumer;

/** Holds the route of a truck and gives it to others. {@link Truck#interact} calls {@link #use}, because items only get clicks on living things. */
public class RouteCopierItem extends Item {

    public RouteCopierItem(Properties props) { super(props); }

    /** Copies the truck's route when sneaking or empty, else gives the truck the one it holds. */
    public static void use(ItemStack stack, Player player, Truck truck) {
        TruckRoute held = stack.get(ModDataComponents.TRUCK_ROUTE);
        String done;
        if (truck.mode() == Truck.Mode.RECORDING) {
            done = "This truck is still recording its route";
        } else if (held == null || player.isSecondaryUseActive()) {
            TruckRoute route = truck.savedRoute();
            if (route != null) stack.set(ModDataComponents.TRUCK_ROUTE, route);
            done = route == null ? "This truck has no route to copy" : "Route copied: " + route.points().size() + " blocks. Use this on another truck";
        } else {
            done = truck.follow(held) ? "The truck has the route and drives it now" : "The truck has the route. " + truck.tooFar();
        }
        player.sendOverlayMessage(Component.literal(done));
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, TooltipDisplay display, Consumer<Component> lines, TooltipFlag flag) { TruckRoute.tooltip(stack, lines); }
}
