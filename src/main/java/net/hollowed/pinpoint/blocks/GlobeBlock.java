package net.hollowed.pinpoint.blocks;

import com.mojang.serialization.MapCodec;
import net.hollowed.pinpoint.Pinpoint;
import net.hollowed.pinpoint.blocks.entities.GlobeBlockEntity;
import net.hollowed.pinpoint.index.PinpointComponents;
import net.hollowed.pinpoint.items.components.GlobeComponent;
import net.hollowed.pinpoint.util.data.GlobeBiomeTintListener;
import net.hollowed.pinpoint.index.PinpointBlockEntities;
import net.hollowed.pinpoint.index.PinpointBlockProperties;
import net.hollowed.pinpoint.index.PinpointBlocks;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.BiomeColors;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.CommonColors;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.*;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jetbrains.annotations.NotNull;
import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;

public class GlobeBlock extends BaseEntityBlock implements EntityBlock, SimpleWaterloggedBlock {

    public static final MapCodec<GlobeBlock> CODEC = simpleCodec(GlobeBlock::new);
    public static final VoxelShape SHAPE = Block.box(3, 0, 3, 13, 15, 13);
    public static final EnumProperty<Direction> FACING = HorizontalDirectionalBlock.FACING;
    public static final IntegerProperty ROTATION = PinpointBlockProperties.ROTATION_4;
    public static final BooleanProperty WATERLOGGED = BlockStateProperties.WATERLOGGED;

    public GlobeBlock(Properties properties) {
        super(properties);
        this.registerDefaultState(this.stateDefinition.any().setValue(FACING, Direction.NORTH).setValue(ROTATION, 0).setValue(WATERLOGGED, false));
    }

    @Override
    public @Nullable <T extends BlockEntity> BlockEntityTicker<T> getTicker(@NonNull Level level, @NonNull BlockState blockState, @NonNull BlockEntityType<T> type) {
        return createTickerHelper(type, PinpointBlockEntities.GLOBE_BLOCK_ENTITY, GlobeBlockEntity::tick);
    }

