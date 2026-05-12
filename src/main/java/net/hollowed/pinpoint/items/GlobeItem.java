package net.hollowed.pinpoint.items;

import net.hollowed.pinpoint.index.PinpointComponents;
import net.hollowed.pinpoint.index.PinpointSounds;
import net.hollowed.pinpoint.items.components.GlobeComponent;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.EquipmentSlotGroup;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemUseAnimation;
import net.minecraft.world.item.component.ItemAttributeModifiers;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;

public class GlobeItem extends BlockItem {

    public GlobeItem(Block block, Properties properties) {
        super(block, properties);
    }

    public static ItemAttributeModifiers createAttributeModifiers() {
        return ItemAttributeModifiers.builder()
                .add(Attributes.ATTACK_DAMAGE, new AttributeModifier(BASE_ATTACK_DAMAGE_ID, 5.5, AttributeModifier.Operation.ADD_VALUE), EquipmentSlotGroup.MAINHAND)
                .add(Attributes.ATTACK_SPEED, new AttributeModifier(BASE_ATTACK_SPEED_ID, -2.8, AttributeModifier.Operation.ADD_VALUE), EquipmentSlotGroup.MAINHAND)
                .build();
    }

    @Override
    public void inventoryTick(@NonNull ItemStack itemStack, @NonNull ServerLevel level, @NonNull Entity owner, @Nullable EquipmentSlot slot) {
        super.inventoryTick(itemStack, level, owner, slot);

        GlobeComponent component = itemStack.get(PinpointComponents.GLOBE);
        if (component != null) {
            float yaw = component.yaw();

            if (yaw != 0) {
                if (yaw < 0) {
                    yaw = 0;
                } else {
                    yaw = (yaw * 0.94f) - 0.7f;
                }
            }

            itemStack.set(PinpointComponents.GLOBE, new GlobeComponent(yaw, component.yaw(), component.face(), component.antique()));
        }
    }

    public int getFaceRot(GlobeComponent component) {
        return (3 - component.face()) * 90;
    }

    @Override
    public @NonNull ItemUseAnimation getUseAnimation(@NonNull ItemStack itemStack) {
        return ItemUseAnimation.NONE;
    }

    @Override
    public boolean allowComponentsUpdateAnimation(@NonNull Player player, @NonNull InteractionHand hand, @NonNull ItemStack oldStack, @NonNull ItemStack newStack) {
        return false;
    }

    @Override
    public @NonNull InteractionResult use(@NonNull Level level, @NonNull Player player, @NonNull InteractionHand hand) {
        ItemStack itemStack = player.getItemInHand(hand);
        spin(itemStack);

        level.playSound(
                null,
                player.getX() + 0.5,
                player.getY() + 0.5,
                player.getZ() + 0.5,
                SoundEvents.WOOD_STEP,
                SoundSource.BLOCKS,
                0.3F,
                0.85F + (float) (0.1 * Math.random())
        );
        level.playSound(
                null,
                player.getX() + 0.5,
                player.getY() + 0.5,
                player.getZ() + 0.5,
                PinpointSounds.GLOBE_SPIN,
                SoundSource.BLOCKS,
                0.4F,
                1F + (float) (0.1 * Math.random())
        );

        return super.use(level, player, hand);
    }

    public void spin(ItemStack itemStack) {
        GlobeComponent component = itemStack.get(PinpointComponents.GLOBE);
        if (component != null) {
            float yaw = component.yaw();
            float prevYaw = component.prevYaw();

            int spin = 360;
            int inc = 90;
            int face = ((getFaceRot(component) - inc) + 360) % 360;
            yaw = (yaw + spin + inc);
            prevYaw = (prevYaw + spin + inc);

            itemStack.set(PinpointComponents.GLOBE, new GlobeComponent(yaw, prevYaw, 3 - face / 90, component.antique()));
        }
    }
}
