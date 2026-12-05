package net.bigchicken.bigchickenblocks.customBlocks;

import com.mojang.serialization.MapCodec;
import net.bigchicken.bigchickenblocks.BigChickenBlocksRegistries;
import net.bigchicken.bigchickenblocks.BigChickenGameRules;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.component.DataComponents;
import net.minecraft.resources.Identifier;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.ScheduledTickAccess;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.SimpleWaterloggedBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.level.block.state.properties.Half;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.level.block.state.properties.StairsShape;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.phys.shapes.BooleanOp;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jetbrains.annotations.Nullable;

import java.util.Objects;
import java.util.Optional;

public class CustomBlock extends BaseEntityBlock implements SimpleWaterloggedBlock {
    public static final EnumProperty<Direction> FACING = BlockStateProperties.HORIZONTAL_FACING;
    public static final EnumProperty<Half> HALF = BlockStateProperties.HALF;
    /** Stair corner shape. Only stair-like definitions ever leave {@link StairsShape#STRAIGHT}. */
    public static final EnumProperty<StairsShape> SHAPE = BlockStateProperties.STAIRS_SHAPE;
    /** True when two half blocks have been stacked into one full block. */
    public static final BooleanProperty DOUBLE = BooleanProperty.create("double");
    /** Vanilla waterlogged flag. Baked into the state on placement, so both sides agree. */
    public static final BooleanProperty WATERLOGGED = BlockStateProperties.WATERLOGGED;
    /**
     * Whether this stair takes part in corner connections. Baked into the state on placement
     * (game rule + {@code stair_connecting} JSON flag) so the client never has to read a game rule.
     */
    public static final BooleanProperty CONNECTS = BooleanProperty.create("connects");
    /** Emitted light level (0-15), baked from definition at placement. */
    public static final IntegerProperty LIGHT = IntegerProperty.create("light", 0, 15);
    public static final MapCodec<CustomBlock> CODEC = simpleCodec(CustomBlock::new);

    public CustomBlock(Properties properties) {
        super(properties);
        this.registerDefaultState(this.stateDefinition.any()
                .setValue(FACING, Direction.NORTH)
                .setValue(HALF, Half.BOTTOM)
                .setValue(SHAPE, StairsShape.STRAIGHT)
                .setValue(DOUBLE, false)
                .setValue(WATERLOGGED, false)
                .setValue(CONNECTS, false)
                .setValue(LIGHT, 0));
    }

