package com.finallion.graveyard.fabric.registry;

import com.finallion.graveyard.fabric.TheGraveyardFabric;
import com.finallion.graveyard.blocks.AltarBlock;
import com.finallion.graveyard.init.TGSounds;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.LevelReader;

import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.world.level.block.IronBarsBlock;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.SimpleWaterloggedBlock;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.TrapDoorBlock;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockSetType;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.level.pathfinder.PathComputationType;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jetbrains.annotations.Nullable;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;

public final class TGFabricBlocks {
    private static final Set<String> COFFINS = Set.of(
            "sarcophagus", "oak_coffin", "spruce_coffin", "birch_coffin", "dark_oak_coffin",
            "jungle_coffin", "acacia_coffin", "warped_coffin", "crimson_coffin", "mangrove_coffin",
            "bamboo_coffin", "cherry_coffin"
    );
    private static final Set<String> GRAVESTONES = Set.of(
            "gravestone", "cobblestone_gravestone", "mossy_cobblestone_gravestone",
            "deepslate_gravestone", "blackstone_gravestone", "cracked_blackstone_gravestone",
            "stone_bricks_gravestone", "mossy_stone_bricks_gravestone", "bricks_gravestone",
            "sandstone_gravestone", "red_sandstone_gravestone", "gilded_blackstone_gravestone",
            "quartz_bricks_gravestone"
    );
    private static final Set<String> URNS = Set.of(
            "black_urn", "brown_urn", "white_urn", "gray_urn", "light_gray_urn", "blue_urn",
            "cyan_urn", "light_blue_urn", "red_urn", "orange_urn", "yellow_urn", "pink_urn",
            "magenta_urn", "purple_urn", "green_urn", "lime_urn", "small_black_urn",
            "small_brown_urn", "small_white_urn", "small_gray_urn", "small_light_gray_urn",
            "small_blue_urn", "small_cyan_urn", "small_light_blue_urn", "small_red_urn",
            "small_orange_urn", "small_yellow_urn", "small_pink_urn", "small_magenta_urn",
            "small_purple_urn", "small_green_urn", "small_lime_urn"
    );
    private static final Set<String> BONE_DISPLAYS = Set.of(
            "skull_with_rib_cage", "leaning_skeleton", "skull_pile", "lying_skeleton",
            "wither_skull_with_rib_cage", "leaning_wither_skeleton", "wither_skull_pile",
            "lying_wither_skeleton", "creeper_skeleton", "skeleton_hand", "wither_skeleton_hand",
            "bone_remains", "wither_bone_remains", "laterally_lying_skeleton",
            "laterally_lying_wither_skeleton", "skull_on_pike", "wither_skull_on_pike",
            "torso_pile", "wither_torso_pile", "hanged_skeleton", "hanged_wither_skeleton"
    );
    private static final Set<String> ALTAR_FRAGMENTS = Set.of("upper_bone_staff", "middle_bone_staff", "lower_bone_staff");

    public static final Map<String, Block> BLOCKS = new LinkedHashMap<>();

    public static void register() {
        if (!BLOCKS.isEmpty()) {
            return;
        }

        for (String path : TGFabricRegistryIds.BLOCK_IDS) {
            BLOCKS.put(path, Registry.register(BuiltInRegistries.BLOCK, id(path), create(path)));
        }

        TheGraveyardFabric.LOGGER.info("Registered {} Graveyard Fabric blocks.", BLOCKS.size());
    }

    public static Block get(String path) {
        return BLOCKS.get(path);
    }

