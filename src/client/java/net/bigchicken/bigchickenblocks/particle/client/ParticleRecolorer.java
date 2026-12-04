package net.bigchicken.bigchickenblocks.particle.client;

import net.bigchicken.bigchickenblocks.particle.ColoredParticleEffect;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.ParticleProvider;
import net.minecraft.client.particle.ParticleResources;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.util.RandomSource;

public final class ParticleRecolorer {

    private ParticleRecolorer() {
    }

    public static Particle create(ParticleResources resourceManager, ClientLevel level, RandomSource random,
                                  ColoredParticleEffect effect,
                                  double x, double y, double z,
                                  double velocityX, double velocityY, double velocityZ) {
        net.bigchicken.bigchickenblocks.BigChickenBlocks.LOGGER.info("[BCB] createParticle inner={} r={} g={} b={} a={} mode={}",
                effect.particle(), effect.red(), effect.green(), effect.blue(), effect.alpha(), effect.mode());
        System.out.println("[BCB] createParticle inner=" + effect.particle() + " r=" + effect.red() + " g=" + effect.green() + " b=" + effect.blue() + " mode=" + effect.mode());
        ParticleOptions inner = effect.particle();
        if (inner instanceof ColoredParticleEffect) {
            return null;
        }

        ParticleProvider<ParticleOptions> provider = resolveProvider(resourceManager, inner);
        if (provider == null) {
            net.bigchicken.bigchickenblocks.BigChickenBlocks.LOGGER.warn("[BCB] No provider for inner particle: {}", inner);
            return null;
        }

        Particle particle = provider.createParticle(inner, level, x, y, z, velocityX, velocityY, velocityZ, random);
        net.bigchicken.bigchickenblocks.BigChickenBlocks.LOGGER.info("[BCB] Inner particle: {} recolored={}", particle, particle instanceof RecoloredParticle);
        if (particle instanceof RecoloredParticle recolored) {
            recolored.bigchickenblocks$setParticleColor(effect.red(), effect.green(), effect.blue(), effect.alpha(), effect.mode());
        }
        return particle;
    }

    @SuppressWarnings("unchecked")
    private static ParticleProvider<ParticleOptions> resolveProvider(ParticleResources resourceManager, ParticleOptions effect) {
        int rawId = BuiltInRegistries.PARTICLE_TYPE.getId(effect.getType());
        return (ParticleProvider<ParticleOptions>) resourceManager.getProviders().get(rawId);
    }
}
