package net.bigchicken.bigchickenblocks.mixin;

import net.bigchicken.bigchickenblocks.customBlocks.CustomBlock;
import net.bigchicken.bigchickenblocks.customBlocks.CustomBlockDataLoader;
import net.bigchicken.bigchickenblocks.customBlocks.CustomBlockDefinition;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(BlockBehaviour.class)
public class BlockBehaviourMixin {

    @Inject(method = "getDestroyProgress", at = @At("HEAD"), cancellable = true)
    private void bigchickenblocks$overrideDestroyProgress(BlockState state, Player player, BlockGetter level, BlockPos pos,
                                                           CallbackInfoReturnable<Float> cir) {
        if (state.getBlock() instanceof CustomBlock) {
            return; // CustomBlock handles its own per-definition destroy time.
        }
        Identifier id = BuiltInRegistries.BLOCK.getKey(state.getBlock());
        CustomBlockDataLoader.get(id).flatMap(CustomBlockDefinition::destroyTime).ifPresent(destroyTime -> {
            if (destroyTime < 0.0F) {
                cir.setReturnValue(0.0F);
                return;
            }
            int divisor = player.hasCorrectToolForDrops(state) ? 30 : 100;
            cir.setReturnValue(player.getDestroySpeed(state) / destroyTime / (float) divisor);
        });
    }
}