    private static Block create(String path) {
        if (COFFINS.contains(path)) {
            BlockBehaviour.Properties properties = properties(path).noOcclusion().strength(path.equals("sarcophagus") ? 1.5F : 1.0F);
            if (!path.equals("sarcophagus")) {
                properties.ignitedByLava();
            }
            return new SarcophagusFabricBlock(properties, path);
        }
        if (GRAVESTONES.contains(path)) {
            return new GravestoneFabricBlock(properties(path).noCollission().noOcclusion().sound(SoundType.BASALT).strength(1.5F));
        }
        if (URNS.contains(path)) {
            boolean small = path.startsWith("small_");
            return new UrnFabricBlock(properties(path).noOcclusion().sound(SoundType.DECORATED_POT).strength(0.3F), small);
        }
        if (BONE_DISPLAYS.contains(path)) {
            return new HorizontalModelBlock(properties(path).noCollission().noOcclusion().sound(SoundType.BONE_BLOCK), true, SimpleShapes.FULL, SimpleShapes.FULL);
        }
        if (ALTAR_FRAGMENTS.contains(path)) {
            return new OminousBoneStaffFabricBlock(properties(path).noCollission().noOcclusion().sound(SoundType.BONE_BLOCK).lightLevel(state -> 7));
        }

        return switch (path) {
            case "tg_rooted_dirt" -> new Block(copy(path, Blocks.ROOTED_DIRT));
            case "tg_tuff" -> new Block(copy(path, Blocks.TUFF));
            case "tg_moss_block" -> new Block(copy(path, Blocks.MOSS_BLOCK));
            case "tg_deepslate" -> new net.minecraft.world.level.block.RotatedPillarBlock(copy(path, Blocks.DEEPSLATE));
            case "tg_grass_block" -> new SnowyModelBlock(copy(path, Blocks.GRASS_BLOCK));
            case "tg_dirt" -> new Block(copy(path, Blocks.DIRT));
            case "tg_coarse_dirt" -> new Block(copy(path, Blocks.COARSE_DIRT));
            case "tg_andesite" -> new Block(copy(path, Blocks.ANDESITE));
            case "tg_granite" -> new Block(copy(path, Blocks.GRANITE));
            case "tg_diorite" -> new Block(copy(path, Blocks.DIORITE));
            case "tg_stone" -> new Block(copy(path, Blocks.STONE));
            case "tg_podzol" -> new Block(copy(path, Blocks.PODZOL));
            case "dark_iron_bars" -> new FabricIronBarsBlock(properties(path).strength(1.0F).noOcclusion().sound(SoundType.METAL));
            case "dark_iron_trapdoor" -> new FabricTrapDoorBlock(properties(path).requiresCorrectToolForDrops().strength(5.0F).sound(SoundType.METAL).noOcclusion());
            case "dark_iron_door" -> new FabricDoorBlock(properties(path).requiresCorrectToolForDrops().strength(5.0F).sound(SoundType.METAL).noOcclusion());
            case "dark_iron_block" -> new Block(properties(path).requiresCorrectToolForDrops().strength(5.0F, 6.0F).sound(SoundType.METAL));
            case "fire_brazier", "soul_fire_brazier" -> new BrazierFabricBlock(properties(path).strength(1.0F).noOcclusion().sound(SoundType.METAL).lightLevel(BrazierFabricBlock::light));
            case "pedestal" -> new PedestalFabricBlock(properties(path).strength(1.0F).noOcclusion().sound(SoundType.DEEPSLATE));
            case "candle_holder" -> new CandleHolderModelBlock(properties(path).strength(1.0F).noOcclusion().sound(SoundType.METAL));
            case "vase_block" -> new VaseModelBlock(properties(path).instabreak().noCollission().noOcclusion().sound(SoundType.GLASS));
            case "altar" -> new AltarBlock(properties(path).strength(-1.0F, 3600000.0F).noLootTable());
            case "altar_side", "altar_corner" -> new HorizontalModelBlock(properties(path).strength(50.0F, 1200.0F).noLootTable(), true, SimpleShapes.FULL, SimpleShapes.FULL);
            case "altar_center" -> new Block(properties(path).strength(50.0F, 1200.0F).noLootTable());
            case "ossuary" -> new OssuaryFabricBlock(properties(path).requiresCorrectToolForDrops().noOcclusion().strength(3.5F));
            default -> new Block(properties(path));
        };
    }

    private static BlockBehaviour.Properties properties(String path) {
        return BlockBehaviour.Properties.of();
    }

    private static BlockBehaviour.Properties copy(String path, Block block) {
        return BlockBehaviour.Properties.ofFullCopy(block);
    }

    private static ResourceLocation id(String path) {
        return ResourceLocation.fromNamespaceAndPath(TheGraveyardFabric.MOD_ID, path);
    }

    private TGFabricBlocks() {
    }

    private static final class SimpleShapes {
        private static final VoxelShape FULL = Block.box(0.0D, 0.0D, 0.0D, 16.0D, 16.0D, 16.0D);
        private static final VoxelShape GRAVESTONE_NS = Block.box(0.0D, 0.0D, 4.0D, 16.0D, 16.0D, 12.0D);
        private static final VoxelShape GRAVESTONE_EW = Block.box(4.0D, 0.0D, 0.0D, 12.0D, 16.0D, 16.0D);
        private static final VoxelShape COFFIN_NORTH = Block.box(1.0D, 0.0D, 1.0D, 15.0D, 14.0D, 31.0D);
        private static final VoxelShape COFFIN_EAST = Block.box(-15.0D, 0.0D, 1.0D, 15.0D, 14.0D, 15.0D);
    }
}

