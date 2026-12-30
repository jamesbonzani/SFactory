package com.kingcast25.sfactory.init;

import com.kingcast25.sfactory.SFactory;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.sounds.SoundEvent;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

/** {@code sounds.json} makes these out of the game's own sounds, so a resource pack can replace them. */
public final class ModSounds {

    public static final DeferredRegister<SoundEvent> SOUNDS = DeferredRegister.create(Registries.SOUND_EVENT, SFactory.MODID);

    public static final DeferredHolder<SoundEvent, SoundEvent>
            BUILD = register("build"), HUM = register("machine_hum"), FURNACE = register("machine_furnace"), PRESS = register("machine_press"),
            ARM = register("machine_arm"), DRILL = register("machine_drill"), PUMP = register("machine_pump"), ENGINE = register("machine_engine"),
            BUBBLES = register("machine_bubbles"), SAW = register("machine_saw"), SIREN = register("siren"), ROCKET = register("rocket"), TRUCK_HORN = register("truck_horn");

    private static DeferredHolder<SoundEvent, SoundEvent> register(String name) {
        return SOUNDS.register(name, () -> SoundEvent.createVariableRangeEvent(Identifier.fromNamespaceAndPath(SFactory.MODID, name)));
    }

    private ModSounds() {}
}