    @Override
    protected void createBlockStateDefinition(final StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING, ROTATION, WATERLOGGED);
    }

    @Override
    public @NonNull BlockState rotate(final BlockState state, final Rotation rotation) {
        return state.setValue(FACING, rotation.rotate(state.getValue(FACING)));
    }

    @Override
    public @NonNull BlockState mirror(final BlockState state, final Mirror mirror) {
        return state.rotate(mirror.getRotation(state.getValue(FACING)));
    }

    @Override
    public @Nullable BlockState getStateForPlacement(BlockPlaceContext context) {
        FluidState fluidState = context.getLevel().getFluidState(context.getClickedPos());
        boolean waterlogged = fluidState.getType() == Fluids.WATER;
        return this.defaultBlockState()
                .setValue(FACING, context.getHorizontalDirection())
                .setValue(WATERLOGGED, waterlogged)
                .setValue(ROTATION, context.getItemInHand().getOrDefault(PinpointComponents.GLOBE, new GlobeComponent(0, 0, 0, false)).face());
    }

    @Override
    public void setPlacedBy(@NonNull Level level, @NonNull BlockPos pos, @NonNull BlockState state, @Nullable LivingEntity by, @NonNull ItemStack itemStack) {
        super.setPlacedBy(level, pos, state, by, itemStack);
        if (level.getBlockEntity(pos) instanceof GlobeBlockEntity globeBlockEntity) {
            globeBlockEntity.setItem(0, itemStack.copy());
        }
    }

    @Override
    protected void spawnDestroyParticles(@NonNull Level level, @NonNull Player player, @NonNull BlockPos pos, @NonNull BlockState state) {
        super.spawnDestroyParticles(level, player, pos, state);
        if (level.getBlockEntity(pos) instanceof GlobeBlockEntity globeBlockEntity) {
            globeBlockEntity.drops(!player.isCreative());
        }
    }

    @Override
    protected @NonNull InteractionResult useWithoutItem(@NonNull BlockState state, @NonNull Level level, @NonNull BlockPos pos, @NonNull Player player, @NonNull BlockHitResult hitResult) {
        if (level.getBlockEntity(pos) instanceof GlobeBlockEntity) {
            if (level instanceof ServerLevel) {
                level.gameEvent(player, GameEvent.BLOCK_ACTIVATE, pos);
                level.blockEvent(pos, state.getBlock(), 1, 0);
            } else if (level instanceof ClientLevel clientLevel) {
                String[] biome = level.getBiome(pos).getRegisteredName().split(":");

                int dataBiomeColor = GlobeBiomeTintListener.getTint(Identifier.parse(level.getBiome(pos).getRegisteredName()));

                boolean antique = state.is(PinpointBlocks.ANTIQUE_GLOBE);
                int biomeColor = antique ? Pinpoint.hexToDecimal("b7743a") : dataBiomeColor != 0 ? dataBiomeColor : clientLevel.calculateBlockTint(pos, BiomeColors.GRASS_COLOR_RESOLVER);
                int numberColor = antique ? Pinpoint.hexToDecimal("e7d1ae") : CommonColors.SOFT_YELLOW;
                int fillerColor = antique ? Pinpoint.hexToDecimal("e7d1ae") : CommonColors.WHITE;

                player.sendOverlayMessage(
                        Component.literal(String.valueOf(pos.getX())).withColor(numberColor).append(Component.literal(", ").withColor(fillerColor))
                                .append(Component.literal(String.valueOf(pos.getY())).withColor(numberColor).append(Component.literal(", ").withColor(fillerColor)))
                                .append(Component.literal(String.valueOf(pos.getZ())).withColor(numberColor).append(Component.literal(" - ").withColor(fillerColor)))
                                .append(Component.translatable("biome." + biome[0] + "." + biome[1]).withColor(biomeColor))
                );
            }

            return level.isClientSide() ? InteractionResult.SUCCESS : InteractionResult.CONSUME;
        }
        return InteractionResult.FAIL;
    }

    @Override
    protected @NonNull VoxelShape getShape(@NonNull BlockState state, @NonNull BlockGetter level, @NonNull BlockPos pos, @NonNull CollisionContext context) {
        return SHAPE;
    }

    @Override
    protected @NonNull MapCodec<? extends BaseEntityBlock> codec() {
        return CODEC;
    }

    @Override
    public @NotNull FluidState getFluidState(BlockState state) {
        return state.getValue(WATERLOGGED) ? Fluids.WATER.getSource(false) : super.getFluidState(state);
    }

    @Override
    protected @NotNull BlockState updateShape(BlockState state, @NotNull LevelReader world, @NotNull ScheduledTickAccess tickView, @NotNull BlockPos pos, @NotNull Direction direction, @NotNull BlockPos neighborPos, @NotNull BlockState neighborState, @NotNull RandomSource random) {
        if (state.getValue(WATERLOGGED)) {
            tickView.scheduleTick(pos, Fluids.WATER, Fluids.WATER.getTickDelay(world));
        }

        return super.updateShape(state, world, tickView, pos, direction, neighborPos, neighborState, random);
    }

    @Override
    public boolean triggerEvent(@NonNull BlockState state, @NonNull Level level, @NonNull BlockPos pos, int eventID, int eventParam) {
        super.triggerEvent(state, level, pos, eventID, eventParam);
        BlockEntity blockEntity = level.getBlockEntity(pos);
        return blockEntity != null && blockEntity.triggerEvent(eventID, eventParam);
    }

    @Override
    public @Nullable BlockEntity newBlockEntity(@NonNull BlockPos worldPosition, @NonNull BlockState blockState) {
        return new GlobeBlockEntity(worldPosition, blockState);
    }
}
