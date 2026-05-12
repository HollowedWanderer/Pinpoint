package net.hollowed.pinpoint.mixin;

import net.hollowed.pinpoint.index.PinpointSounds;
import net.hollowed.pinpoint.items.GlobeItem;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Player.class)
public class GlobeHitMixin {

    @Inject(at = @At("HEAD"), method = "attack")
    private void playAttackSounds(Entity entity, CallbackInfo ci) {
        Player player = (Player) (Object) this;
        float attackPower = player.getAttackStrengthScale(0.0f);
        ItemStack stack = player.getItemInHand(InteractionHand.MAIN_HAND);

        if (stack.getItem() instanceof GlobeItem globeItem) {
            if (attackPower > 0.9F) {
                globeItem.spin(stack);
                player.level().playSound(player, player.getX(), player.getY(), player.getZ(),
                        PinpointSounds.GLOBE_HIT, SoundSource.PLAYERS, 1.0F, 0.9F + (float) (0.2 * Math.random()));
                player.level().playSound(player, player.getX(), player.getY(), player.getZ(),
                        PinpointSounds.GLOBE_SPIN, SoundSource.PLAYERS, 1.0F, 1.0F);
            } else {
                player.level().playSound(player, player.getX(), player.getY(), player.getZ(),
                        SoundEvents.ARMOR_STAND_BREAK, SoundSource.PLAYERS, 1.0F, 1.0F);
            }
        }
    }
}
