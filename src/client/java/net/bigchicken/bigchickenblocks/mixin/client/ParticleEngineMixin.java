package net.bigchicken.bigchickenblocks.mixin.client;

import net.bigchicken.bigchickenblocks.particle.ColoredParticleEffect;
import net.bigchicken.bigchickenblocks.particle.client.ParticleRecolorer;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.ParticleEngine;
import net.minecraft.client.particle.ParticleResources;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.util.RandomSource;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(ParticleEngine.class)
public class ParticleEngineMixin {

    @Shadow
    @Final
    private ParticleResources resourceManager;

    @Shadow
    protected ClientLevel level;

    @Shadow
    @Final
    private RandomSource random;

    @Inject(method = "createParticle", at = @At("HEAD"), cancellable = true)
    private void bigchickenblocks$createColoredParticle(ParticleOptions options,
                                                        double x, double y, double z,
                                                        double xSpeed, double ySpeed, double zSpeed,
                                                        CallbackInfoReturnable<Particle> cir) {
        if (!(options instanceof ColoredParticleEffect colored)) {
            return;
        }
        net.bigchicken.bigchickenblocks.BigChickenBlocks.LOGGER.info("[BCB] Colored particle create: {}", colored);
        Particle result = ParticleRecolorer.create(this.resourceManager, this.level, this.random, colored,
                x, y, z, xSpeed, ySpeed, zSpeed);
        net.bigchicken.bigchickenblocks.BigChickenBlocks.LOGGER.info("[BCB] Colored particle result: {}", result);
        if (result != null) {
            ((ParticleEngine) (Object) this).add(result);
        }
        cir.setReturnValue(result);
    }
}
