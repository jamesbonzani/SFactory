package com.kingcast25.sfactory.item;

import com.kingcast25.sfactory.entity.Truck;
import com.kingcast25.sfactory.entity.TruckRoute;
import com.kingcast25.sfactory.init.ModDataComponents;
import com.kingcast25.sfactory.init.ModEntities;
import net.minecraft.ChatFormatting;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.TooltipDisplay;
import java.util.function.Consumer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.phys.Vec3;

/** Puts a truck where it is used, facing the way the player looks. */
public class TruckItem extends Item {

    public TruckItem(Properties props) { super(props); }

    @Override
    public InteractionResult useOn(UseOnContext context) {
        Level level = context.getLevel();
        Truck truck = ModEntities.TRUCK.get().create(level, EntitySpawnReason.SPAWN_ITEM_USE);
        if (truck == null) return InteractionResult.FAIL;
        Vec3 at = context.getClickLocation();
        truck.setPos(at);
        truck.setYRot(context.getRotation());
        truck.setOldPosAndRot();
        if (!level.noCollision(truck, truck.getBoundingBox())) return InteractionResult.FAIL;
        if (level instanceof ServerLevel server) {
            EntityType.<Truck>createDefaultStackConfig(server, context.getItemInHand(), context.getPlayer()).apply(truck);
            truck.setFuel(context.getItemInHand().getOrDefault(ModDataComponents.TRUCK_FUEL, 0));
            if (context.getItemInHand().has(DataComponents.DYED_COLOR)) truck.setColour(context.getItemInHand().get(DataComponents.DYED_COLOR).rgb());
            TruckRoute route = context.getItemInHand().get(ModDataComponents.TRUCK_ROUTE);
            if (route != null && !truck.follow(route) && context.getPlayer() != null) context.getPlayer().sendOverlayMessage(Component.literal(truck.tooFar()));
            server.addFreshEntity(truck);
            server.gameEvent(context.getPlayer(), GameEvent.ENTITY_PLACE, at);
            context.getItemInHand().consume(1, context.getPlayer());
        }
        return InteractionResult.SUCCESS;
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, TooltipDisplay display, Consumer<Component> lines, TooltipFlag flag) {
        int fuel = stack.getOrDefault(ModDataComponents.TRUCK_FUEL, 0);
        if (fuel > 0) lines.accept(Component.literal("Fuel: " + fuel * 100 / Truck.FUEL_CAPACITY + "%").withStyle(ChatFormatting.GRAY));
        TruckRoute.tooltip(stack, lines);
    }
}
