package com.finallion.graveyard.fabric.registry;

import com.finallion.graveyard.blockentities.enums.SarcophagusPart;
import com.finallion.graveyard.entities.WraithEntity;
import com.finallion.graveyard.fabric.TheGraveyardFabric;
import com.finallion.graveyard.fabric.blockentity.SarcophagusFabricBlockEntity;
import com.finallion.graveyard.init.TGAdvancements;
import com.finallion.graveyard.init.TGEntities;
import com.mojang.serialization.MapCodec;
import it.unimi.dsi.fastutil.floats.Float2FloatFunction;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.stats.Stats;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.Container;
import net.minecraft.world.Containers;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.LevelAccessor;

import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.DoubleBlockCombiner;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.SimpleWaterloggedBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.entity.LidBlockEntity;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.DirectionProperty;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.level.pathfinder.PathComputationType;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

import java.util.Random;
import java.util.function.BiPredicate;

public class SarcophagusFabricBlock extends BaseEntityBlock implements SimpleWaterloggedBlock {
    public static final DirectionProperty FACING = HorizontalDirectionalBlock.FACING;
    public static final EnumProperty<SarcophagusPart> PART = EnumProperty.create("part", SarcophagusPart.class);
    public static final BooleanProperty WATERLOGGED = BlockStateProperties.WATERLOGGED;
    public static final BooleanProperty OPEN = BlockStateProperties.OPEN;
    public static final BooleanProperty PLAYER_PLACED = BlockStateProperties.LOCKED;
    public static final BooleanProperty IS_COFFIN = BlockStateProperties.LIT;

    private final String lidModel;
    private final String baseModel;
    private final String path;
    private final boolean coffin;

    SarcophagusFabricBlock(BlockBehaviour.Properties properties, String path) {
        super(properties);
        this.path = path;
        coffin = path.endsWith("_coffin");
        lidModel = path + "_lid";
        baseModel = path + "_base";
        registerDefaultState(getStateDefinition().any()
                .setValue(FACING, Direction.NORTH)
                .setValue(PART, SarcophagusPart.FOOT)
                .setValue(WATERLOGGED, false)
                .setValue(OPEN, false)
                .setValue(PLAYER_PLACED, false)
                .setValue(IS_COFFIN, coffin));
        TheGraveyardFabric.LOGGER.info("Constructed Graveyard coffin/sarcophagus block id=graveyard:{} baseModel=graveyard:{} lidModel=graveyard:{}", path, baseModel, lidModel);
    }

    @Override
    protected MapCodec<? extends BaseEntityBlock> codec() {
        return MapCodec.unit(this);
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter getter, BlockPos pos, CollisionContext context) {
        return TGFabricShapes.COFFIN_SHAPE;
    }

    @Override
    protected VoxelShape getCollisionShape(BlockState state, BlockGetter getter, BlockPos pos, CollisionContext context) {
        return getShape(state, getter, pos, context);
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        TheGraveyardFabric.LOGGER.info("Creating Graveyard coffin/sarcophagus block entity block=graveyard:{} pos={} part={} facing={}", path, pos, state.getValue(PART), state.getValue(FACING));
        return new SarcophagusFabricBlockEntity(pos, state);
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (level.isClientSide()) {
            return InteractionResult.CONSUME;
        }

        BlockPos menuPos = pos;
        if (state.getValue(PART) == SarcophagusPart.HEAD) {
            menuPos = pos.relative(state.getValue(FACING).getOpposite());
        }

        BlockEntity blockEntity = level.getBlockEntity(menuPos);
        if (blockEntity instanceof SarcophagusFabricBlockEntity sarcophagus) {
            player.openMenu(sarcophagus);
            player.awardStat(Stats.OPEN_CHEST);
        }

        spawnGhost(state, level, pos, player, new Random());
        return InteractionResult.CONSUME;
    }

    private static Direction getNeighbourDirection(SarcophagusPart part, Direction direction) {
        return part == SarcophagusPart.FOOT ? direction : direction.getOpposite();
    }

    private static Direction getDirectionTowardsOtherPart(SarcophagusPart part, Direction direction) {
        return part == SarcophagusPart.FOOT ? direction : direction.getOpposite();
    }

