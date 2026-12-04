package net.bigchicken.bigchickenblocks.mixin.client;

import net.minecraft.client.particle.ParticleEngine;
import net.minecraft.client.particle.ParticleResources;
import net.minecraft.util.RandomSource;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(ParticleEngine.class)
public interface ParticleEngineAccessor {
    @Accessor("resourceManager")
    ParticleResources bigchickenblocks$getResourceManager();

    @Accessor("random")
    RandomSource bigchickenblocks$getRandom();
}
