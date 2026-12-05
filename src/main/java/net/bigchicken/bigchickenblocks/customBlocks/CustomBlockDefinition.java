package net.bigchicken.bigchickenblocks.customBlocks;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

import java.util.List;
import java.util.Optional;

/**
 * A datapack defined custom block.
 *
 * <p>All fields except {@code shape} are optional:
 * <ul>
 *   <li>{@code shape} - outline/selection boxes, in model space (16x16x16 units).</li>
 *   <li>{@code collision_shape} - boxes entities collide with. An explicit empty list means
 *       "no collision at all", which is how torch style blocks are made.</li>
 *   <li>{@code model} - vanilla block whose model is rendered.</li>
 *   <li>{@code waterloggable} - may this block hold water (default {@code true}). The global
 *       {@code custom_block_waterlogging} game rule still has to be on.</li>
 *   <li>{@code stair_connecting} - may this stair turn into corners (default {@code true}). The
 *       global {@code custom_block_stair_connecting} game rule still has to be on.</li>
 *   <li>{@code walk_through} - keep the outline for breaking but remove all collision
 *       (default {@code false}).</li>
 *   <li>{@code light_level} - emitted light, 0-15 (default {@code 0}).</li>
 *   <li>{@code destroy_time} - mining hardness; negative means unbreakable (default {@code -1.0}).</li>
 *   <li>{@code blast_resistance} - blast resistance (default {@code 3600000.0}).</li>
 *   <li>{@code random_ticks} - whether this block receives random ticks (default {@code false}).</li>
 *   <li>{@code tick_replace_definition} - definition id to switch to on random tick (optional).</li>
 *   <li>{@code growth_chance} - chance (0.0-1.0) to advance on a random tick (default {@code 1.0}).</li>
 *   <li>{@code growth_items} - item ids that can advance growth when used on the block (optional).</li>
 *   <li>{@code can_place_on} - block ids this block may be placed on (optional).</li>
 *   <li>{@code redstone_power} - weak redstone output 0-15 (default {@code 0}).</li>
 *   <li>{@code strong_redstone_power} - strong/direct redstone output 0-15 (default {@code 0}).</li>
 *   <li>{@code comparator_output} - comparator output 0-15 (default {@code 0}).</li>
 *   <li>{@code on_powered_definition} - definition to switch to when powered (optional).</li>
 *   <li>{@code on_unpowered_definition} - definition to switch to when unpowered (optional).</li>
 *   <li>{@code on_powered_command} - command/function to run when powered (optional).</li>
 *   <li>{@code on_unpowered_command} - command/function to run when unpowered (optional).</li>
 *   <li>{@code on_place_command} - command to run when placed (optional).</li>
 *   <li>{@code on_break_command} - command to run when broken by a player (optional).</li>
 *   <li>{@code on_place_function} - function id to run when placed (optional).</li>
 *   <li>{@code on_break_function} - function id to run when broken by a player (optional).</li>
 *   <li>{@code drops} - custom drops when broken (optional). Each entry: {@code id}, {@code count} (default 1), {@code chance} (default 1.0).</li>
 *   <li>{@code no_drops} - if true, drop nothing (default false).</li>
 *   <li>{@code requires_correct_tool} - if true, drops require a correct tool (default false).</li>
 *   <li>{@code correct_tools} - item ids or #item tags considered correct tools (optional).</li>
 *   <li>{@code correct_tool_speed} - mining speed multiplier when using a correct tool (optional).</li>
 *   <li>{@code incorrect_tool_speed} - mining speed multiplier when not using a correct tool (optional).</li>
 * </ul>
 */