class HorizontalModelBlock extends Block {
    static final EnumProperty<Direction> FACING = BlockStateProperties.HORIZONTAL_FACING;
    private final boolean oppositePlacement;
    private final VoxelShape northSouthShape;
    private final VoxelShape eastWestShape;

    HorizontalModelBlock(BlockBehaviour.Properties properties, boolean oppositePlacement, VoxelShape northSouthShape, VoxelShape eastWestShape) {
        super(properties);
        this.oppositePlacement = oppositePlacement;
        this.northSouthShape = northSouthShape;
        this.eastWestShape = eastWestShape;
        registerDefaultState(getStateDefinition().any().setValue(FACING, Direction.NORTH));
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        Direction direction = context.getHorizontalDirection();
        return defaultBlockState().setValue(FACING, oppositePlacement ? direction.getOpposite() : direction);
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter getter, BlockPos pos, CollisionContext context) {
        Direction direction = state.getValue(FACING);
        return direction == Direction.EAST || direction == Direction.WEST ? eastWestShape : northSouthShape;
    }

    @Override
    protected VoxelShape getCollisionShape(BlockState state, BlockGetter getter, BlockPos pos, CollisionContext context) {
        return getShape(state, getter, pos, context);
    }

    @Override
    protected BlockState rotate(BlockState state, Rotation rotation) {
        return state.setValue(FACING, rotation.rotate(state.getValue(FACING)));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING);
    }
}

class SnowyModelBlock extends Block {
    static final BooleanProperty SNOWY = BlockStateProperties.SNOWY;

    SnowyModelBlock(BlockBehaviour.Properties properties) {
        super(properties);
        registerDefaultState(getStateDefinition().any().setValue(SNOWY, false));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(SNOWY);
    }
}

class BloodyModelBlock extends Block {
    static final BooleanProperty BLOODY = BooleanProperty.create("bloody");

    BloodyModelBlock(BlockBehaviour.Properties properties) {
        super(properties);
        registerDefaultState(getStateDefinition().any().setValue(BLOODY, false));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(BLOODY);
    }
}

class OminousBoneStaffFabricBlock extends HorizontalModelBlock implements SimpleWaterloggedBlock {
    static final BooleanProperty WATERLOGGED = BlockStateProperties.WATERLOGGED;

    OminousBoneStaffFabricBlock(BlockBehaviour.Properties properties) {
        super(properties, true, Block.box(0.0D, 0.0D, 0.0D, 16.0D, 16.0D, 16.0D), Block.box(0.0D, 0.0D, 0.0D, 16.0D, 16.0D, 16.0D));
        registerDefaultState(defaultBlockState().setValue(WATERLOGGED, false));
    }

    @Override
    public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
        if (level.getGameTime() % 25 == 0) {
            level.playLocalSound(pos.getX() + 0.5D, pos.getY() + 0.5D, pos.getZ() + 0.5D, TGSounds.BONE_AMBIENT.get(), SoundSource.BLOCKS, 0.5F, random.nextFloat() * 0.4F + 0.8F, false);
        }
    }

    @Override
    public void setPlacedBy(Level level, BlockPos pos, BlockState state, @Nullable LivingEntity placer, ItemStack stack) {
        level.playSound(null, pos, TGSounds.BONE_PLACED.get(), SoundSource.BLOCKS, 15.0F, 1.5F);
        super.setPlacedBy(level, pos, state, placer, stack);
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        FluidState fluidState = context.getLevel().getFluidState(context.getClickedPos());
        return super.getStateForPlacement(context).setValue(WATERLOGGED, fluidState.getType() == Fluids.WATER);
    }

    @Override
    protected FluidState getFluidState(BlockState state) {
        return state.getValue(WATERLOGGED) ? Fluids.WATER.getSource(false) : super.getFluidState(state);
    }

    @Override
    protected BlockState updateShape(BlockState state, Direction direction, BlockState neighborState, LevelAccessor level, BlockPos pos, BlockPos neighborPos) {
        if (state.getValue(WATERLOGGED)) {
            level.scheduleTick(pos, Fluids.WATER, Fluids.WATER.getTickDelay(level));
        }
        return super.updateShape(state, direction, neighborState, level, pos, neighborPos);
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        super.createBlockStateDefinition(builder);
        builder.add(WATERLOGGED);
    }
}

