package net.hollowed.pinpoint.items.property;

import com.mojang.serialization.MapCodec;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.item.properties.numeric.RangeSelectItemModelProperty;
import net.minecraft.world.entity.ItemOwner;
import net.minecraft.world.item.ItemStack;
import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;

@Environment(EnvType.CLIENT)
public class CardinalCompassAngle implements RangeSelectItemModelProperty {
	public static final MapCodec<CardinalCompassAngle> MAP_CODEC = CardinalCompassAngleState.MAP_CODEC.xmap(CardinalCompassAngle::new, c -> c.state);
	private final CardinalCompassAngleState state;

	private CardinalCompassAngle(final CardinalCompassAngleState state) {
		this.state = state;
	}

	@Override
	public float get(final @NonNull ItemStack itemStack, @Nullable final ClientLevel level, @Nullable final ItemOwner owner, final int seed) {
		return this.state.get(itemStack, level, owner, seed);
	}

	@Override
	public @NonNull MapCodec<CardinalCompassAngle> type() {
		return MAP_CODEC;
	}
}