public record CustomBlockDefinition(
        List<Box> shape,
        Optional<List<Box>> collisionShape,
        Optional<Identifier> model,
        boolean waterloggable,
        boolean stairConnecting,
        boolean walkThrough,
        int lightLevel,
        Optional<Float> destroyTime,
        Optional<Float> explosionResistance,
        boolean randomTicks,
        Optional<Identifier> tickReplaceDefinition,
        float growthChance,
        Optional<List<Identifier>> growthItems,
        Optional<List<Identifier>> canPlaceOn,
        int redstonePower,
        int strongRedstonePower,
        int comparatorOutput,
        Optional<Identifier> onPoweredDefinition,
        Optional<Identifier> onUnpoweredDefinition,
        Optional<String> onPoweredCommand,
        Optional<String> onUnpoweredCommand,
        Optional<String> onPlaceCommand,
        Optional<String> onBreakCommand,
        Optional<Identifier> onPlaceFunction,
        Optional<Identifier> onBreakFunction,
        Optional<List<DropEntry>> drops,
        boolean noDrops,
        Optional<Boolean> dropSelf,
        Optional<Integer> dropXpMin,
        Optional<Integer> dropXpMax,
        boolean requiresCorrectTool,
        Optional<List<String>> correctTools,
        Optional<List<String>> mineableTags,
        Optional<List<String>> preferredTools,
        Optional<Float> toolSpeed,
        Optional<String> minToolTier,
        Optional<Float> correctToolSpeed,
        Optional<Float> incorrectToolSpeed,
        Optional<String> runAs
) {
    // RecordCodecBuilder.group() supports up to 16 fields, so the definition is split into parts.
    private record Main(
            List<Box> shape,
            Optional<List<Box>> collisionShape,
            Optional<Identifier> model,
            boolean waterloggable,
            boolean stairConnecting,
            boolean walkThrough,
            int lightLevel,
            Optional<Float> destroyTime,
            Optional<Float> explosionResistance,
            boolean randomTicks,
            Optional<Identifier> tickReplaceDefinition,
            float growthChance,
            Optional<List<Identifier>> growthItems,
            Optional<List<Identifier>> canPlaceOn,
            int redstonePower,
            int comparatorOutput
    ) {
        static final com.mojang.serialization.MapCodec<Main> MAP_CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
                Box.CODEC.listOf().optionalFieldOf("shape", List.of(Box.FULL)).forGetter(Main::shape),
                Box.CODEC.listOf().optionalFieldOf("collision_shape").forGetter(Main::collisionShape),
                Identifier.CODEC.optionalFieldOf("model").forGetter(Main::model),
                Codec.BOOL.optionalFieldOf("waterloggable", true).forGetter(Main::waterloggable),
                Codec.BOOL.optionalFieldOf("stair_connecting", true).forGetter(Main::stairConnecting),
                Codec.BOOL.optionalFieldOf("walk_through", false).forGetter(Main::walkThrough),
                Codec.INT.optionalFieldOf("light_level", 0).forGetter(Main::lightLevel),
                Codec.FLOAT.optionalFieldOf("destroy_time").forGetter(Main::destroyTime),
                Codec.FLOAT.optionalFieldOf("blast_resistance").forGetter(Main::explosionResistance),
                Codec.BOOL.optionalFieldOf("random_ticks", false).forGetter(Main::randomTicks),
                Identifier.CODEC.optionalFieldOf("tick_replace_definition").forGetter(Main::tickReplaceDefinition),
                Codec.FLOAT.optionalFieldOf("growth_chance", 1.0F).forGetter(Main::growthChance),
                Identifier.CODEC.listOf().optionalFieldOf("growth_items").forGetter(Main::growthItems),
                Identifier.CODEC.listOf().optionalFieldOf("can_place_on").forGetter(Main::canPlaceOn),
                Codec.INT.optionalFieldOf("redstone_power", 0).forGetter(Main::redstonePower),
                Codec.INT.optionalFieldOf("comparator_output", 0).forGetter(Main::comparatorOutput)
        ).apply(instance, Main::new));
    }

    private record ExtraA(
            int strongRedstonePower,
            Optional<Identifier> onPoweredDefinition,
            Optional<Identifier> onUnpoweredDefinition,
            Optional<String> onPoweredCommand,
            Optional<String> onUnpoweredCommand,
            Optional<String> onPlaceCommand,
            Optional<String> onBreakCommand,
            Optional<Identifier> onPlaceFunction,
            Optional<Identifier> onBreakFunction,
            Optional<List<DropEntry>> drops,
            boolean noDrops,
            Optional<Boolean> dropSelf,
            Optional<Integer> dropXpMin,
            Optional<Integer> dropXpMax,
            Optional<String> runAs
    ) {
        static final com.mojang.serialization.MapCodec<ExtraA> MAP_CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
                Codec.INT.optionalFieldOf("strong_redstone_power", 0).forGetter(ExtraA::strongRedstonePower),
                Identifier.CODEC.optionalFieldOf("on_powered_definition").forGetter(ExtraA::onPoweredDefinition),
                Identifier.CODEC.optionalFieldOf("on_unpowered_definition").forGetter(ExtraA::onUnpoweredDefinition),
                Codec.STRING.optionalFieldOf("on_powered_command").forGetter(ExtraA::onPoweredCommand),
                Codec.STRING.optionalFieldOf("on_unpowered_command").forGetter(ExtraA::onUnpoweredCommand),
                Codec.STRING.optionalFieldOf("on_place_command").forGetter(ExtraA::onPlaceCommand),
                Codec.STRING.optionalFieldOf("on_break_command").forGetter(ExtraA::onBreakCommand),
                Identifier.CODEC.optionalFieldOf("on_place_function").forGetter(ExtraA::onPlaceFunction),
                Identifier.CODEC.optionalFieldOf("on_break_function").forGetter(ExtraA::onBreakFunction),
                DropEntry.CODEC.listOf().optionalFieldOf("drops").forGetter(ExtraA::drops),
                Codec.BOOL.optionalFieldOf("no_drops", false).forGetter(ExtraA::noDrops),
                Codec.BOOL.optionalFieldOf("drop_self").forGetter(ExtraA::dropSelf),
                Codec.INT.optionalFieldOf("drop_xp_min").forGetter(ExtraA::dropXpMin),
                Codec.INT.optionalFieldOf("drop_xp_max").forGetter(ExtraA::dropXpMax),
                Codec.STRING.optionalFieldOf("run_as").forGetter(ExtraA::runAs)
        ).apply(instance, ExtraA::new));
    }

    private record ExtraB(
            boolean requiresCorrectTool,
            Optional<List<String>> correctTools,
            Optional<List<String>> mineableTags,
            Optional<List<String>> preferredTools,
            Optional<Float> toolSpeed,
            Optional<String> minToolTier,
            Optional<Float> correctToolSpeed,
            Optional<Float> incorrectToolSpeed
    ) {
        static final com.mojang.serialization.MapCodec<ExtraB> MAP_CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
                Codec.BOOL.optionalFieldOf("requires_correct_tool", false).forGetter(ExtraB::requiresCorrectTool),
                Codec.STRING.listOf().optionalFieldOf("correct_tools").forGetter(ExtraB::correctTools),
                Codec.STRING.listOf().optionalFieldOf("mineable_tags").forGetter(ExtraB::mineableTags),
                Codec.STRING.listOf().optionalFieldOf("preferred_tools").forGetter(ExtraB::preferredTools),
                Codec.FLOAT.optionalFieldOf("tool_speed").forGetter(ExtraB::toolSpeed),
                Codec.STRING.optionalFieldOf("min_tool_tier").forGetter(ExtraB::minToolTier),
                Codec.FLOAT.optionalFieldOf("correct_tool_speed").forGetter(ExtraB::correctToolSpeed),
                Codec.FLOAT.optionalFieldOf("incorrect_tool_speed").forGetter(ExtraB::incorrectToolSpeed)
        ).apply(instance, ExtraB::new));
    }

    public static final Codec<CustomBlockDefinition> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            Main.MAP_CODEC.forGetter(d -> new Main(
                    d.shape(), d.collisionShape(), d.model(), d.waterloggable(), d.stairConnecting(), d.walkThrough(),
                    d.lightLevel(), d.destroyTime(), d.explosionResistance(), d.randomTicks(), d.tickReplaceDefinition(),
                    d.growthChance(), d.growthItems(), d.canPlaceOn(), d.redstonePower(), d.comparatorOutput())),
            ExtraA.MAP_CODEC.forGetter(d -> new ExtraA(
                    d.strongRedstonePower(), d.onPoweredDefinition(), d.onUnpoweredDefinition(), d.onPoweredCommand(), d.onUnpoweredCommand(),
                    d.onPlaceCommand(), d.onBreakCommand(), d.onPlaceFunction(), d.onBreakFunction(), d.drops(), d.noDrops(),
                    d.dropSelf(), d.dropXpMin(), d.dropXpMax(), d.runAs())),
            ExtraB.MAP_CODEC.forGetter(d -> new ExtraB(
                    d.requiresCorrectTool(), d.correctTools(), d.mineableTags(), d.preferredTools(), d.toolSpeed(), d.minToolTier(),
                    d.correctToolSpeed(), d.incorrectToolSpeed()))
    ).apply(instance, (main, a, b) -> new CustomBlockDefinition(
            main.shape(), main.collisionShape(), main.model(), main.waterloggable(), main.stairConnecting(), main.walkThrough(),
            main.lightLevel(), main.destroyTime(), main.explosionResistance(), main.randomTicks(), main.tickReplaceDefinition(),
            main.growthChance(), main.growthItems(), main.canPlaceOn(), main.redstonePower(), a.strongRedstonePower(), main.comparatorOutput(),
            a.onPoweredDefinition(), a.onUnpoweredDefinition(), a.onPoweredCommand(), a.onUnpoweredCommand(),
            a.onPlaceCommand(), a.onBreakCommand(), a.onPlaceFunction(), a.onBreakFunction(),
            a.drops(), a.noDrops(), a.dropSelf(), a.dropXpMin(), a.dropXpMax(),
            b.requiresCorrectTool(), b.correctTools(), b.mineableTags(), b.preferredTools(), b.toolSpeed(), b.minToolTier(),
            b.correctToolSpeed(), b.incorrectToolSpeed(), a.runAs())));

    public VoxelShape getShape() {
        return buildShape(shape);
    }

    public VoxelShape getCollisionShape() {
        // walk_through is a shorthand for "no collision", independent of the boxes.
        if (walkThrough) return Shapes.empty();
        return buildShape(collisionShape.orElse(shape));
    }

    /**
     * The vanilla block state used as the visual model, if the model id resolves to a block.
     */
    public Optional<BlockState> getModelState() {
        return model.flatMap(id -> BuiltInRegistries.BLOCK.getOptional(id)).map(block -> block.defaultBlockState());
    }

    /**
     * True when the model is a vanilla stair block, which means the block should connect to
     * neighbouring stairs and use the straight/inner/outer stair shapes.
     */
    public boolean isStairsLike() {
        return getModelState().map(state -> state.hasProperty(BlockStateProperties.STAIRS_SHAPE)).orElse(false);
    }

    /**
     * True when the model is a vanilla slab, which means two of these may stack into a full block.
     */
    public boolean isSlabLike() {
        return getModelState().map(state -> state.hasProperty(BlockStateProperties.SLAB_TYPE)).orElse(false);
    }

    private static VoxelShape buildShape(List<Box> boxes) {
        // An explicitly empty list means "no shape", not "fall back to a full block".
        if (boxes == null || boxes.isEmpty()) return Shapes.empty();
        VoxelShape result = Shapes.empty();
        for (Box box : boxes) {
            result = Shapes.or(result, box.toShape());
        }
        return result.optimize();
    }

    public record DropEntry(Identifier id, int count, Optional<Integer> minCount, Optional<Integer> maxCount, float chance, Optional<String> components) {
        public static final Codec<DropEntry> CODEC = RecordCodecBuilder.create(instance -> instance.group(
                Identifier.CODEC.fieldOf("id").forGetter(DropEntry::id),
                Codec.INT.optionalFieldOf("count", 1).forGetter(DropEntry::count),
                Codec.INT.optionalFieldOf("min_count").forGetter(DropEntry::minCount),
                Codec.INT.optionalFieldOf("max_count").forGetter(DropEntry::maxCount),
                Codec.FLOAT.optionalFieldOf("chance", 1.0F).forGetter(DropEntry::chance),
                Codec.STRING.optionalFieldOf("components").forGetter(DropEntry::components)
        ).apply(instance, DropEntry::new));
    }

    public record Box(double x1, double y1, double z1, double x2, double y2, double z2) {
        public static final Box FULL = new Box(0, 0, 0, 16, 16, 16);

        public static final Codec<Box> CODEC = RecordCodecBuilder.create(instance -> instance.group(
                Codec.DOUBLE.listOf().fieldOf("from").forGetter(b -> List.of(b.x1, b.y1, b.z1)),
                Codec.DOUBLE.listOf().fieldOf("to").forGetter(b -> List.of(b.x2, b.y2, b.z2))
        ).apply(instance, (from, to) -> new Box(
                from.size() > 0 ? from.get(0) : 0,
                from.size() > 1 ? from.get(1) : 0,
                from.size() > 2 ? from.get(2) : 0,
                to.size() > 0 ? to.get(0) : 16,
                to.size() > 1 ? to.get(1) : 16,
                to.size() > 2 ? to.get(2) : 16
        )));

        public VoxelShape toShape() {
            return net.minecraft.world.level.block.Block.box(
                    Math.min(x1, x2), Math.min(y1, y2), Math.min(z1, z2),
                    Math.max(x1, x2), Math.max(y1, y2), Math.max(z1, z2)
            );
        }
    }
}