class PedestalFabricBlock extends Block implements SimpleWaterloggedBlock {
    static final BooleanProperty WATERLOGGED = BlockStateProperties.WATERLOGGED;
    private static final VoxelShape SHAPE = Block.box(2.0D, 0.0D, 2.0D, 14.0D, 16.0D, 14.0D);

    PedestalFabricBlock(BlockBehaviour.Properties properties) {
        super(properties);
        registerDefaultState(getStateDefinition().any().setValue(WATERLOGGED, false));
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter getter, BlockPos pos, CollisionContext context) {
        return SHAPE;
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        FluidState fluidState = context.getLevel().getFluidState(context.getClickedPos());
        return defaultBlockState().setValue(WATERLOGGED, fluidState.getType() == Fluids.WATER);
    }

    @Override
    protected FluidState getFluidState(BlockState state) {
        return state.getValue(WATERLOGGED) ? Fluids.WATER.getSource(false) : super.getFluidState(state);
    }

    @Override
    protected BlockState updateShape(BlockState state, Direction direction, BlockState neighborState, LevelAccessor level, BlockPos pos, BlockPos neighborPos) {
        if (state.getValue(WATERLOGGED)) {
            level.scheduleTick(pos, Fluids.WATER, Fluids.WATER.getTickDelay(level));
        }
        return direction == Direction.DOWN ? state : super.updateShape(state, direction, neighborState, level, pos, neighborPos);
    }

    @Override
    protected boolean isPathfindable(BlockState state, PathComputationType pathComputationType) {
        return false;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(WATERLOGGED);
    }
}

class UrnModelBlock extends HorizontalModelBlock implements SimpleWaterloggedBlock {
    static final BooleanProperty WATERLOGGED = BlockStateProperties.WATERLOGGED;
    static final BooleanProperty OPEN = BlockStateProperties.OPEN;
    private static final VoxelShape LARGE_URN = Block.box(2.0D, 0.0D, 2.0D, 14.0D, 16.0D, 14.0D);
    private static final VoxelShape SMALL_URN = Block.box(3.0D, 0.0D, 3.0D, 13.0D, 10.0D, 13.0D);

    UrnModelBlock(BlockBehaviour.Properties properties, boolean small) {
        super(properties, true, small ? SMALL_URN : LARGE_URN, small ? SMALL_URN : LARGE_URN);
        registerDefaultState(defaultBlockState().setValue(WATERLOGGED, false).setValue(OPEN, false));
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        FluidState fluidState = context.getLevel().getFluidState(context.getClickedPos());
        return super.getStateForPlacement(context).setValue(WATERLOGGED, fluidState.getType() == Fluids.WATER);
    }

    @Override
    protected FluidState getFluidState(BlockState state) {
        return state.getValue(WATERLOGGED) ? Fluids.WATER.getSource(false) : super.getFluidState(state);
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        super.createBlockStateDefinition(builder);
        builder.add(WATERLOGGED, OPEN);
    }
}

class VaseModelBlock extends Block implements SimpleWaterloggedBlock {
    static final IntegerProperty CANDLES = BlockStateProperties.CANDLES;
    static final BooleanProperty WATERLOGGED = BlockStateProperties.WATERLOGGED;
    private static final VoxelShape ONE = Block.box(4.0D, 0.0D, 4.0D, 12.0D, 12.0D, 12.0D);
    private static final VoxelShape TWO = Block.box(3.0D, 0.0D, 3.0D, 13.0D, 15.0D, 13.0D);
    private static final VoxelShape FULL = Block.box(0.0D, 0.0D, 0.0D, 16.0D, 16.0D, 16.0D);

    VaseModelBlock(BlockBehaviour.Properties properties) {
        super(properties);
        registerDefaultState(getStateDefinition().any().setValue(CANDLES, 1).setValue(WATERLOGGED, false));
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        BlockState existing = context.getLevel().getBlockState(context.getClickedPos());
        if (existing.is(this)) {
            return existing.setValue(CANDLES, Math.min(4, existing.getValue(CANDLES) + 1));
        }
        FluidState fluidState = context.getLevel().getFluidState(context.getClickedPos());
        return defaultBlockState().setValue(WATERLOGGED, fluidState.getType() == Fluids.WATER);
    }

    @Override
    protected boolean canBeReplaced(BlockState state, BlockPlaceContext context) {
        return context.getItemInHand().getItem() == asItem() && state.getValue(CANDLES) < 4 || super.canBeReplaced(state, context);
    }

