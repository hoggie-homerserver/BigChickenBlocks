package net.bigchicken.bigchickenblocks.particle.client;

import com.mojang.blaze3d.platform.NativeImage;
import net.minecraft.client.resources.metadata.animation.AnimationMetadataSection;
import net.minecraft.client.resources.metadata.texture.TextureMetadataSection;
import net.minecraft.server.packs.metadata.MetadataSectionType;

import java.util.List;
import java.util.Optional;

/**
 * Exposes {@link net.minecraft.client.renderer.texture.SpriteContents} constructor data so a
 * greyscale copy can be built with identical animation/texture settings.
 */
public interface SpriteContentsMetadata {

    NativeImage bigchickenblocks$originalImage();

    Optional<AnimationMetadataSection> bigchickenblocks$animationMetadata();

    List<MetadataSectionType.WithValue<?>> bigchickenblocks$additionalMetadata();

    Optional<TextureMetadataSection> bigchickenblocks$textureMetadata();
}
