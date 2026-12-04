package net.bigchicken.bigchickenblocks.mixin;

import net.bigchicken.bigchickenblocks.customBlocks.CustomBlock;
import net.bigchicken.bigchickenblocks.customBlocks.CustomBlockDataLoader;
import net.bigchicken.bigchickenblocks.customBlocks.CustomBlockDefinition;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(BlockBehaviour.BlockStateBase.class)
public class BlockStateBaseMixin {

    @Inject(method = "getLightEmission", at = @At("HEAD"), cancellable = true)
    private void bigchickenblocks$overrideLight(CallbackInfoReturnable<Integer> cir) {
        BlockState state = (BlockState) (Object) this;
        if (state.getBlock() instanceof CustomBlock) {
            return; // handled by custom block state property
        }
        Identifier id = BuiltInRegistries.BLOCK.getKey(state.getBlock());
        CustomBlockDataLoader.get(id).ifPresent(def -> {
            int light = def.lightLevel();
            if (light > 0) {
                cir.setReturnValue(Math.min(15, light));
            }
        });
    }
}
