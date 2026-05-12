package net.hollowed.pinpoint.index;

import net.fabricmc.fabric.api.loot.v3.LootTableEvents;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.storage.loot.entries.LootItem;
import net.minecraft.world.level.storage.loot.predicates.LootItemRandomChanceCondition;

public interface PinpointLootTableModifiers {
    Identifier TRIAL_CHAMBER_POTS = Identifier.withDefaultNamespace("pots/trial_chambers/corridor");
    Identifier TRIAL_CHAMBER_VAULT = Identifier.withDefaultNamespace("chests/trial_chambers/reward_common");
    Identifier FISHING = Identifier.withDefaultNamespace("gameplay/fishing/treasure");
    Identifier SHIPWRECK_TREASURE = Identifier.withDefaultNamespace("chests/shipwreck_treasure");
    Identifier SHIPWRECK_MAP = Identifier.withDefaultNamespace("chests/shipwreck_map");


    static void initialize() {
        LootTableEvents.MODIFY.register((id, tableBuilder, _, _) -> {

            if (id.identifier().equals(TRIAL_CHAMBER_POTS)) {
                tableBuilder.modifyPools(builder -> builder
                        .add(LootItem.lootTableItem(PinpointItems.SEPIA_INK).setWeight(25))
                );
            }

            if (id.identifier().equals(TRIAL_CHAMBER_VAULT)) {
                tableBuilder.modifyPools(builder -> builder
                        .add(LootItem.lootTableItem(PinpointItems.SEPIA_INK).setWeight(2))
                );
            }

            if (id.identifier().equals(FISHING)) {
                tableBuilder.modifyPools(builder -> builder
                        .add(LootItem.lootTableItem(PinpointItems.SEPIA_INK).setWeight(3))
                        .add(LootItem.lootTableItem(PinpointItems.ANTIQUE_GLOBE).setWeight(2))
                );
            }

            if (id.identifier().equals(SHIPWRECK_MAP)) {
                tableBuilder.modifyPools(builder -> builder
                        .add(LootItem.lootTableItem(PinpointItems.ANTIQUE_GLOBE).setWeight(1).when(LootItemRandomChanceCondition.randomChance(0.2f)))
                );
            }

            if (id.identifier().equals(SHIPWRECK_TREASURE)) {
                tableBuilder.modifyPools(builder -> builder
                        .add(LootItem.lootTableItem(PinpointItems.ANTIQUE_GLOBE).setWeight(1))
                );
            }
        });
    }
}
