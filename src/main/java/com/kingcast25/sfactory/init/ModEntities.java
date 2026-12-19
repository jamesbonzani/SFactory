package com.kingcast25.sfactory.init;

import com.kingcast25.sfactory.entity.Drone;
import com.kingcast25.sfactory.entity.BlastCharge;
import com.kingcast25.sfactory.SFactory;
import com.kingcast25.sfactory.entity.Hog;
import com.kingcast25.sfactory.entity.Rebar;
import com.kingcast25.sfactory.entity.Truck;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public class ModEntities {

    public static final DeferredRegister.Entities ENTITY_TYPES = DeferredRegister.createEntities(SFactory.MODID);

    public static final DeferredHolder<EntityType<?>, EntityType<Rebar>> REBAR =
            ENTITY_TYPES.registerEntityType("rebar", Rebar::new, MobCategory.MISC,
                    builder -> builder.noLootTable().sized(0.5f, 0.5f).eyeHeight(0.13f).clientTrackingRange(4).updateInterval(20));

    public static final DeferredHolder<EntityType<?>, EntityType<BlastCharge>> BLAST_CHARGE =
            ENTITY_TYPES.registerEntityType("blast_charge", BlastCharge::new, MobCategory.MISC,
                    builder -> builder.noLootTable().sized(0.25f, 0.25f).clientTrackingRange(8).updateInterval(10));

    public static final DeferredHolder<EntityType<?>, EntityType<Truck>> TRUCK =
            ENTITY_TYPES.registerEntityType("truck", Truck::new, MobCategory.MISC,
                    builder -> builder.noLootTable().sized(2.0f, 1.75f).clientTrackingRange(10));

    public static final DeferredHolder<EntityType<?>, EntityType<Drone>> DRONE =
            ENTITY_TYPES.registerEntityType("drone", Drone::new, MobCategory.MISC,
                    builder -> builder.noLootTable().noSummon().sized(1.5f, 0.75f).clientTrackingRange(10).updateInterval(2));

    public static final DeferredHolder<EntityType<?>, EntityType<Hog>> HOG =
            ENTITY_TYPES.registerEntityType("hog", Hog::new, MobCategory.MONSTER, builder -> builder.sized(1.4f, 1.4f).eyeHeight(1.0f).clientTrackingRange(8));
}