    static void spawnGhost(BlockState state, Level level, BlockPos pos, Player player, Random random) {
        if (!state.getValue(PLAYER_PLACED) && random.nextInt(4) == 0 && pos.getY() < 62) {
            BlockPos entityPos = pos;
            for (int i = 0; i < 10; i++) {
                entityPos = player.getOnPos().offset(-2 + random.nextInt(5), 1, -2 + random.nextInt(5));
                if (level.getBlockState(entityPos).isAir() && level.getBlockState(entityPos.above()).isAir()) {
                    break;
                }
            }

            WraithEntity ghost = TGEntities.WRAITH.get().create(level);
            if (ghost != null) {
                ghost.setPos(entityPos.getX() + 0.5D, entityPos.getY(), entityPos.getZ() + 0.5D);
                level.addFreshEntity(ghost);
            }

            level.setBlock(pos, state.setValue(PLAYER_PLACED, true), 3);
            BlockPos otherPartPos = pos.relative(getDirectionTowardsOtherPart(state.getValue(PART), state.getValue(FACING)));
            BlockState otherPart = level.getBlockState(otherPartPos);
            if (otherPart.is(state.getBlock())) {
                level.setBlock(otherPartPos, otherPart.setValue(PLAYER_PLACED, true), 3);
            }

            if (player instanceof ServerPlayer serverPlayer) {
                TGAdvancements.SPAWN_WRAITH.trigger(serverPlayer);
            }
        }
    }

    @Override
    protected BlockState updateShape(BlockState state, Direction direction, BlockState neighborState, LevelAccessor level, BlockPos pos, BlockPos neighborPos) {
        if (state.getValue(WATERLOGGED)) {
            level.scheduleTick(pos, Fluids.WATER, Fluids.WATER.getTickDelay(level));
        }

        if (direction == getNeighbourDirection(state.getValue(PART), state.getValue(FACING))) {
            return neighborState.is(this) && neighborState.getValue(PART) != state.getValue(PART) ? state : Blocks.AIR.defaultBlockState();
        }

        return super.updateShape(state, direction, neighborState, level, pos, neighborPos);
    }

    @Override
    protected FluidState getFluidState(BlockState state) {
        return state.getValue(WATERLOGGED) ? Fluids.WATER.getSource(false) : super.getFluidState(state);
    }

