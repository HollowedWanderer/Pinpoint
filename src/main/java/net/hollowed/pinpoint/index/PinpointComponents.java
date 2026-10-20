package net.hollowed.pinpoint.index;

import com.mojang.serialization.Codec;
import net.hollowed.pinpoint.Pinpoint;
import net.hollowed.pinpoint.items.components.GlobeComponent;
import net.minecraft.core.Registry;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.registries.BuiltInRegistries;

public interface PinpointComponents {
    DataComponentType<GlobeComponent> GLOBE = Registry.register(
            BuiltInRegistries.DATA_COMPONENT_TYPE,
            Pinpoint.id("globe"),
            DataComponentType.<GlobeComponent>builder()
                    .persistent(GlobeComponent.CODEC)
                    .build()
    );

    DataComponentType<Boolean> DISPLAY_TIME = Registry.register(
            BuiltInRegistries.DATA_COMPONENT_TYPE,
            Pinpoint.id("display_time"),
            DataComponentType.<Boolean>builder()
                    .persistent(Codec.BOOL)
                    .build()
    );

    static void initialize() {}
}
