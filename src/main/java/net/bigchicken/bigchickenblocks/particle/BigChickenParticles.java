package net.bigchicken.bigchickenblocks.particle;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.Registry;
import net.minecraft.core.particles.ParticleType;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.Identifier;
import net.bigchicken.bigchickenblocks.BigChickenBlocks;

public final class BigChickenParticles {

    public static final Identifier COLORED_ID = BigChickenBlocks.id("colored");

    public static final ParticleType<ColoredParticleEffect> COLORED = new ParticleType<>(false) {
        @Override
        public MapCodec<ColoredParticleEffect> codec() {
            return ColoredParticleEffect.CODEC;
        }

        @Override
        public StreamCodec<? super RegistryFriendlyByteBuf, ColoredParticleEffect> streamCodec() {
            return ColoredParticleEffect.STREAM_CODEC;
        }
    };

    private BigChickenParticles() {
    }

    public static void initialize() {
        Registry.register(BuiltInRegistries.PARTICLE_TYPE, COLORED_ID, COLORED);
    }
}
