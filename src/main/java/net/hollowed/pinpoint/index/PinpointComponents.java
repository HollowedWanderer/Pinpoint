package net.hollowed.pinpoint.index;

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

    static void initialize() {}
}
