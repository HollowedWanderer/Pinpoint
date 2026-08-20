package net.hollowed.pinpoint.index;

import net.hollowed.pinpoint.Pinpoint;
import net.hollowed.pinpoint.items.GlobeItem;
import net.hollowed.pinpoint.items.MagnifyingGlassItem;
import net.hollowed.pinpoint.items.PocketWatchItem;
import net.hollowed.pinpoint.items.components.GlobeComponent;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Rarity;

import java.util.function.Function;

public interface PinpointItems {

    Item CARDINAL_COMPASS = register("cardinal_compass", Item::new);
    Item POCKET_WATCH = register("pocket_watch", PocketWatchItem::new);
    Item SEPIA_INK = register("sepia_ink", Item::new);
    Item MAGNIFYING_GLASS = register("magnifying_glass", properties -> new MagnifyingGlassItem(properties.stacksTo(1)));

    Item GLOBE = register("globe", properties -> new GlobeItem(PinpointBlocks.GLOBE, properties.stacksTo(1)
            .component(PinpointComponents.GLOBE, new GlobeComponent(0, 0, 0, false))
            .attributes(GlobeItem.createAttributeModifiers())
            .useBlockDescriptionPrefix()
            .durability(520)
            .rarity(Rarity.UNCOMMON)
            .enchantable(18)
    ));

    Item ANTIQUE_GLOBE = register("antique_globe", properties -> new GlobeItem(PinpointBlocks.ANTIQUE_GLOBE, properties.stacksTo(1)
            .component(PinpointComponents.GLOBE, new GlobeComponent(0, 0, 0, true))
            .attributes(GlobeItem.createAttributeModifiers())
            .useBlockDescriptionPrefix()
            .durability(520)
            .rarity(Rarity.UNCOMMON)
            .enchantable(18)
    ));

    Item ATLAS = register("atlas", properties -> new Item(properties.stacksTo(1)));

    static Item register(String id, Function<Item.Properties, Item> factory) {
        ResourceKey<Item> key = ResourceKey.create(Registries.ITEM, Pinpoint.id(id));
        Item item = factory.apply(new Item.Properties().setId(key));
        return Registry.register(BuiltInRegistries.ITEM, key, item);
    }

    static void initialize() {}
}
