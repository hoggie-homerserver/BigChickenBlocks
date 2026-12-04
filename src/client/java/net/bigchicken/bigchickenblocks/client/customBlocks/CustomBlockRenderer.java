package net.bigchicken.bigchickenblocks.client.customBlocks;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.Sheets;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
import net.minecraft.client.renderer.state.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.Half;
import net.minecraft.world.level.block.state.properties.SlabType;
import net.minecraft.world.phys.Vec3;
import net.bigchicken.bigchickenblocks.customBlocks.CustomBlock;
import net.bigchicken.bigchickenblocks.customBlocks.CustomBlockEntity;
import net.bigchicken.bigchickenblocks.customBlocks.CustomBlocks;

public class CustomBlockRenderer implements BlockEntityRenderer<CustomBlockEntity, CustomBlockRenderState> {

    public CustomBlockRenderer(BlockEntityRendererProvider.Context context) {
    }

    @Override
    public CustomBlockRenderState createRenderState() {
        return new CustomBlockRenderState();
    }

    @Override
    public void extractRenderState(CustomBlockEntity blockEntity, CustomBlockRenderState state, float partialTick, Vec3 cameraPos, ModelFeatureRenderer.CrumblingOverlay breakProgress) {
        BlockEntityRenderState.extractBase(blockEntity, state, breakProgress);
        state.renderBlockState = blockEntity.getRenderBlockState();
        if (state.blockState != null) {
            state.facing = state.blockState.getValue(CustomBlock.FACING);
            state.half = state.blockState.getValue(CustomBlock.HALF);
            state.shape = state.blockState.getValue(CustomBlock.SHAPE);
            state.doubleBlock = state.blockState.getValue(CustomBlock.DOUBLE);
        }
    }

    @Override
    public void submit(CustomBlockRenderState state, PoseStack poseStack, SubmitNodeCollector collector, CameraRenderState cameraRenderState) {
        BlockState visual = state.renderBlockState;
        if (visual == null) return;

        // No definition (or no valid model): show the placeholder cube so the block is still visible.
        if (visual.is(CustomBlocks.CUSTOM_BLOCK)) {
            var model = Minecraft.getInstance().getBlockRenderer().getBlockModel(visual);
            collector.submitBlockModel(poseStack, Sheets.solidBlockSheet(), model, 1.0F, 1.0F, 1.0F,
                    state.lightCoords, OverlayTexture.NO_OVERLAY, 0);
            return;
        }

        // Let the vanilla model handle its own rotation instead of rotating the pose, so texture
        // and hitbox always line up.
        if (visual.hasProperty(CustomBlock.FACING)) {
            visual = visual.setValue(CustomBlock.FACING, state.facing);
        }

        if (visual.hasProperty(BlockStateProperties.STAIRS_SHAPE)) {
            visual = visual.setValue(BlockStateProperties.STAIRS_SHAPE, state.shape);
        }

        if (visual.hasProperty(BlockStateProperties.SLAB_TYPE)) {
            SlabType type = state.doubleBlock
                    ? SlabType.DOUBLE
                    : (state.half == Half.TOP ? SlabType.TOP : SlabType.BOTTOM);
            submitBlock(poseStack, collector, state, visual.setValue(BlockStateProperties.SLAB_TYPE, type));
        } else if (visual.hasProperty(CustomBlock.HALF)) {
            if (state.doubleBlock) {
                submitBlock(poseStack, collector, state, visual.setValue(CustomBlock.HALF, Half.BOTTOM));
                submitBlock(poseStack, collector, state, visual.setValue(CustomBlock.HALF, Half.TOP));
            } else {
                submitBlock(poseStack, collector, state, visual.setValue(CustomBlock.HALF, state.half));
            }
        } else {
            submitBlock(poseStack, collector, state, visual);
        }
    }

    private static void submitBlock(PoseStack poseStack, SubmitNodeCollector collector, CustomBlockRenderState state, BlockState visual) {
        // Render the model directly to avoid face-culling issues when this BER occupies a block space.
        var model = Minecraft.getInstance().getBlockRenderer().getBlockModel(visual);
        collector.submitBlockModel(poseStack, Sheets.cutoutBlockSheet(), model, 1.0F, 1.0F, 1.0F,
                state.lightCoords, OverlayTexture.NO_OVERLAY, 0);
    }
}
