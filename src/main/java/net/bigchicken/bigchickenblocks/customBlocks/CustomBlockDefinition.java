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
 *   <li>{@code explosion_resistance} - blast resistance (default {@code 3600000.0}).</li>
 *   <li>{@code random_ticks} - whether this block receives random ticks (default {@code false}).</li>
 *   <li>{@code tick_replace_definition} - definition id to switch to on random tick (optional).</li>
 *   <li>{@code growth_chance} - chance (0.0-1.0) to advance on a random tick (default {@code 1.0}).</li>
 *   <li>{@code can_place_on} - block ids this block may be placed on (optional).</li>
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
        float destroyTime,
        float explosionResistance,
        boolean randomTicks,
        Optional<Identifier> tickReplaceDefinition,
        float growthChance,
        Optional<List<Identifier>> canPlaceOn
) {
    public static final Codec<CustomBlockDefinition> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            Box.CODEC.listOf().optionalFieldOf("shape", List.of(Box.FULL)).forGetter(CustomBlockDefinition::shape),
            Box.CODEC.listOf().optionalFieldOf("collision_shape").forGetter(CustomBlockDefinition::collisionShape),
            Identifier.CODEC.optionalFieldOf("model").forGetter(CustomBlockDefinition::model),
            Codec.BOOL.optionalFieldOf("waterloggable", true).forGetter(CustomBlockDefinition::waterloggable),
            Codec.BOOL.optionalFieldOf("stair_connecting", true).forGetter(CustomBlockDefinition::stairConnecting),
            Codec.BOOL.optionalFieldOf("walk_through", false).forGetter(CustomBlockDefinition::walkThrough),
            Codec.INT.optionalFieldOf("light_level", 0).forGetter(CustomBlockDefinition::lightLevel),
            Codec.FLOAT.optionalFieldOf("destroy_time", -1.0F).forGetter(CustomBlockDefinition::destroyTime),
            Codec.FLOAT.optionalFieldOf("explosion_resistance", 3600000.0F).forGetter(CustomBlockDefinition::explosionResistance),
            Codec.BOOL.optionalFieldOf("random_ticks", false).forGetter(CustomBlockDefinition::randomTicks),
            Identifier.CODEC.optionalFieldOf("tick_replace_definition").forGetter(CustomBlockDefinition::tickReplaceDefinition),
            Codec.FLOAT.optionalFieldOf("growth_chance", 1.0F).forGetter(CustomBlockDefinition::growthChance),
            Identifier.CODEC.listOf().optionalFieldOf("can_place_on").forGetter(CustomBlockDefinition::canPlaceOn)
    ).apply(instance, CustomBlockDefinition::new));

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
