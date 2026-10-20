package net.hollowed.pinpoint.index;

import net.hollowed.pinpoint.Pinpoint;
import net.minecraft.core.registries.Registries;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.block.Block;

public interface PinpointBlockTags {

    TagKey<Block> GLOBES = of("globes");

    @SuppressWarnings("all")
    private static TagKey<Block> of(String id) {
        return TagKey.create(Registries.BLOCK, Pinpoint.id(id));
    }
}