    @Override
    protected void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean moved) {
        BlockEntity blockEntity = level.getBlockEntity(pos);
        if (blockEntity instanceof Container container) {
            Containers.dropContents(level, pos, container);
            level.updateNeighbourForOutputSignal(pos, this);
        }
        super.onRemove(state, level, pos, newState, moved);
    }

    @Override
    protected void tick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        BlockEntity blockEntity = level.getBlockEntity(pos);
        if (blockEntity instanceof SarcophagusFabricBlockEntity sarcophagus) {
            sarcophagus.recheckOpen();
        }
    }

    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> blockEntityType) {
        return level.isClientSide() ? createTickerHelper(blockEntityType, TGFabricBlockEntities.SARCOPHAGUS_BLOCK_ENTITY, SarcophagusFabricBlockEntity::lidAnimateTick) : null;
    }

    @Override
    public void setPlacedBy(Level level, BlockPos pos, BlockState state, LivingEntity placer, ItemStack stack) {
        super.setPlacedBy(level, pos, state, placer, stack);
        TheGraveyardFabric.LOGGER.info("Placed Graveyard coffin/sarcophagus block block=graveyard:{} pos={} side={} part={} facing={}", path, pos, level.isClientSide() ? "client" : "server", state.getValue(PART), state.getValue(FACING));
        if (!level.isClientSide()) {
            BlockPos headPos = pos.relative(state.getValue(FACING));
            BlockState footState = state.setValue(PLAYER_PLACED, true);
            BlockState headState = footState.setValue(PART, SarcophagusPart.HEAD);
            level.setBlock(pos, footState, 3);
            level.setBlock(headPos, headState, 3);
            level.updateNeighborsAt(pos, Blocks.AIR);
            footState.updateNeighbourShapes(level, pos, 3);
        }

        BlockEntity blockEntity = level.getBlockEntity(pos);
        if (blockEntity instanceof SarcophagusFabricBlockEntity) {
            blockEntity.applyComponentsFromItemStack(stack);
        }
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        FluidState fluidState = context.getLevel().getFluidState(context.getClickedPos());
        Direction direction = context.getHorizontalDirection();
        BlockPos pos = context.getClickedPos();
        BlockPos headPos = pos.relative(direction);
        Level level = context.getLevel();
        return level.getBlockState(headPos).canBeReplaced(context) && level.getWorldBorder().isWithinBounds(headPos)
                ? defaultBlockState()
                .setValue(FACING, direction)
                .setValue(PART, SarcophagusPart.FOOT)
                .setValue(WATERLOGGED, fluidState.getType() == Fluids.WATER)
                .setValue(OPEN, false)
                .setValue(PLAYER_PLACED, false)
                .setValue(IS_COFFIN, coffin)
                : null;
    }

    @Override
    protected RenderShape getRenderShape(BlockState state) {
        return RenderShape.INVISIBLE;
    }

    @Override
    protected boolean isPathfindable(BlockState state, PathComputationType pathComputationType) {
        return false;
    }

    @Override
    protected BlockState rotate(BlockState state, Rotation rotation) {
        return state.setValue(FACING, rotation.rotate(state.getValue(FACING)));
    }

    @Override
    protected BlockState mirror(BlockState state, Mirror mirror) {
        return state.rotate(mirror.getRotation(state.getValue(FACING)));
    }

    @Override
    public long getSeed(BlockState state, BlockPos pos) {
        BlockPos seedPos = pos.relative(state.getValue(FACING), state.getValue(PART) == SarcophagusPart.HEAD ? 0 : 1);
        return Mth.getSeed(seedPos.getX(), pos.getY(), seedPos.getZ());
    }

    @Override
    public BlockState playerWillDestroy(Level level, BlockPos pos, BlockState state, Player player) {
        if (!level.isClientSide() && player.isCreative()) {
            SarcophagusPart part = state.getValue(PART);
            if (part == SarcophagusPart.FOOT) {
                BlockPos otherPos = pos.relative(getNeighbourDirection(part, state.getValue(FACING)));
                BlockState otherState = level.getBlockState(otherPos);
                if (otherState.is(this) && otherState.getValue(PART) == SarcophagusPart.HEAD) {
                    level.setBlock(otherPos, Blocks.AIR.defaultBlockState(), 35);
                    level.levelEvent(player, 2001, otherPos, Block.getId(otherState));
                }
            }
        }

        return super.playerWillDestroy(level, pos, state, player);
    }

    public static DoubleBlockCombiner.BlockType getBlockType(BlockState state) {
        return state.getValue(PART) == SarcophagusPart.HEAD ? DoubleBlockCombiner.BlockType.FIRST : DoubleBlockCombiner.BlockType.SECOND;
    }

    public static Direction getConnectedDirection(BlockState state) {
        Direction direction = state.getValue(FACING);
        return state.getValue(PART) == SarcophagusPart.HEAD ? direction.getOpposite() : direction;
    }

    public static DoubleBlockCombiner.Combiner<SarcophagusFabricBlockEntity, Float2FloatFunction> opennessCombiner(final LidBlockEntity fallback) {
        return new DoubleBlockCombiner.Combiner<>() {
            @Override
            public Float2FloatFunction acceptDouble(SarcophagusFabricBlockEntity first, SarcophagusFabricBlockEntity second) {
                return tickDelta -> Math.max(first.getOpenNess(tickDelta), second.getOpenNess(tickDelta));
            }

            @Override
            public Float2FloatFunction acceptSingle(SarcophagusFabricBlockEntity single) {
                return single::getOpenNess;
            }

            @Override
            public Float2FloatFunction acceptNone() {
                return fallback::getOpenNess;
            }
        };
    }

    public DoubleBlockCombiner.NeighborCombineResult<? extends SarcophagusFabricBlockEntity> combine(BlockState state, Level level, BlockPos pos, boolean ignoreBlocked) {
        BiPredicate<LevelAccessor, BlockPos> predicate = (world, blockPos) -> false;
        return DoubleBlockCombiner.combineWithNeigbour(TGFabricBlockEntities.SARCOPHAGUS_BLOCK_ENTITY, SarcophagusFabricBlock::getBlockType, SarcophagusFabricBlock::getConnectedDirection, FACING, state, level, pos, predicate);
    }

    public String getLid() {
        return lidModel;
    }

    public String getBase() {
        return baseModel;
    }

    public ResourceLocation getModelResource() {
        return ResourceLocation.fromNamespaceAndPath(TheGraveyardFabric.MOD_ID, baseModel);
    }

    public ResourceLocation getLidModelResource() {
        return ResourceLocation.fromNamespaceAndPath(TheGraveyardFabric.MOD_ID, lidModel);
    }

    public ResourceLocation getTextureResource() {
        return ResourceLocation.fromNamespaceAndPath(TheGraveyardFabric.MOD_ID, "textures/block/" + path + ".png");
    }

    public ResourceLocation getAnimationResource() {
        return null;
    }

    public String getPath() {
        return path;
    }

    @Override
    protected boolean hasAnalogOutputSignal(BlockState state) {
        return true;
    }

    @Override
    protected int getAnalogOutputSignal(BlockState state, Level level, BlockPos pos) {
        return AbstractContainerMenu.getRedstoneSignalFromBlockEntity(level.getBlockEntity(pos));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(WATERLOGGED, OPEN, FACING, PART, PLAYER_PLACED, IS_COFFIN);
    }
}
