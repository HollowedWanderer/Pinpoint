package net.hollowed.pinpoint.index;

import net.hollowed.pinpoint.Pinpoint;
import net.hollowed.pinpoint.item.MagnifyingGlassItem;
import net.hollowed.pinpoint.item.PocketWatchItem;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.Item;

import java.util.function.Function;

public interface PinpointItems {

    Item CARDINAL_COMPASS = register("cardinal_compass", Item::new);
    Item POCKET_WATCH = register("pocket_watch", PocketWatchItem::new);
    Item SEPIA_INK = register("sepia_ink", Item::new);
    Item MAGNIFYING_GLASS = register("magnifying_glass", MagnifyingGlassItem::new);

    static Item register(String id, Function<Item.Properties, Item> factory) {
        ResourceKey<Item> key = ResourceKey.create(Registries.ITEM, Pinpoint.id(id));
        Item item = factory.apply(new Item.Properties().setId(key));
        return Registry.register(BuiltInRegistries.ITEM, key, item);
    }

    static void initialize() {}
}
