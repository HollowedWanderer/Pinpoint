package net.hollowed.pinpoint.index;

import net.fabricmc.fabric.api.object.builder.v1.block.entity.FabricBlockEntityTypeBuilder;
import net.hollowed.pinpoint.Pinpoint;
import net.hollowed.pinpoint.blocks.entities.GlobeBlockEntity;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.block.entity.BlockEntityType;
import org.jetbrains.annotations.NotNull;

public interface PinpointBlockEntities {

    BlockEntityType<@NotNull GlobeBlockEntity> GLOBE_BLOCK_ENTITY =
            Registry.register(BuiltInRegistries.BLOCK_ENTITY_TYPE, Identifier.fromNamespaceAndPath(Pinpoint.MOD_ID, "globe_block_entity"),
                    FabricBlockEntityTypeBuilder.create(GlobeBlockEntity::new,
                            PinpointBlocks.GLOBE, PinpointBlocks.ANTIQUE_GLOBE).build());

    static void initialize() {}
}
