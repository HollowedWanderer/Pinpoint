package net.hollowed.pinpoint.items.components;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.component.DataComponentGetter;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.TooltipProvider;
import org.jspecify.annotations.NonNull;

import java.util.function.Consumer;

public record GlobeComponent(float yaw, float prevYaw, int face, boolean antique) implements TooltipProvider {

    public static final Codec<GlobeComponent> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            Codec.FLOAT.fieldOf("yaw").forGetter(GlobeComponent::yaw),
            Codec.FLOAT.fieldOf("prevYaw").forGetter(GlobeComponent::prevYaw),
            Codec.INT.fieldOf("face").forGetter(GlobeComponent::face),
            Codec.BOOL.fieldOf("antique").forGetter(GlobeComponent::antique)
    ).apply(instance, GlobeComponent::new));

    @Override
    public void addToTooltip(Item.@NonNull TooltipContext context, @NonNull Consumer<Component> consumer, @NonNull TooltipFlag flag, @NonNull DataComponentGetter components) {

    }
}