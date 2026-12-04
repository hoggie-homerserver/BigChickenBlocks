package net.bigchicken.bigchickenblocks.customBlocks;

import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jetbrains.annotations.Nullable;
import net.bigchicken.bigchickenblocks.BigChickenBlocksRegistries;

public class CustomBlockEntity extends BlockEntity {
    private Identifier definitionId;
    private VoxelShape cachedShape;
    private VoxelShape cachedCollisionShape;
    private boolean lastPowered;

    public CustomBlockEntity(BlockPos pos, BlockState state) {
        super(CustomBlocks.CUSTOM_BLOCK_ENTITY, pos, state);
    }

    public Identifier getDefinitionId() {
        return definitionId;
    }

    public void setDefinitionId(Identifier definitionId) {
        this.definitionId = definitionId;
        this.cachedShape = null;
        this.cachedCollisionShape = null;
        setChanged();
        scheduleShapeRefresh();
    }

    public VoxelShape getShape() {
        if (cachedShape != null) return cachedShape;
        var def = resolveDefinition();
        if (def.isPresent()) {
            cachedShape = def.get().getShape();
            return cachedShape;
        }
        return Shapes.block();
    }

    public VoxelShape getCollisionShape() {
        if (cachedCollisionShape != null) return cachedCollisionShape;
        var def = resolveDefinition();
        if (def.isPresent()) {
            cachedCollisionShape = def.get().getCollisionShape();
            return cachedCollisionShape;
        }
        return Shapes.block();
    }

    /** True when the definition renders as a vanilla stair and may connect to other stairs. */
    public boolean isStairsLike() {
        return resolveDefinition().map(CustomBlockDefinition::isStairsLike).orElse(false);
    }

    /** True when the definition renders as a vanilla slab and may stack into a full block. */
    public boolean isSlabLike() {
        return resolveDefinition().map(CustomBlockDefinition::isSlabLike).orElse(false);
    }

    /**
     * True when the definition opted into waterlogging. The global game rule is checked separately
     * by {@link CustomBlock} because it only exists on the server.
     */
    public boolean isWaterloggable() {
        return resolveDefinition().map(CustomBlockDefinition::waterloggable).orElse(true);
    }

    public BlockState getRenderBlockState() {
        return resolveDefinition()
                .flatMap(CustomBlockDefinition::getModelState)
                .orElseGet(() -> CustomBlocks.CUSTOM_BLOCK.defaultBlockState());
    }

    public java.util.Optional<CustomBlockDefinition> getDefinition() {
        return resolveDefinition();
    }

    public boolean isLastPowered() {
        return lastPowered;
    }

    public void setLastPowered(boolean lastPowered) {
        this.lastPowered = lastPowered;
        setChanged();
    }

    private java.util.Optional<CustomBlockDefinition> resolveDefinition() {
        if (definitionId == null || level == null) return java.util.Optional.empty();
        var reg = level.registryAccess().lookup(BigChickenBlocksRegistries.CUSTOM_BLOCK_REGISTRY_KEY);
        java.util.Optional<CustomBlockDefinition> fromRegistry = reg.flatMap(r -> r.getOptional(definitionId));
        if (fromRegistry.isPresent()) {
            return fromRegistry;
        }
        // Fallback for literal data/<namespace>/block/<id>.json files.
        return CustomBlockDataLoader.get(definitionId);
    }

    /**
     * The definition is applied after the block state is placed, so the corner shape of this
     * block (and of the stairs next to it) is recomputed one tick later, once the definition is
     * available on the server.
     */
    private void scheduleShapeRefresh() {
        if (!(level instanceof ServerLevel serverLevel)) return;
        // Only stairs can have a corner shape, so skip the extra tick for every other block.
        if (!isStairsLike()) return;
        serverLevel.getServer().execute(this::refreshShape);
    }

    private void refreshShape() {
        if (!(level instanceof ServerLevel serverLevel)) return;
        BlockPos pos = getBlockPos();
        if (!serverLevel.isLoaded(pos)) return;
        if (serverLevel.getBlockEntity(pos) != this) return;
        if (getBlockState().getBlock() instanceof CustomBlock block) {
            block.refreshStairsShape(serverLevel, pos);
        }
    }

    @Override
    protected void saveAdditional(ValueOutput output) {
        super.saveAdditional(output);
        if (definitionId != null) output.putString("definition", definitionId.toString());
        output.putBoolean("last_powered", lastPowered);
    }

    @Override
    protected void loadAdditional(ValueInput input) {
        super.loadAdditional(input);
        this.definitionId = input.getString("definition").map(Identifier::tryParse).orElse(null);
        this.lastPowered = input.getBooleanOr("last_powered", false);
        this.cachedShape = null;
        this.cachedCollisionShape = null;
        scheduleShapeRefresh();
    }

    @Override
    public CompoundTag getUpdateTag(HolderLookup.Provider registries) {
        return saveWithoutMetadata(registries);
    }

    @Nullable
    @Override
    public Packet<ClientGamePacketListener> getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }
}
