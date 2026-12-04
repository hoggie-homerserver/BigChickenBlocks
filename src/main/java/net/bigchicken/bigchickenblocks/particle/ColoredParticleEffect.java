package net.bigchicken.bigchickenblocks.particle;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleType;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.util.ARGB;

/**
 * Wraps any other particle effect and applies a colour to it.
 *
 * <p>Registered as {@code bigchickenblocks:colored}, so it works with {@code /particle},
 * datapacks, {@code ServerLevel.sendParticles} and the network protocol. The inner effect keeps
 * all of its own behaviour; only colour and optionally the rendered sprite are changed.
 *
 * <pre>{@code
 * /particle bigchickenblocks:colored{particle:{type:"minecraft:flame"},red:0.2,green:0.5,blue:1.0}
 * }</pre>
 *
 * <p>Only billboard (single-quad) particles can be recoloured. Effects rendered through a special
 * renderer ignore the colour.
 */
public record ColoredParticleEffect(
        ParticleOptions particle,
        float red,
        float green,
        float blue,
        float alpha,
        ColoredParticleMode mode
) implements ParticleOptions {

    public static final MapCodec<ColoredParticleEffect> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
            Codec.lazyInitialized(() -> ParticleTypes.CODEC)
                    .fieldOf("particle").forGetter(ColoredParticleEffect::particle),
            Codec.FLOAT.optionalFieldOf("red", 1.0F).forGetter(ColoredParticleEffect::red),
            Codec.FLOAT.optionalFieldOf("green", 1.0F).forGetter(ColoredParticleEffect::green),
            Codec.FLOAT.optionalFieldOf("blue", 1.0F).forGetter(ColoredParticleEffect::blue),
            Codec.FLOAT.optionalFieldOf("alpha", 1.0F).forGetter(ColoredParticleEffect::alpha),
            ColoredParticleMode.CODEC.optionalFieldOf("mode", ColoredParticleMode.RECOLOR)
                    .forGetter(ColoredParticleEffect::mode)
    ).apply(instance, ColoredParticleEffect::new));

    public static final StreamCodec<RegistryFriendlyByteBuf, ColoredParticleEffect> STREAM_CODEC = StreamCodec.composite(
            ParticleTypes.STREAM_CODEC, ColoredParticleEffect::particle,
            ByteBufCodecs.FLOAT, ColoredParticleEffect::red,
            ByteBufCodecs.FLOAT, ColoredParticleEffect::green,
            ByteBufCodecs.FLOAT, ColoredParticleEffect::blue,
            ByteBufCodecs.FLOAT, ColoredParticleEffect::alpha,
            ColoredParticleMode.STREAM_CODEC, ColoredParticleEffect::mode,
            ColoredParticleEffect::new
    );

    @Override
    public ParticleType<?> getType() {
        return BigChickenParticles.COLORED;
    }

    /** Replaces sprite colour, allowing recolouring of pre-coloured sprites such as flames. */
    public static ColoredParticleEffect recolor(ParticleOptions particle, float red, float green, float blue) {
        return new ColoredParticleEffect(particle, red, green, blue, 1.0F, ColoredParticleMode.RECOLOR);
    }

    /** Replaces sprite colour using a packed {@code 0xRRGGBB} colour. */
    public static ColoredParticleEffect recolor(ParticleOptions particle, int rgb) {
        return recolor(particle, ARGB.red(rgb) / 255.0F, ARGB.green(rgb) / 255.0F, ARGB.blue(rgb) / 255.0F);
    }

    /** Multiplies sprite colour with the given colour. */
    public static ColoredParticleEffect tint(ParticleOptions particle, float red, float green, float blue) {
        return new ColoredParticleEffect(particle, red, green, blue, 1.0F, ColoredParticleMode.TINT);
    }

    /** Multiplies sprite colour using a packed {@code 0xRRGGBB} colour. */
    public static ColoredParticleEffect tint(ParticleOptions particle, int rgb) {
        return tint(particle, ARGB.red(rgb) / 255.0F, ARGB.green(rgb) / 255.0F, ARGB.blue(rgb) / 255.0F);
    }

    public ColoredParticleEffect withAlpha(float alpha) {
        return new ColoredParticleEffect(particle, red, green, blue, alpha, mode);
    }

    public ColoredParticleEffect withMode(ColoredParticleMode mode) {
        return new ColoredParticleEffect(particle, red, green, blue, alpha, mode);
    }

    public ColoredParticleEffect withColor(float red, float green, float blue) {
        return new ColoredParticleEffect(particle, red, green, blue, alpha, mode);
    }
}
