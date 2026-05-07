package net.hollowed.pinpoint;

import net.fabricmc.api.ModInitializer;

import net.fabricmc.fabric.api.creativetab.v1.CreativeModeTabEvents;
import net.fabricmc.fabric.api.creativetab.v1.FabricCreativeModeTab;
import net.hollowed.pinpoint.index.PinpointItems;
import net.hollowed.pinpoint.index.PinpointLootTableModifiers;
import net.hollowed.pinpoint.index.PinpointSounds;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class Pinpoint implements ModInitializer {
	public static final String MOD_ID = "pinpoint";

	public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

	public static Identifier id(String string) {
		return Identifier.fromNamespaceAndPath(MOD_ID, string);
	}

	public static final ResourceKey<CreativeModeTab> PINPOINT_GROUP_KEY = ResourceKey.create(BuiltInRegistries.CREATIVE_MODE_TAB.key(), Identifier.fromNamespaceAndPath(MOD_ID, "antiquities_items_group"));
	public static final CreativeModeTab PINPOINT_GROUP = FabricCreativeModeTab.builder()
			.icon(() -> new ItemStack(PinpointItems.SEPIA_INK))
			.title(Component.translatable("itemGroup.pinpoint.pinpoint").withColor(0xFF764031))
			.build();

	@Override
	public void onInitialize() {
		LOGGER.info("*Points to your pins*");

		PinpointItems.initialize();
		PinpointLootTableModifiers.initialize();
		PinpointSounds.initialize();

		Registry.register(BuiltInRegistries.CREATIVE_MODE_TAB, PINPOINT_GROUP_KEY, PINPOINT_GROUP);

		CreativeModeTabEvents.modifyOutputEvent(PINPOINT_GROUP_KEY).register(tab -> {
			tab.accept(PinpointItems.SEPIA_INK);
			tab.accept(PinpointItems.CARDINAL_COMPASS);
			tab.accept(PinpointItems.POCKET_WATCH);
			tab.accept(PinpointItems.MAGNIFYING_GLASS);
		});
	}
}