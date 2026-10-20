package net.hollowed.pinpoint;

import net.fabricmc.api.ModInitializer;

import net.fabricmc.fabric.api.creativetab.v1.CreativeModeTabEvents;
import net.fabricmc.fabric.api.creativetab.v1.FabricCreativeModeTab;
import net.fabricmc.fabric.api.item.v1.DefaultItemComponentEvents;
import net.fabricmc.fabric.api.resource.v1.ResourceLoader;
import net.hollowed.pinpoint.util.data.GlobeBiomeTintListener;
import net.hollowed.pinpoint.index.*;
import net.minecraft.core.Registry;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.packs.PackType;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.List;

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
		PinpointBlocks.initialize();
		PinpointBlockEntities.initialize();
		PinpointLootTableModifiers.initialize();
		PinpointSounds.initialize();
		PinpointComponents.initialize();

		DefaultItemComponentEvents.MODIFY.register(ctx -> ctx.modify(
				List.of(
						Items.SPYGLASS
				),
				(builder, _) -> builder.set(DataComponents.MAX_STACK_SIZE, 64)
		));

		ResourceLoader.get(PackType.CLIENT_RESOURCES).registerReloadListener(id("globe_biome_tints"), new GlobeBiomeTintListener());

		Registry.register(BuiltInRegistries.CREATIVE_MODE_TAB, PINPOINT_GROUP_KEY, PINPOINT_GROUP);

		CreativeModeTabEvents.modifyOutputEvent(PINPOINT_GROUP_KEY).register(tab -> {
			tab.accept(PinpointItems.ATLAS);
			tab.accept(PinpointItems.SEPIA_INK);
			tab.accept(PinpointItems.CARDINAL_COMPASS);
			tab.accept(PinpointItems.MAGNIFYING_GLASS);
			tab.accept(PinpointItems.GLOBE);
			tab.accept(PinpointItems.ANTIQUE_GLOBE);
		});
	}

	public static int hexToDecimal(String hexCode) {
		int intValue = 0;
		if (hexCode != null && hexCode.length() == 6) {
			try {
				intValue = Integer.parseInt(hexCode, 16);
			} catch (NumberFormatException e) {
				System.err.println("Invalid hexadecimal string format: " + e.getMessage());
			}
		}
		return intValue;
	}
}