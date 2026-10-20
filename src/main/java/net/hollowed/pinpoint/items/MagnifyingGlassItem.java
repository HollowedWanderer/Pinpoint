package net.hollowed.pinpoint.items;

import joptsimple.internal.Strings;
import net.fabricmc.loader.api.FabricLoader;
import net.fabricmc.loader.api.ModContainer;
import net.fabricmc.loader.api.metadata.ModMetadata;
import net.hollowed.pinpoint.index.PinpointSounds;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.inventory.tooltip.ClientTooltipComponent;
import net.minecraft.client.gui.screens.inventory.tooltip.DefaultTooltipPositioner;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.stats.Stats;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.*;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import org.jspecify.annotations.NonNull;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.function.Predicate;

public class MagnifyingGlassItem extends Item {

    public static final int USE_DURATION = 1200;
    public static final float ZOOM_FOV_MODIFIER = 0.5F;

    public MagnifyingGlassItem(Properties properties) {
        super(properties);
    }

    @Override
    public int getUseDuration(@NonNull ItemStack itemStack, @NonNull LivingEntity user) {
        return USE_DURATION;
    }

    @Override
    public @NonNull ItemUseAnimation getUseAnimation(final @NonNull ItemStack itemStack) {
        return ItemUseAnimation.TOOT_HORN;
    }

    @Override
    public @NonNull InteractionResult use(@NonNull Level level, @NonNull Player player, @NonNull InteractionHand hand) {
        player.playSound(PinpointSounds.MAGNIFYING_GLASS_USE, 0.9F, 0.8F + (float) (0.2 * Math.random()));
        player.awardStat(Stats.ITEM_USED.get(this));
        return ItemUtils.startUsingInstantly(level, player, hand);
    }

    public @NonNull ItemStack finishUsingItem(final @NonNull ItemStack itemStack, final @NonNull Level level, final @NonNull LivingEntity entity) {
        this.stopUsing(entity);
        return itemStack;
    }

    public boolean releaseUsing(final @NonNull ItemStack itemStack, final @NonNull Level level, final @NonNull LivingEntity entity, final int remainingTime) {
        this.stopUsing(entity);
        return true;
    }

    private void stopUsing(final LivingEntity entity) {
        entity.playSound(PinpointSounds.MAGNIFYING_GLASS_STOP_USING, 0.7F, 0.9F + (float) (0.2 * Math.random()));
    }

    // Tooltip code

    public static void renderTooltip(GuiGraphicsExtractor graphics, int screenWidth, int screenHeight) {
        Minecraft client = Minecraft.getInstance();
        HitResult hitResult = client.hitResult;
        if (hitResult == null) return;
        switch (hitResult.getType()) {
            case BLOCK -> {
                BlockHitResult blockHitResult = (BlockHitResult) hitResult;
                Level level = client.level;

                if (level == null) return;

                Block block = level.getBlockState(blockHitResult.getBlockPos()).getBlock();
                ItemStack itemStack = block.asItem().getDefaultInstance();
                if (itemStack.isEmpty()) return;

                renderItemTooltip(graphics, itemStack, screenWidth, screenHeight);
            }
            case ENTITY -> {
                EntityHitResult entityHitResult = (EntityHitResult) hitResult;
                Level level = client.level;

                if (level == null) return;

                Entity entity = entityHitResult.getEntity();
                renderEntityTooltip(graphics, entity, screenWidth, screenHeight);
            }
        }
    }

    private static void renderEntityTooltip(GuiGraphicsExtractor graphics, Entity entity, int screenWidth, int screenHeight) {
        Minecraft client = Minecraft.getInstance();
        if (client.player == null) return;

        List<ClientTooltipComponent> components = new ArrayList<>(List.of(
                ClientTooltipComponent.create(entity.getName().getVisualOrderText())
        ));


        Optional<String> modName = FabricLoader.getInstance().getModContainer(BuiltInRegistries.ENTITY_TYPE.getKey(entity.getType()).getNamespace())
                .map(ModContainer::getMetadata)
                .map(ModMetadata::getName)
                .filter(Predicate.not(Strings::isNullOrEmpty));

        modName.ifPresent(s -> components.add(1, ClientTooltipComponent.create(Component.literal(s).withStyle(ChatFormatting.ITALIC).withStyle(ChatFormatting.BLUE).getVisualOrderText())));

        int textWidth = 0;

        for (ClientTooltipComponent line : components) {
            int lineWidth = line.getWidth(client.font);
            if (lineWidth > textWidth) {
                textWidth = lineWidth;
            }
        }

        int posX = (int) ((double) screenWidth / 2 - (double) textWidth / 2) - 11;
        int posY = screenHeight / 2 - 42;

        graphics.tooltip(client.font, components, posX, posY, DefaultTooltipPositioner.INSTANCE, Items.GRASS_BLOCK.getDefaultInstance().get(DataComponents.TOOLTIP_STYLE), false);

    }

    private static void renderItemTooltip(GuiGraphicsExtractor graphics, ItemStack itemStack, int screenWidth, int screenHeight) {
        Minecraft client = Minecraft.getInstance();
        if (client.player == null) return;

        List<Component> lines = itemStack.getTooltipLines(Item.TooltipContext.EMPTY, client.player, client.options.advancedItemTooltips ? TooltipFlag.ADVANCED : TooltipFlag.NORMAL);
        List<ClientTooltipComponent> components = new ArrayList<>();

        Optional<String> modName = FabricLoader.getInstance().getModContainer(itemStack.getItem().getCreatorNamespace(itemStack))
                .map(ModContainer::getMetadata)
                .map(ModMetadata::getName)
                .filter(Predicate.not(Strings::isNullOrEmpty));

        modName.ifPresent(s -> lines.add(1, Component.literal(s).withStyle(ChatFormatting.ITALIC).withStyle(ChatFormatting.BLUE)));

        int textWidth = 0;

        for (Component line : lines) {
            ClientTooltipComponent clientTooltipComponent = ClientTooltipComponent.create(line.getVisualOrderText());
            components.add(clientTooltipComponent);

            int lineWidth = clientTooltipComponent.getWidth(client.font);
            if (lineWidth > textWidth) {
                textWidth = lineWidth;
            }
        }

        int posX = (int) ((double) screenWidth / 2 - (double) textWidth / 2) - 11;
        int posY = screenHeight / 2 - lines.size() * 10 / 2 - 32;

        graphics.tooltip(client.font, components, posX, posY, DefaultTooltipPositioner.INSTANCE, itemStack.get(DataComponents.TOOLTIP_STYLE), false);
    }
}
