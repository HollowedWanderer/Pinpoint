package net.hollowed.pinpoint.util.data;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

import java.util.HashMap;
import java.util.Map;

import net.minecraft.resources.Identifier;
import net.minecraft.util.ExtraCodecs;

public record GlobeBiomeTintData(
        Map<Identifier, String> map
) {
    public static final Codec<GlobeBiomeTintData> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            ExtraCodecs.strictUnboundedMap(Identifier.CODEC, Codec.STRING).fieldOf("tints").orElseGet(HashMap::new).forGetter(GlobeBiomeTintData::map)
    ).apply(instance, GlobeBiomeTintData::new));
}