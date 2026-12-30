package com.kingcast25.sfactory.compat;

import com.kingcast25.sfactory.SFactory;
import com.kingcast25.sfactory.network.VehiclesPayload;
import com.kingcast25.sfactory.network.VehiclesPayload.Vehicle;
import com.mojang.logging.LogUtils;
import journeymap.api.v2.client.IClientAPI;
import journeymap.api.v2.client.IClientPlugin;
import journeymap.api.v2.client.display.MarkerOverlay;
import journeymap.api.v2.client.model.MapImage;
import journeymap.api.v2.common.JourneyMapPlugin;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;

import java.util.ArrayList;
import java.util.List;

/** Shows trucks and drones on JourneyMap's maps, also far away ones. Only loaded by JourneyMap. */
@JourneyMapPlugin(apiVersion = "2.0.0")
public class JourneyMapCompat implements IClientPlugin {

    private static final int SIZE = 16;

    private IClientAPI api;
    /** One for each vehicle, in the order the server sent them. */
    private final List<MarkerOverlay> markers = new ArrayList<>();

    @Override
    public String getModId() { return SFactory.MODID; }

    @Override
    public void initialize(IClientAPI api) {
        this.api = api;
        VehiclesPayload.map = this::show;
    }

    private void show(List<Vehicle> vehicles) {
        if (Minecraft.getInstance().level == null) return;
        while (markers.size() > vehicles.size()) api.remove(markers.removeLast());
        for (int i = 0; i < vehicles.size(); i++) {
            Vehicle vehicle = vehicles.get(i);
            if (i == markers.size()) markers.add(new MarkerOverlay(SFactory.MODID, vehicle.pos(), icon(vehicle)));
            MarkerOverlay marker = markers.get(i);
            String name = vehicle.name().map(Component::getString).orElse("");
            marker.setPoint(vehicle.pos()).setIcon(icon(vehicle)).setDimension(Minecraft.getInstance().level.dimension()).setLabel(name)
                    .setTitle(name.isEmpty() ? Component.translatable(vehicle.drone() ? "entity.sfactory.drone" : "entity.sfactory.truck").getString() : name);
            marker.getTextProperties().setOffsetY(SIZE / 2 + 2);
            marker.flagForRerender();
            try {
                api.show(marker);
            } catch (Exception e) {
                LogUtils.getLogger().error("JourneyMap can't show trucks and drones", e);
                VehiclesPayload.map = null;
                return;
            }
        }
    }

    private static MapImage icon(Vehicle vehicle) {
        String name = vehicle.drone() ? "drone" : vehicle.colour() == -1 ? "truck" : "truck_dyed";
        return new MapImage(Identifier.fromNamespaceAndPath(SFactory.MODID, "textures/gui/map_" + name + ".png"), SIZE, SIZE).setColor(vehicle.colour() == -1 ? 0xFFFFFF : vehicle.colour()).centerAnchors();
    }
}
