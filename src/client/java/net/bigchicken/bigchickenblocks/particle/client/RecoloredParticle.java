package net.bigchicken.bigchickenblocks.particle.client;

import net.bigchicken.bigchickenblocks.particle.ColoredParticleMode;

/** Implemented by the SingleQuadParticle mixin so the particle engine can apply a colour. */
public interface RecoloredParticle {
    void bigchickenblocks$setParticleColor(float red, float green, float blue, float alpha, ColoredParticleMode mode);
}