    @Override
    protected MapCodec<? extends BaseEntityBlock> codec() {
        return CODEC;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING, HALF, SHAPE, DOUBLE, WATERLOGGED, CONNECTS, LIGHT);
    }

    @Nullable
    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        Level level = context.getLevel();
        BlockPos pos = context.getClickedPos();
        BlockState existing = level.getBlockState(pos);
        ItemStack stack = context.getItemInHand();

        // Same as vanilla slabs: placing the same slab onto an existing half block makes a full
        // block. Every other definition (stairs, furniture, ...) simply does not merge.
        if (existing.is(this)
                && existing.hasProperty(DOUBLE) && !existing.getValue(DOUBLE)
                && sameDefinition(context, stack)
                && isSlabLike(level, pos)) {
            return existing.setValue(DOUBLE, true);
        }

        // Vanilla stairs store the direction the player is looking, so the step goes up away from you.
        Direction facing = context.getHorizontalDirection();
        Direction clickedFace = context.getClickedFace();
        boolean bottom = clickedFace != Direction.DOWN
                && (clickedFace == Direction.UP
                || !(context.getClickLocation().y - (double) pos.getY() > 0.5));

        Optional<CustomBlockDefinition> definition = definitionOf(level, stack);
        // Game rule and JSON flag both have to allow it. The result is baked into the block state,
        // because game rules only exist on the server and the state is what the client sees.
        boolean waterloggable = definition.map(CustomBlockDefinition::waterloggable).orElse(true)
                && BigChickenGameRules.waterlogging(level);
        boolean waterlogged = waterloggable && level.getFluidState(pos).getType() == Fluids.WATER;
        boolean connects = definition.map(d -> d.isStairsLike() && d.stairConnecting()).orElse(false)
                && BigChickenGameRules.stairConnecting(level);

        int light = definition.map(CustomBlockDefinition::lightLevel).orElse(0);
        light = Math.max(0, Math.min(15, light));

        BlockState state = this.defaultBlockState()
                .setValue(FACING, facing)
                .setValue(HALF, bottom ? Half.BOTTOM : Half.TOP)
                .setValue(SHAPE, StairsShape.STRAIGHT)
                .setValue(DOUBLE, false)
                .setValue(WATERLOGGED, waterlogged)
                .setValue(CONNECTS, connects)
                .setValue(LIGHT, light);

        java.util.Optional<java.util.List<Identifier>> allowed = definition.flatMap(CustomBlockDefinition::canPlaceOn);
        if (allowed.isPresent()) {
            Identifier belowId = net.minecraft.core.registries.BuiltInRegistries.BLOCK.getKey(level.getBlockState(pos.below()).getBlock());
            if (!allowed.get().contains(belowId)) {
                return null;
            }
        }

        if (connects) {
            state = state.setValue(SHAPE, getStairsShape(state, level, pos));
        }
        return state;
    }

    @Override
    protected boolean canBeReplaced(BlockState state, BlockPlaceContext context) {
        if (state.getValue(DOUBLE)) return false;

        ItemStack stack = context.getItemInHand();
        if (!stack.is(this.asItem())) return false;
        if (!sameDefinition(context, stack)) return false;
        // Only slab-like blocks stack into a full block.
        if (!isSlabLike(context.getLevel(), context.getClickedPos())) return false;

        if (context.replacingClickedOnBlock()) {
            boolean upper = context.getClickLocation().y - context.getClickedPos().getY() > 0.5;
            Direction face = context.getClickedFace();
            return state.getValue(HALF) == Half.BOTTOM
                    ? face == Direction.UP || upper && face.getAxis().isHorizontal()
                    : face == Direction.DOWN || !upper && face.getAxis().isHorizontal();
        }
        return true;
    }

    private static boolean isSlabLike(BlockGetter level, BlockPos pos) {
        return level.getBlockEntity(pos) instanceof CustomBlockEntity blockEntity && blockEntity.isSlabLike();
    }

    /**
     * Waterlogging is allowed when the game rule is on and the placed definition did not opt out.
     * Only ever called on the server, where game rules exist.
     */
    private static boolean allowsWaterlogging(BlockGetter level, BlockPos pos) {
        if (level instanceof Level world && !BigChickenGameRules.waterlogging(world)) return false;
        return !(level.getBlockEntity(pos) instanceof CustomBlockEntity blockEntity) || blockEntity.isWaterloggable();
    }

    @Override
    public boolean canPlaceLiquid(@Nullable LivingEntity entity, BlockGetter level, BlockPos pos, BlockState state, Fluid fluid) {
        return fluid == Fluids.WATER
                && !state.getValue(WATERLOGGED)
                && allowsWaterlogging(level, pos);
    }

    @Override
    public boolean placeLiquid(LevelAccessor level, BlockPos pos, BlockState state, FluidState fluidState) {
        if (!canPlaceLiquid(null, level, pos, state, fluidState.getType())) return false;
        if (!level.isClientSide()) {
            level.setBlock(pos, state.setValue(WATERLOGGED, true), Block.UPDATE_ALL);
            level.scheduleTick(pos, fluidState.getType(), fluidState.getType().getTickDelay(level));
        }
        return true;
    }

    @Override
    protected FluidState getFluidState(BlockState state) {
        return state.getValue(WATERLOGGED) ? Fluids.WATER.getSource(false) : super.getFluidState(state);
    }

    private static Optional<CustomBlockDefinition> definitionOf(Level level, ItemStack stack) {
        Identifier id = itemDefinition(stack);
        if (id == null) return Optional.empty();
        Optional<CustomBlockDefinition> fromRegistry = level.registryAccess()
                .lookup(BigChickenBlocksRegistries.CUSTOM_BLOCK_REGISTRY_KEY)
                .flatMap(registry -> registry.getOptional(id));
        if (fromRegistry.isPresent()) {
            return fromRegistry;
        }
        return CustomBlockDataLoader.get(id);
    }

    private static boolean sameDefinition(BlockPlaceContext context, ItemStack stack) {
        if (!(context.getLevel().getBlockEntity(context.getClickedPos()) instanceof CustomBlockEntity blockEntity)) {
            return true;
        }
        return Objects.equals(blockEntity.getDefinitionId(), itemDefinition(stack));
    }

    @Nullable
    private static Identifier itemDefinition(ItemStack stack) {
        var data = stack.get(DataComponents.BLOCK_ENTITY_DATA);
        if (data == null) return null;
        return data.copyTagWithoutId().getString("definition").map(Identifier::tryParse).orElse(null);
    }

    @Override
    protected BlockState rotate(BlockState state, Rotation rotation) {
        return state.setValue(FACING, rotation.rotate(state.getValue(FACING)));
    }

    @Override
    protected BlockState mirror(BlockState state, Mirror mirror) {
        // Ported from vanilla stairs: mirroring has to flip the corner shape as well.
        Direction facing = state.getValue(FACING);
        StairsShape shape = state.getValue(SHAPE);
        switch (mirror) {
            case LEFT_RIGHT:
                if (facing.getAxis() == Direction.Axis.Z) {
                    return switch (shape) {
                        case OUTER_LEFT -> state.rotate(Rotation.CLOCKWISE_180).setValue(SHAPE, StairsShape.OUTER_RIGHT);
                        case OUTER_RIGHT -> state.rotate(Rotation.CLOCKWISE_180).setValue(SHAPE, StairsShape.OUTER_LEFT);
                        case INNER_LEFT -> state.rotate(Rotation.CLOCKWISE_180).setValue(SHAPE, StairsShape.INNER_RIGHT);
                        case INNER_RIGHT -> state.rotate(Rotation.CLOCKWISE_180).setValue(SHAPE, StairsShape.INNER_LEFT);
                        case STRAIGHT -> state.rotate(Rotation.CLOCKWISE_180);
                    };
                }
                break;
            case FRONT_BACK:
                if (facing.getAxis() == Direction.Axis.X) {
                    return switch (shape) {
                        case STRAIGHT, INNER_LEFT, INNER_RIGHT -> state.rotate(Rotation.CLOCKWISE_180);
                        case OUTER_LEFT -> state.rotate(Rotation.CLOCKWISE_180).setValue(SHAPE, StairsShape.OUTER_RIGHT);
                        case OUTER_RIGHT -> state.rotate(Rotation.CLOCKWISE_180).setValue(SHAPE, StairsShape.OUTER_LEFT);
                    };
                }
                break;
        }
        return state.rotate(mirror.getRotation(facing));
    }

    @Nullable
    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new CustomBlockEntity(pos, state);
    }

    @Override
    public void setPlacedBy(Level level, BlockPos pos, BlockState state, @Nullable LivingEntity placer, ItemStack stack) {
        super.setPlacedBy(level, pos, state, placer, stack);
        // The block entity only receives its definition after the block state is placed, so the
        // corner shape is computed again here (which also refreshes the neighbouring stairs).
        if (!level.isClientSide()) {
            refreshStairsShape(level, pos);
            if (level instanceof net.minecraft.server.level.ServerLevel serverLevel
                    && level.getBlockEntity(pos) instanceof CustomBlockEntity custom) {
                Player p = placer instanceof Player ? (Player) placer : null;
                custom.getDefinition().ifPresent(def ->
                        runBlockAction(serverLevel, pos, p, def.onPlaceCommand(), def.onPlaceFunction(), def.runAs()));
            }
        }
    }

    @Override
    public BlockState playerWillDestroy(Level level, BlockPos pos, BlockState state, Player player) {
        if (!level.isClientSide() && level instanceof net.minecraft.server.level.ServerLevel serverLevel
                && level.getBlockEntity(pos) instanceof CustomBlockEntity custom) {
            custom.getDefinition().ifPresent(def ->
                    runBlockAction(serverLevel, pos, player, def.onBreakCommand(), def.onBreakFunction(), def.runAs()));
        }
        return super.playerWillDestroy(level, pos, state, player);
    }

    @Override
    public void playerDestroy(Level level, Player player, BlockPos pos, BlockState state, @Nullable BlockEntity blockEntity, ItemStack tool) {
        if (blockEntity instanceof CustomBlockEntity custom && level instanceof net.minecraft.server.level.ServerLevel serverLevel) {
            java.util.Optional<CustomBlockDefinition> defOpt = custom.getDefinition();
            if (defOpt.isPresent()) {
                CustomBlockDefinition def = defOpt.get();
                boolean correctTool = !def.requiresCorrectTool() || isCorrectTool(player, def);
                if (def.noDrops() || !correctTool) {
                    player.awardStat(net.minecraft.stats.Stats.BLOCK_MINED.get(this));
                    player.causeFoodExhaustion(0.005F);
                    return;
                }
                if (def.drops().isPresent()) {
                    player.awardStat(net.minecraft.stats.Stats.BLOCK_MINED.get(this));
                    player.causeFoodExhaustion(0.005F);
                    for (CustomBlockDefinition.DropEntry entry : def.drops().get()) {
                        if (entry.chance() < 1.0F && serverLevel.random.nextFloat() > entry.chance()) continue;
                        var item = net.minecraft.core.registries.BuiltInRegistries.ITEM.getOptional(entry.id()).orElse(null);
                        if (item == null) continue;
                        int count = resolveCount(entry, serverLevel.random);
                        if (count <= 0) continue;
                        net.minecraft.world.item.ItemStack stack = createDropStack(serverLevel, entry, item, count);
                        popResource(serverLevel, pos, stack);
                    }
                    dropXp(serverLevel, pos, def);
                    return;
                }
                if (def.dropSelf().isPresent() && !def.dropSelf().get()) {
                    player.awardStat(net.minecraft.stats.Stats.BLOCK_MINED.get(this));
                    player.causeFoodExhaustion(0.005F);
                    dropXp(serverLevel, pos, def);
                    return;
                }
            }
        }
        super.playerDestroy(level, player, pos, state, blockEntity, tool);
        if (blockEntity instanceof CustomBlockEntity custom && level instanceof net.minecraft.server.level.ServerLevel serverLevel) {
            custom.getDefinition().ifPresent(def -> dropXp(serverLevel, pos, def));
        }
    }

    private static int resolveCount(CustomBlockDefinition.DropEntry entry, RandomSource random) {
        int min = entry.minCount().orElse(entry.count());
        int max = entry.maxCount().orElse(entry.count());
        if (max < min) max = min;
        if (min == max) return min;
        return min + random.nextInt(max - min + 1);
    }

    private static net.minecraft.world.item.ItemStack createDropStack(net.minecraft.server.level.ServerLevel level, CustomBlockDefinition.DropEntry entry, net.minecraft.world.item.Item item, int count) {
        net.minecraft.world.item.ItemStack stack = new net.minecraft.world.item.ItemStack(item, count);
        if (entry.components().isEmpty()) return stack;
        String raw = entry.components().get().trim();
        if (raw.isEmpty()) return stack;
        try {
            net.minecraft.nbt.CompoundTag tag = net.minecraft.nbt.TagParser.parseCompoundFully(raw);
            var ops = level.registryAccess().createSerializationContext(net.minecraft.nbt.NbtOps.INSTANCE);
            net.minecraft.core.component.DataComponentPatch patch = net.minecraft.core.component.DataComponentPatch.CODEC.parse(ops, tag)
                    .getOrThrow(msg -> new IllegalStateException(msg));
            stack.applyComponents(patch);
        } catch (Exception e) {
            net.bigchicken.bigchickenblocks.BigChickenBlocks.LOGGER.warn("[BCB] Failed to apply drop components for '{}': {}", entry.id(), e.getMessage());
        }
        return stack;
    }

    private static void dropXp(net.minecraft.server.level.ServerLevel level, BlockPos pos, CustomBlockDefinition def) {
        if (def.dropXpMin().isEmpty() && def.dropXpMax().isEmpty()) return;
        int min = def.dropXpMin().orElse(0);
        int max = def.dropXpMax().orElse(min);
        if (max < min) max = min;
        int xp = min == max ? min : min + level.random.nextInt(max - min + 1);
        if (xp > 0) {
            net.minecraft.world.entity.ExperienceOrb.award(level, net.minecraft.world.phys.Vec3.atCenterOf(pos), xp);
        }
    }

    @Override
    protected RenderShape getRenderShape(BlockState state) {
        return RenderShape.INVISIBLE;
    }

    @Override
    protected boolean isRandomlyTicking(BlockState state) {
        return true; // checked per-definition at tick time
    }

    @Override
    protected boolean canSurvive(BlockState state, LevelReader level, BlockPos pos) {
        BlockEntity be = level.getBlockEntity(pos);
        if (be instanceof CustomBlockEntity custom) {
            java.util.Optional<java.util.List<Identifier>> allowed = custom.getDefinition().flatMap(CustomBlockDefinition::canPlaceOn);
            if (allowed.isPresent()) {
                BlockState below = level.getBlockState(pos.below());
                Identifier belowId = net.minecraft.core.registries.BuiltInRegistries.BLOCK.getKey(below.getBlock());
                if (!allowed.get().contains(belowId)) {
                    return false;
                }
            }
        }
        return super.canSurvive(state, level, pos);
    }

    @Override
    protected void randomTick(BlockState state, net.minecraft.server.level.ServerLevel level, BlockPos pos, RandomSource random) {
        BlockEntity blockEntity = level.getBlockEntity(pos);
        if (!(blockEntity instanceof CustomBlockEntity custom)) {
            return;
        }
        java.util.Optional<CustomBlockDefinition> def = custom.getDefinition();
        if (def.isEmpty() || !def.get().randomTicks()) {
            return;
        }
        float chance = def.get().growthChance();
        if (chance < 1.0F && random.nextFloat() > chance) {
            return;
        }
        def.get().tickReplaceDefinition().ifPresent(nextId -> {
            applyDefinitionSwap(level, pos, state, custom, nextId, "tick_replace_definition");
        });
    }

    @Override
    protected boolean isSignalSource(BlockState state) {
        return true; // actual output comes from definition; cheap default
    }

    @Override
    protected int getSignal(BlockState state, BlockGetter level, BlockPos pos, Direction direction) {
        BlockEntity be = level.getBlockEntity(pos);
        if (be instanceof CustomBlockEntity custom) {
            return custom.getDefinition().map(CustomBlockDefinition::redstonePower).orElse(0);
        }
        return 0;
    }

    @Override
    protected int getDirectSignal(BlockState state, BlockGetter level, BlockPos pos, Direction direction) {
        BlockEntity be = level.getBlockEntity(pos);
        if (be instanceof CustomBlockEntity custom) {
            return custom.getDefinition().map(CustomBlockDefinition::strongRedstonePower).orElse(0);
        }
        return 0;
    }

    @Override
    protected boolean hasAnalogOutputSignal(BlockState state) {
        return true; // cheap; actual value comes from definition
    }

    @Override
    protected int getAnalogOutputSignal(BlockState state, net.minecraft.world.level.Level level, BlockPos pos, Direction direction) {
        BlockEntity be = level.getBlockEntity(pos);
        if (be instanceof CustomBlockEntity custom) {
            return custom.getDefinition().map(CustomBlockDefinition::comparatorOutput).orElse(0);
        }
        return 0;
    }

    @Override
    protected net.minecraft.world.InteractionResult useItemOn(net.minecraft.world.item.ItemStack stack, BlockState state, net.minecraft.world.level.Level level, BlockPos pos,
                                                               Player player, net.minecraft.world.InteractionHand hand, net.minecraft.world.phys.BlockHitResult hitResult) {
        BlockEntity blockEntity = level.getBlockEntity(pos);
        if (blockEntity instanceof CustomBlockEntity custom) {
            java.util.Optional<CustomBlockDefinition> def = custom.getDefinition();
            if (def.isPresent() && def.get().growthItems().isPresent() && def.get().tickReplaceDefinition().isPresent()) {
                Identifier itemId = net.minecraft.core.registries.BuiltInRegistries.ITEM.getKey(stack.getItem());
                if (def.get().growthItems().get().contains(itemId)) {
                    if (!level.isClientSide()) {
                        def.get().tickReplaceDefinition().ifPresent(nextId -> {
                            applyDefinitionSwap(level, pos, state, custom, nextId, "tick_replace_definition");
                        });
                        if (!player.getAbilities().instabuild) {
                            stack.shrink(1);
                        }
                    }
                    return net.minecraft.world.InteractionResult.SUCCESS;
                }
            }
        }
        return super.useItemOn(stack, state, level, pos, player, hand, hitResult);
    }

    @Override
    protected void neighborChanged(BlockState state, net.minecraft.world.level.Level level, BlockPos pos, net.minecraft.world.level.block.Block block, net.minecraft.world.level.redstone.Orientation orientation, boolean movedByPiston) {
        super.neighborChanged(state, level, pos, block, orientation, movedByPiston);
        if (level.isClientSide()) return;
        if (!(level.getBlockEntity(pos) instanceof CustomBlockEntity custom)) return;
        boolean powered = level.hasNeighborSignal(pos);
        if (powered == custom.isLastPowered()) return;
        custom.setLastPowered(powered);

        java.util.Optional<CustomBlockDefinition> def = custom.getDefinition();
        if (def.isEmpty()) return;

        if (powered) {
            def.get().onPoweredDefinition().ifPresent(id -> {
                applyDefinitionSwap(level, pos, state, custom, id, "on_powered_definition");
            });
            def.get().onPoweredCommand().ifPresent(cmd -> runBlockCommand((net.minecraft.server.level.ServerLevel) level, pos, null, cmd, def.get().runAs()));
        } else {
            def.get().onUnpoweredDefinition().ifPresent(id -> {
                applyDefinitionSwap(level, pos, state, custom, id, "on_unpowered_definition");
            });
            def.get().onUnpoweredCommand().ifPresent(cmd -> runBlockCommand((net.minecraft.server.level.ServerLevel) level, pos, null, cmd, def.get().runAs()));
        }
    }

    private static void applyDefinitionSwap(net.minecraft.world.level.Level level, BlockPos pos, BlockState state, CustomBlockEntity custom, Identifier nextId, String sourceField) {
        if (resolveDefinition(level, nextId).isEmpty()) {
            net.bigchicken.bigchickenblocks.BigChickenBlocks.LOGGER.warn("[BCB] Missing custom block definition '{}' referenced by {} at {} ({})",
                    nextId, sourceField, pos.toShortString(), level.dimension().identifier());
            return;
        }
        custom.setDefinitionId(nextId);
        level.sendBlockUpdated(pos, state, state, Block.UPDATE_CLIENTS);
    }

    private static Optional<CustomBlockDefinition> resolveDefinition(net.minecraft.world.level.Level level, Identifier id) {
        Optional<CustomBlockDefinition> fromRegistry = level.registryAccess()
                .lookup(BigChickenBlocksRegistries.CUSTOM_BLOCK_REGISTRY_KEY)
                .flatMap(registry -> registry.getOptional(id));
        if (fromRegistry.isPresent()) {
            return fromRegistry;
        }
        return CustomBlockDataLoader.get(id);
    }

    private static void runBlockCommand(net.minecraft.server.level.ServerLevel level, BlockPos pos, @Nullable Player player, String command, Optional<String> runAs) {
        if (command == null || command.isBlank()) return;
        String cmd = command.startsWith("/") ? command.substring(1) : command;
        var server = level.getServer();
        var source = server.createCommandSourceStack()
                .withPermission(net.minecraft.server.permissions.LevelBasedPermissionSet.GAMEMASTER)
                .withLevel(level)
                .withPosition(net.minecraft.world.phys.Vec3.atCenterOf(pos))
                .withSuppressedOutput();

        String mode = runAs.map(String::toLowerCase).orElse("server");
        if ("player".equals(mode) && player instanceof net.minecraft.server.level.ServerPlayer serverPlayer) {
            source = serverPlayer.createCommandSourceStack()
                    .withPermission(net.minecraft.server.permissions.LevelBasedPermissionSet.GAMEMASTER)
                    .withLevel(level)
                    .withPosition(net.minecraft.world.phys.Vec3.atCenterOf(pos))
                    .withSuppressedOutput();
        } else if ("block".equals(mode) || "server".equals(mode)) {
            // default block/server context
        }

        server.getCommands().performPrefixedCommand(source, cmd);
    }

    private static void runBlockAction(net.minecraft.server.level.ServerLevel level, BlockPos pos, @Nullable Player player, Optional<String> command, Optional<Identifier> function, Optional<String> runAs) {
        command.ifPresent(cmd -> runBlockCommand(level, pos, player, cmd, runAs));
        function.ifPresent(id -> runBlockCommand(level, pos, player, "function " + id, runAs));
    }

    @Override
    protected float getDestroyProgress(BlockState state, Player player, BlockGetter level, BlockPos pos) {
        BlockEntity blockEntity = level.getBlockEntity(pos);
        if (!(blockEntity instanceof CustomBlockEntity custom)) {
            return super.getDestroyProgress(state, player, level, pos);
        }
        java.util.Optional<CustomBlockDefinition> defOpt = custom.getDefinition();
        float destroyTime = defOpt.flatMap(CustomBlockDefinition::destroyTime).orElse(-1.0F);
        if (destroyTime < 0.0F) return 0.0F;
        if (destroyTime == 0.0F) return 1.0F;

        boolean hasCustomToolRules = defOpt.map(def ->
                def.correctTools().isPresent() || def.correctToolSpeed().isPresent()
                        || def.incorrectToolSpeed().isPresent() || def.requiresCorrectTool()).orElse(false);
        boolean correctTool = hasCustomToolRules ? isCorrectTool(player, defOpt.get()) : player.hasCorrectToolForDrops(state);
        float speedMultiplier = 1.0F;
        if (hasCustomToolRules) {
            CustomBlockDefinition def = defOpt.get();
            if (correctTool) {
                speedMultiplier = def.correctToolSpeed().orElse(def.toolSpeed().orElse(1.0F));
            } else {
                speedMultiplier = def.incorrectToolSpeed().orElse(1.0F);
            }
        }

        int divisor = correctTool ? 30 : 100;
        float speed = player.getDestroySpeed(state) * speedMultiplier; // includes haste/mining fatigue/efficiency
        if (speed <= 0.0F) speed = 0.0F;
        return speed / destroyTime / (float) divisor;
    }

    private static boolean isCorrectTool(Player player, CustomBlockDefinition def) {
        net.minecraft.world.item.ItemStack held = player.getMainHandItem();
        Identifier heldId = net.minecraft.core.registries.BuiltInRegistries.ITEM.getKey(held.getItem());

        boolean hasAnyRule = def.correctTools().isPresent() || def.preferredTools().isPresent()
                || def.mineableTags().isPresent() || def.minToolTier().isPresent();
        if (!hasAnyRule) {
            return !def.requiresCorrectTool();
        }

        if (def.correctTools().isPresent() && matchesToolEntry(held, heldId, def.correctTools().get())) return true;
        if (def.preferredTools().isPresent() && matchesToolEntry(held, heldId, def.preferredTools().get())) return true;
        if (def.mineableTags().isPresent() && matchesMineableTags(held, heldId, def.mineableTags().get())) return true;
        if (def.minToolTier().isPresent()) return meetsMinTier(heldId, def.minToolTier().get());

        return false;
    }

    private static boolean matchesToolEntry(net.minecraft.world.item.ItemStack held, Identifier heldId, java.util.List<String> entries) {
        for (String entry : entries) {
            if (entry == null || entry.isBlank()) continue;
            if (entry.startsWith("#")) {
                Identifier tagId = Identifier.tryParse(entry.substring(1));
                if (tagId == null) continue;
                var tag = net.minecraft.tags.TagKey.create(net.minecraft.core.registries.Registries.ITEM, tagId);
                if (held.is(tag)) return true;
            } else {
                Identifier itemId = Identifier.tryParse(entry);
                if (itemId != null && itemId.equals(heldId)) return true;
            }
        }
        return false;
    }

    private static boolean matchesMineableTags(net.minecraft.world.item.ItemStack held, Identifier heldId, java.util.List<String> tags) {
        for (String raw : tags) {
            if (raw == null || raw.isBlank()) continue;
            String t = raw.startsWith("#") ? raw.substring(1) : raw;
            switch (t) {
                case "minecraft:mineable/pickaxe" -> { if (held.is(net.minecraft.tags.ItemTags.PICKAXES)) return true; }
                case "minecraft:mineable/axe" -> { if (held.is(net.minecraft.tags.ItemTags.AXES)) return true; }
                case "minecraft:mineable/shovel" -> { if (held.is(net.minecraft.tags.ItemTags.SHOVELS)) return true; }
                case "minecraft:mineable/hoe" -> { if (held.is(net.minecraft.tags.ItemTags.HOES)) return true; }
                default -> {
                    Identifier tagId = Identifier.tryParse(t);
                    if (tagId != null) {
                        var itemTag = net.minecraft.tags.TagKey.create(net.minecraft.core.registries.Registries.ITEM, tagId);
                        if (held.is(itemTag)) return true;
                    }
                }
            }
        }
        return false;
    }

    private static boolean meetsMinTier(Identifier heldId, String minTier) {
        int heldTier = toolTier(heldId);
        int required = tierRank(minTier);
        return heldTier >= required && heldTier >= 0;
    }

    private static int tierRank(String name) {
        if (name == null) return 0;
        return switch (name.toLowerCase()) {
            case "wood", "wooden", "gold", "golden" -> 0;
            case "stone" -> 1;
            case "copper" -> 2;
            case "iron" -> 3;
            case "diamond" -> 4;
            case "netherite" -> 5;
            default -> 0;
        };
    }

    private static int toolTier(Identifier itemId) {
        String path = itemId.getPath();
        if (path.contains("netherite_")) return 5;
        if (path.contains("diamond_")) return 4;
        if (path.contains("iron_")) return 3;
        if (path.contains("copper_")) return 2; // copper tier
        if (path.contains("stone_")) return 1;
        if (path.contains("wooden_") || path.contains("golden_")) return 0;
        return -1;
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        BlockEntity be = level.getBlockEntity(pos);
        VoxelShape shape = be instanceof CustomBlockEntity custom ? custom.getShape() : Shapes.block();
        return rotateShape(shape, state);
    }

    @Override
    protected VoxelShape getCollisionShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        BlockEntity be = level.getBlockEntity(pos);
        VoxelShape shape = be instanceof CustomBlockEntity custom ? custom.getCollisionShape() : Shapes.block();
        return rotateShape(shape, state);
    }

    @Override
    protected BlockState updateShape(BlockState state, LevelReader level, ScheduledTickAccess scheduledTickAccess,
                                     BlockPos pos, Direction direction, BlockPos neighbourPos,
                                     BlockState neighbourState, RandomSource random) {
        if (direction == Direction.DOWN && !state.canSurvive(level, pos)) {
            return net.minecraft.world.level.block.Blocks.AIR.defaultBlockState();
        }
        if (state.getValue(WATERLOGGED)) {
            scheduledTickAccess.scheduleTick(pos, Fluids.WATER, Fluids.WATER.getTickDelay(level));
        }
        if (direction.getAxis().isHorizontal()
                && state.getValue(CONNECTS)
                && level.getBlockEntity(pos) instanceof CustomBlockEntity blockEntity
                && blockEntity.isStairsLike()) {
            return state.setValue(SHAPE, getStairsShape(state, level, pos));
        }
        return super.updateShape(state, level, scheduledTickAccess, pos, direction, neighbourPos, neighbourState, random);
    }

    /**
     * Recomputes the stair corner shape of this block and of the horizontal neighbours. Called
     * after the block entity received its definition, because the block state is placed first.
     */
    public void refreshStairsShape(Level level, BlockPos pos) {
        BlockState state = level.getBlockState(pos);
        if (!state.is(this)) return;

        if (!state.getValue(CONNECTS)) {
            // Corner connections were turned off for this block; make sure it is straight again.
            if (state.getValue(SHAPE) != StairsShape.STRAIGHT) {
                level.setBlock(pos, state.setValue(SHAPE, StairsShape.STRAIGHT), Block.UPDATE_ALL);
            }
            return;
        }

        if (level.getBlockEntity(pos) instanceof CustomBlockEntity blockEntity && blockEntity.isStairsLike()) {
            BlockState updated = state.setValue(SHAPE, getStairsShape(state, level, pos));
            if (updated != state) {
                // Setting the state also refreshes every neighbouring shape.
                level.setBlock(pos, updated, Block.UPDATE_ALL);
                return;
            }
        }

        for (Direction direction : Direction.Plane.HORIZONTAL) {
            BlockPos neighbourPos = pos.relative(direction);
            BlockState neighbour = level.getBlockState(neighbourPos);
            if (!neighbour.is(this)) continue;
            if (!neighbour.getValue(CONNECTS)) continue;
            if (!(level.getBlockEntity(neighbourPos) instanceof CustomBlockEntity neighbourEntity)
                    || !neighbourEntity.isStairsLike()) continue;
            BlockState updated = neighbour.setValue(SHAPE, getStairsShape(neighbour, level, neighbourPos));
            if (updated != neighbour) {
                level.setBlock(neighbourPos, updated, Block.UPDATE_ALL);
            }
        }
    }

    /**
     * Ported from {@code StairBlock#getStairsShape}: a stair turns into a corner when a stair of
     * the same half sits in front of it or behind it and faces sideways.
     */
    private static StairsShape getStairsShape(BlockState state, BlockGetter level, BlockPos pos) {
        Direction facing = state.getValue(FACING);
        Half half = state.getValue(HALF);

        BlockPos frontPos = pos.relative(facing);
        BlockState front = level.getBlockState(frontPos);
        if (isStairs(level, frontPos, front, half)) {
            Direction frontFacing = front.getValue(FACING);
            if (frontFacing.getAxis() != facing.getAxis() && canTakeShape(state, level, pos, frontFacing.getOpposite())) {
                return frontFacing == facing.getCounterClockWise() ? StairsShape.OUTER_LEFT : StairsShape.OUTER_RIGHT;
            }
        }

        BlockPos backPos = pos.relative(facing.getOpposite());
        BlockState back = level.getBlockState(backPos);
        if (isStairs(level, backPos, back, half)) {
            Direction backFacing = back.getValue(FACING);
            if (backFacing.getAxis() != facing.getAxis() && canTakeShape(state, level, pos, backFacing)) {
                return backFacing == facing.getCounterClockWise() ? StairsShape.INNER_LEFT : StairsShape.INNER_RIGHT;
            }
        }

        return StairsShape.STRAIGHT;
    }

    private static boolean isStairs(BlockGetter level, BlockPos pos, BlockState state, Half half) {
        if (!(state.getBlock() instanceof CustomBlock)) return false;
        if (!state.hasProperty(HALF) || state.getValue(HALF) != half) return false;
        if (!state.hasProperty(CONNECTS) || !state.getValue(CONNECTS)) return false;
        return level.getBlockEntity(pos) instanceof CustomBlockEntity blockEntity && blockEntity.isStairsLike();
    }

    private static boolean canTakeShape(BlockState state, BlockGetter level, BlockPos pos, Direction direction) {
        BlockPos otherPos = pos.relative(direction);
        BlockState other = level.getBlockState(otherPos);
        if (!isStairs(level, otherPos, other, state.getValue(HALF))) return true;
        return other.getValue(FACING) != state.getValue(FACING);
    }

    /**
     * Datapack shapes are authored in model space: the space of the rendered model before any
     * blockstate rotation, which for horizontal facing models is {@code facing=east}.
     */
    static VoxelShape rotateShape(VoxelShape shape, BlockState state) {
        return rotateShape(shape, state.getValue(FACING), state.getValue(HALF), state.getValue(DOUBLE), state.getValue(SHAPE));
    }

    static VoxelShape rotateShape(VoxelShape shape, Direction facing, Half half, boolean doubleBlock, StairsShape stairsShape) {
        VoxelShape base = shape;
        if (doubleBlock) {
            // Bottom half plus the mirrored top half.
            base = Shapes.or(base, flipY(base)).optimize();
        } else if (half == Half.TOP) {
            base = flipY(base);
        }

        // Corner shapes use the same construction as vanilla stairs: an inner corner is the union
        // of the straight stair and its 90 degree rotation, an outer corner is their intersection.
        Direction second = switch (stairsShape) {
            case OUTER_LEFT, INNER_LEFT -> facing.getCounterClockWise();
            case OUTER_RIGHT, INNER_RIGHT -> facing.getClockWise();
            case STRAIGHT -> null;
        };
        VoxelShape first = rotateY(base, facing);
        if (second == null) return first;

        boolean inner = stairsShape == StairsShape.INNER_LEFT || stairsShape == StairsShape.INNER_RIGHT;
        return Shapes.join(first, rotateY(base, second), inner ? BooleanOp.OR : BooleanOp.AND).optimize();
    }

    private static VoxelShape rotateY(VoxelShape shape, Direction facing) {
        // Model rotations used by vanilla blockstate files: east=0, south=90, west=180, north=270.
        int rotations = switch (facing) {
            case SOUTH -> 1;
            case WEST -> 2;
            case NORTH -> 3;
            default -> 0; // EAST
        };
        VoxelShape result = shape;
        for (int i = 0; i < rotations; i++) {
            result = rotateY90(result);
        }
        return result;
    }

    private static VoxelShape rotateY90(VoxelShape shape) {
        VoxelShape[] result = {Shapes.empty()};
        shape.forAllBoxes((minX, minY, minZ, maxX, maxY, maxZ) -> {
            result[0] = Shapes.or(result[0], Shapes.box(1 - maxZ, minY, minX, 1 - minZ, maxY, maxX));
        });
        return result[0].optimize();
    }

    private static VoxelShape flipY(VoxelShape shape) {
        VoxelShape[] result = {Shapes.empty()};
        shape.forAllBoxes((minX, minY, minZ, maxX, maxY, maxZ) -> {
            result[0] = Shapes.or(result[0], Shapes.box(minX, 1 - maxY, minZ, maxX, 1 - minY, maxZ));
        });
        return result[0].optimize();
    }
}
