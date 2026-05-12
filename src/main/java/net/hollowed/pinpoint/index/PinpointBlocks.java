package net.hollowed.pinpoint.index;

import net.hollowed.pinpoint.Pinpoint;
import net.hollowed.pinpoint.blocks.GlobeBlock;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;

import java.util.function.Function;

public interface PinpointBlocks {

    Block GLOBE = register("globe", settings -> new GlobeBlock(settings
                    .strength(0F, 3F)
                    .sound(SoundType.SHELF)
            )
    );

    Block ANTIQUE_GLOBE = register("antique_globe", settings -> new GlobeBlock(settings
                    .strength(0F, 3F)
                    .sound(SoundType.SHELF)
            )
    );

    static Block register(String id, Function<BlockBehaviour.Properties, Block> factory) {
        ResourceKey<Block> key = ResourceKey.create(Registries.BLOCK, Pinpoint.id(id));
        Block block = factory.apply(BlockBehaviour.Properties.of().setId(key));
        return Registry.register(BuiltInRegistries.BLOCK, key, block);
    }

    static void initialize() {}
}
