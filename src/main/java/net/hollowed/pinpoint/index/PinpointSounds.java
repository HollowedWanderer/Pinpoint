package net.hollowed.pinpoint.index;

import net.hollowed.pinpoint.Pinpoint;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.sounds.SoundEvent;

public interface PinpointSounds {

    SoundEvent MAGNIFYING_GLASS_USE = register("item.magnifying_glass.use");
    SoundEvent MAGNIFYING_GLASS_STOP_USING = register("item.magnifying_glass.stop_using");
    SoundEvent GLOBE_SPIN = register("block.globe.spin");
    SoundEvent GLOBE_HIT = register("block.globe.hit");

    private static SoundEvent register(String id) {
        return register(Identifier.fromNamespaceAndPath(Pinpoint.MOD_ID, id));
    }

    private static SoundEvent register(Identifier id) {
        return register(id, id);
    }

    private static SoundEvent register(Identifier id, Identifier soundId) {
        return Registry.register(BuiltInRegistries.SOUND_EVENT, id, SoundEvent.createVariableRangeEvent(soundId));
    }

    static void initialize() {

    }
}