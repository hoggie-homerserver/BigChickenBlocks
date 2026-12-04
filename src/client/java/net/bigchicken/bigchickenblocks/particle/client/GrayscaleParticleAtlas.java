package net.bigchicken.bigchickenblocks.particle.client;

import com.mojang.blaze3d.platform.NativeImage;
import net.bigchicken.bigchickenblocks.BigChickenBlocks;
import net.minecraft.client.renderer.texture.SpriteContents;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.resources.metadata.animation.FrameSize;
import net.minecraft.resources.Identifier;
import net.minecraft.util.ARGB;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public final class GrayscaleParticleAtlas {

    public static final String NAMESPACE = BigChickenBlocks.MOD_ID;
    public static final String PATH_PREFIX = "grayscale/";

    private static volatile Map<Identifier, TextureAtlasSprite> grayscaleSprites = Map.of();

    private GrayscaleParticleAtlas() {
    }

    public static boolean isParticleAtlas(Identifier atlasId) {
        return TextureAtlas.LOCATION_PARTICLES.equals(atlasId);
    }

    public static Identifier grayscaleId(Identifier original) {
        return Identifier.fromNamespaceAndPath(NAMESPACE, PATH_PREFIX + original.getNamespace() + "/" + original.getPath());
    }

    public static TextureAtlasSprite getGrayscaleSprite(Identifier grayscaleId) {
        return grayscaleSprites.get(grayscaleId);
    }

    public static void capture(Map<Identifier, TextureAtlasSprite> stitchedSprites) {
        Map<Identifier, TextureAtlasSprite> grayscale = new HashMap<>();
        for (Map.Entry<Identifier, TextureAtlasSprite> entry : stitchedSprites.entrySet()) {
            Identifier id = entry.getKey();
            if (NAMESPACE.equals(id.getNamespace()) && id.getPath().startsWith(PATH_PREFIX)) {
                grayscale.put(id, entry.getValue());
            }
        }
        grayscaleSprites = Map.copyOf(grayscale);
        BigChickenBlocks.LOGGER.debug("Captured {} greyscale particle sprites", grayscale.size());
    }

    public static List<SpriteContents> addGrayscaleVariants(List<SpriteContents> sprites) {
        List<SpriteContents> result = new ArrayList<>(sprites.size() * 2);
        int created = 0;
        for (SpriteContents sprite : sprites) {
            result.add(sprite);
            SpriteContents grayscale = createGrayscaleVariant(sprite);
            if (grayscale != null) {
                result.add(grayscale);
                created++;
            }
        }
        BigChickenBlocks.LOGGER.debug("Added {} greyscale particle sprites to the atlas", created);
        return result;
    }

    private static SpriteContents createGrayscaleVariant(SpriteContents original) {
        if (!(original instanceof SpriteContentsMetadata metadata)) {
            return null;
        }
        NativeImage image = metadata.bigchickenblocks$originalImage();
        if (image == null || image.format() != NativeImage.Format.RGBA) {
            return null;
        }

        try {
            int width = image.getWidth();
            int height = image.getHeight();
            int maxLuminance = 0;
            for (int y = 0; y < height; y++) {
                for (int x = 0; x < width; x++) {
                    int argb = image.getPixel(x, y);
                    if (ARGB.alpha(argb) == 0) {
                        continue;
                    }
                    int luminance = luminance(argb);
                    if (luminance > maxLuminance) {
                        maxLuminance = luminance;
                    }
                }
            }
            if (maxLuminance <= 0) {
                return null;
            }
            float scale = 255.0F / maxLuminance;

            NativeImage grayscale = new NativeImage(NativeImage.Format.RGBA, width, height, false);
            for (int y = 0; y < height; y++) {
                for (int x = 0; x < width; x++) {
                    int argb = image.getPixel(x, y);
                    int alpha = ARGB.alpha(argb);
                    if (alpha == 0) {
                        grayscale.setPixel(x, y, 0);
                        continue;
                    }
                    int l = Math.min(255, Math.round(luminance(argb) * scale));
                    grayscale.setPixel(x, y, ARGB.color(alpha, l, l, l));
                }
            }

            return new SpriteContents(
                    grayscaleId(original.name()),
                    new FrameSize(original.width(), original.height()),
                    grayscale,
                    metadata.bigchickenblocks$animationMetadata(),
                    metadata.bigchickenblocks$additionalMetadata(),
                    metadata.bigchickenblocks$textureMetadata()
            );
        } catch (RuntimeException exception) {
            BigChickenBlocks.LOGGER.warn("Could not create greyscale copy of particle sprite {}: {}",
                    original.name(), exception.toString());
            return null;
        }
    }

    private static int luminance(int argb) {
        return (int) (ARGB.red(argb) * 0.3F + ARGB.green(argb) * 0.59F + ARGB.blue(argb) * 0.11F);
    }
}
