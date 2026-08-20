package net.hollowed.pinpoint.blocks.entities;

import net.hollowed.pinpoint.Pinpoint;
import net.hollowed.pinpoint.blocks.GlobeBlock;
import net.hollowed.pinpoint.index.PinpointBlockEntities;
import net.hollowed.pinpoint.index.PinpointComponents;
import net.hollowed.pinpoint.index.PinpointSounds;
import net.hollowed.pinpoint.items.components.GlobeComponent;
import net.hollowed.pinpoint.util.interfaces.ImplementedInventory;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.NonNullList;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.util.ProblemReporter;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.TagValueOutput;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import org.jetbrains.annotations.NotNull;
import org.jspecify.annotations.NonNull;

public class GlobeBlockEntity extends BlockEntity implements ImplementedInventory {

    private final NonNullList<ItemStack> items = NonNullList.withSize(1, ItemStack.EMPTY);

    public float yaw;
    public float prevYaw;

    public GlobeBlockEntity(BlockPos worldPosition, BlockState blockState) {
        super(PinpointBlockEntities.GLOBE_BLOCK_ENTITY, worldPosition, blockState);
    }

    public void drops(boolean drop) {
        if (level instanceof ServerLevel) {
            for (ItemStack stack : items) {
                if (!stack.isEmpty()) {
                    items.set(0, ItemStack.EMPTY);
                    GlobeComponent globeComponent = stack.get(PinpointComponents.GLOBE);
                    if (globeComponent != null) {
                        stack.set(PinpointComponents.GLOBE, new GlobeComponent(0, 0, globeComponent.face(), globeComponent.antique()));
                    }
                    ItemEntity itemEntity = new ItemEntity(level, worldPosition.getX(), worldPosition.getY(), worldPosition.getZ(), stack);
                    if (drop) level.addFreshEntity(itemEntity);
                }
            }
        }
    }

    public static void tick(Level pLevel, BlockPos pPos, BlockState pState, GlobeBlockEntity blockEntity) {
        blockEntity.prevYaw = blockEntity.yaw;
        if (blockEntity.yaw != 0) {
            if (blockEntity.yaw < 0) {
                blockEntity.yaw = 0;
                pLevel.updateNeighbourForOutputSignal(pPos, pState.getBlock());
            } else {
                blockEntity.yaw = (blockEntity.yaw * 0.94f) - 0.7f;
            }
        }
    }

    public int getFaceRot() {
        return (3 - getBlockState().getValue(GlobeBlock.ROTATION)) * 90;
    }

    public float getRotation(float partialTicks) {
        int face = getFaceRot();
        return Mth.lerp(partialTicks, prevYaw + face, yaw + face);
    }

    boolean ran = false;

    public void spin() {
        if (!ran) {
            ran = true;

            if (level != null) {
                int spin = 360;
                int inc = 90;
                int face = ((this.getFaceRot() - inc) + 360) % 360;
                this.yaw = (this.yaw + spin + inc);
                this.prevYaw = (this.prevYaw + spin + inc);
                level.setBlockAndUpdate(worldPosition, getBlockState().setValue(GlobeBlock.ROTATION, 3 - face / 90));
                this.setChanged();
            }
        } else {
            ran = false;
        }
    }

    private boolean ranSound = false;

    @Override
    public boolean triggerEvent(int id, int type) {
        if (level != null) {
            if (id == 1) {
                this.spin();
                if (!ranSound) {
                    ranSound = true;
                    level.playSound(
                            null,
                            getBlockPos().getX() + 0.5,
                            getBlockPos().getY() + 0.5,
                            getBlockPos().getZ() + 0.5,
                            SoundEvents.WOOD_STEP,
                            SoundSource.BLOCKS,
                            0.3F,
                            0.85F + (float) (0.1 * Math.random())
                    );
                    level.playSound(
                            null,
                            getBlockPos().getX() + 0.5,
                            getBlockPos().getY() + 0.5,
                            getBlockPos().getZ() + 0.5,
                            PinpointSounds.GLOBE_SPIN,
                            SoundSource.BLOCKS,
                            0.4F,
                            1F + (float) (0.1 * Math.random())
                    );
                } else {
                    ranSound = false;
                }
                return true;
            }
        }
        return super.triggerEvent(id, type);
    }

    @Override
    public ClientboundBlockEntityDataPacket getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }

    @Override
    protected void saveAdditional(@NonNull ValueOutput output) {
        super.saveAdditional(output);
        output.putFloat("Yaw", this.yaw);
        output.putFloat("PrevYaw", this.prevYaw);
        ContainerHelper.saveAllItems(output, items);
    }

    @Override
    protected void loadAdditional(@NonNull ValueInput input) {
        super.loadAdditional(input);
        this.yaw = input.getFloatOr("Yaw", 0);
        this.prevYaw = input.getFloatOr("PrevYaw", 0);
        ContainerHelper.loadAllItems(input, items);
    }

    @Override
    public @NotNull CompoundTag getUpdateTag(HolderLookup.@NotNull Provider registries) {
        ProblemReporter.ScopedCollector logging = new ProblemReporter.ScopedCollector(this.problemPath(), Pinpoint.LOGGER);

        CompoundTag var4;
        try {
            TagValueOutput nbtWriteView = TagValueOutput.createWithContext(logging, registries);
            ContainerHelper.saveAllItems(nbtWriteView, items, true);
            var4 = nbtWriteView.buildResult();
        } catch (Throwable var6) {
            try {
                logging.close();
            } catch (Throwable var5) {
                var6.addSuppressed(var5);
            }

            throw var6;
        }

        logging.close();
        return var4.merge(this.saveWithoutMetadata(registries));
    }

    @Override
    public void setItem(int slot, @NotNull ItemStack stack) {
        items.set(slot, stack);
        setChanged();
    }

    @Override
    public NonNullList<ItemStack> getItems() {
        return items;
    }
}