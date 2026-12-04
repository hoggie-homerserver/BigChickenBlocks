package net.bigchicken.bigchickenblocks.mixin;

import net.bigchicken.bigchickenblocks.customBlocks.CustomBlock;
import net.bigchicken.bigchickenblocks.customBlocks.CustomBlockDefinition;
import net.bigchicken.bigchickenblocks.customBlocks.CustomBlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Explosion;
import net.minecraft.world.level.ExplosionDamageCalculator;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.FluidState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.Optional;

@Mixin(ExplosionDamageCalculator.class)
public class ExplosionDamageCalculatorMixin {

    @Inject(method = "getBlockExplosionResistance", at = @At("HEAD"), cancellable = true)
    private void bigchickenblocks$customExplosionResistance(Explosion explosion, BlockGetter level, BlockPos pos,
                                                            BlockState state, FluidState fluidState,
                                                            CallbackInfoReturnable<Optional<Float>> cir) {
        if (!(state.getBlock() instanceof CustomBlock)) {
            return;
        }
        if (!(level.getBlockEntity(pos) instanceof CustomBlockEntity custom)) {
            return;
        }
        float resistance = custom.getDefinition().map(CustomBlockDefinition::explosionResistance).orElse(3600000.0F);
        cir.setReturnValue(Optional.of(resistance));
    }
}