    @Override
    protected boolean canSurvive(BlockState state, LevelReader level, BlockPos pos) {
        return Block.canSupportCenter(level, pos.below(), Direction.UP);
    }

    @Override
    protected VoxelShape getCollisionShape(BlockState state, BlockGetter getter, BlockPos pos, CollisionContext context) {
        int candles = state.getValue(CANDLES);
        if (candles == 1) {
            return ONE;
        }
        if (candles == 2) {
            return TWO;
        }
        return FULL;
    }

    @Override
    protected FluidState getFluidState(BlockState state) {
        return state.getValue(WATERLOGGED) ? Fluids.WATER.getSource(false) : super.getFluidState(state);
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(CANDLES, WATERLOGGED);
    }
}

class BrazierModelBlock extends Block implements SimpleWaterloggedBlock {
    static final BooleanProperty LIT = BlockStateProperties.LIT;
    static final BooleanProperty WATERLOGGED = BlockStateProperties.WATERLOGGED;
    private static final VoxelShape SHAPE = Block.box(0.0D, 0.0D, 0.0D, 15.0D, 16.0D, 15.0D);

    BrazierModelBlock(BlockBehaviour.Properties properties) {
        super(properties);
        registerDefaultState(getStateDefinition().any().setValue(LIT, false).setValue(WATERLOGGED, false));
    }

    static int light(BlockState state) {
        return state.getValue(LIT) ? 11 : 0;
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        FluidState fluidState = context.getLevel().getFluidState(context.getClickedPos());
        return defaultBlockState().setValue(WATERLOGGED, fluidState.getType() == Fluids.WATER);
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter getter, BlockPos pos, CollisionContext context) {
        return SHAPE;
    }

    @Override
    protected FluidState getFluidState(BlockState state) {
        return state.getValue(WATERLOGGED) ? Fluids.WATER.getSource(false) : super.getFluidState(state);
    }

    @Override
    protected BlockState updateShape(BlockState state, Direction direction, BlockState neighborState, LevelAccessor level, BlockPos pos, BlockPos neighborPos) {
        if (state.getValue(WATERLOGGED)) {
            level.scheduleTick(pos, Fluids.WATER, Fluids.WATER.getTickDelay(level));
        }
        return super.updateShape(state, direction, neighborState, level, pos, neighborPos);
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(LIT, WATERLOGGED);
    }
}

class CandleHolderModelBlock extends HorizontalModelBlock implements SimpleWaterloggedBlock {
    static final BooleanProperty WATERLOGGED = BlockStateProperties.WATERLOGGED;
    private static final VoxelShape NORTH = Block.box(4.0D, 2.0D, 0.0D, 12.0D, 16.0D, 11.0D);
    private static final VoxelShape SOUTH = Block.box(4.0D, 2.0D, 5.0D, 12.0D, 16.0D, 16.0D);
    private static final VoxelShape EAST = Block.box(5.0D, 2.0D, 4.0D, 16.0D, 16.0D, 12.0D);
    private static final VoxelShape WEST = Block.box(0.0D, 2.0D, 4.0D, 11.0D, 16.0D, 12.0D);

    CandleHolderModelBlock(BlockBehaviour.Properties properties) {
        super(properties, false, NORTH, EAST);
        registerDefaultState(defaultBlockState().setValue(WATERLOGGED, false));
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter getter, BlockPos pos, CollisionContext context) {
        return switch (state.getValue(FACING)) {
            case SOUTH -> SOUTH;
            case EAST -> EAST;
            case WEST -> WEST;
            default -> NORTH;
        };
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        FluidState fluidState = context.getLevel().getFluidState(context.getClickedPos());
        return super.getStateForPlacement(context).setValue(WATERLOGGED, fluidState.getType() == Fluids.WATER);
    }

    @Override
    protected FluidState getFluidState(BlockState state) {
        return state.getValue(WATERLOGGED) ? Fluids.WATER.getSource(false) : super.getFluidState(state);
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        super.createBlockStateDefinition(builder);
        builder.add(WATERLOGGED);
    }
}

class FabricIronBarsBlock extends IronBarsBlock {
    FabricIronBarsBlock(BlockBehaviour.Properties properties) {
        super(properties);
    }
}

class FabricDoorBlock extends DoorBlock {
    FabricDoorBlock(BlockBehaviour.Properties properties) {
        super(BlockSetType.IRON, properties);
    }
}

class FabricTrapDoorBlock extends TrapDoorBlock {
    FabricTrapDoorBlock(BlockBehaviour.Properties properties) {
        super(BlockSetType.IRON, properties);
    }
}
