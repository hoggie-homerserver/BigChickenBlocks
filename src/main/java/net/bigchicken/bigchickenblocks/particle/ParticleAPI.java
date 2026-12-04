package net.bigchicken.bigchickenblocks.particle;

import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.phys.Vec3;

/**
 * Helpers for spawning coloured particles from BigChickenBlocks.
 */
public final class ParticleAPI {

    public ColoredParticleEffect recolor(ParticleOptions particle, float red, float green, float blue) {
        return ColoredParticleEffect.recolor(particle, red, green, blue);
    }

    public ColoredParticleEffect recolor(ParticleOptions particle, int rgb) {
        return ColoredParticleEffect.recolor(particle, rgb);
    }

    public ColoredParticleEffect tint(ParticleOptions particle, float red, float green, float blue) {
        return ColoredParticleEffect.tint(particle, red, green, blue);
    }

    public ColoredParticleEffect tint(ParticleOptions particle, int rgb) {
        return ColoredParticleEffect.tint(particle, rgb);
    }

    public ColoredParticleEffect blueFlame() {
        return ColoredParticleEffect.recolor(ParticleTypes.FLAME, 0.25F, 0.55F, 1.0F);
    }

    public int spawn(ServerLevel level, ParticleOptions effect, Vec3 pos, int count, double spread, double speed) {
        return level.sendParticles(effect, pos.x, pos.y, pos.z, count, spread, spread, spread, speed);
    }
}
