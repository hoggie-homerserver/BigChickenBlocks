package net.bigchicken.bigchickenblocks.particle;

import com.mojang.serialization.Codec;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;

/**
 * How a {@link ColoredParticleEffect} applies its colour to a particle.
 */
public enum ColoredParticleMode {

    /**
     * Multiplies the particle's own colour with the configured colour.
     *
     * <p>Works on every sprite and keeps the original shading, but cannot change the hue of a
     * sprite that is already coloured. Use this when you just want to dim or warm an effect up.
     */
    TINT("tint"),

    /**
     * Replaces the particle's colour with the configured colour.
     *
     * <p>This is the mode that turns a flame blue. It renders the particle through a greyscale
     * copy of its sprite (generated at atlas stitch time, no resource pack needed) and tints that
     * copy, preserving luminance, shading and animation frames.
     */
    RECOLOR("recolor");

    private final String id;

    ColoredParticleMode(String id) {
        this.id = id;
    }

    public String getId() {
        return id;
    }

    public static ColoredParticleMode byId(String id) {
        for (ColoredParticleMode mode : values()) {
            if (mode.id.equals(id)) {
                return mode;
            }
        }
        return RECOLOR;
    }

    public static final Codec<ColoredParticleMode> CODEC =
            Codec.STRING.xmap(ColoredParticleMode::byId, ColoredParticleMode::getId);

    public static final StreamCodec<ByteBuf, ColoredParticleMode> STREAM_CODEC =
            ByteBufCodecs.STRING_UTF8.map(ColoredParticleMode::byId, ColoredParticleMode::getId);
}
