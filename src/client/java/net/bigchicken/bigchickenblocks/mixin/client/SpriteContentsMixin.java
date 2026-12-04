package net.bigchicken.bigchickenblocks.mixin.client;

import com.mojang.blaze3d.platform.NativeImage;
import net.bigchicken.bigchickenblocks.particle.client.SpriteContentsMetadata;
import net.minecraft.client.renderer.texture.SpriteContents;
import net.minecraft.client.resources.metadata.animation.AnimationMetadataSection;
import net.minecraft.client.resources.metadata.animation.FrameSize;
import net.minecraft.client.resources.metadata.texture.TextureMetadataSection;
import net.minecraft.resources.Identifier;
import net.minecraft.server.packs.metadata.MetadataSectionType;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.List;
import java.util.Optional;

@Mixin(SpriteContents.class)
public class SpriteContentsMixin implements SpriteContentsMetadata {

    @Shadow
    @Final
    private NativeImage originalImage;

    @Unique
    private Optional<AnimationMetadataSection> bigchickenblocks$animationMetadata = Optional.empty();

    @Unique
    private List<MetadataSectionType.WithValue<?>> bigchickenblocks$additionalMetadata = List.of();

    @Unique
    private Optional<TextureMetadataSection> bigchickenblocks$textureMetadata = Optional.empty();

    @Inject(
            method = "<init>(Lnet/minecraft/resources/Identifier;Lnet/minecraft/client/resources/metadata/animation/FrameSize;Lcom/mojang/blaze3d/platform/NativeImage;Ljava/util/Optional;Ljava/util/List;Ljava/util/Optional;)V",
            at = @At("RETURN")
    )
    private void bigchickenblocks$captureMetadata(Identifier name, FrameSize frameSize,
                                                  NativeImage originalImage,
                                                  Optional<AnimationMetadataSection> animationMetadata,
                                                  List<MetadataSectionType.WithValue<?>> additionalMetadata,
                                                  Optional<TextureMetadataSection> textureMetadata,
                                                  CallbackInfo ci) {
        this.bigchickenblocks$animationMetadata = animationMetadata;
        this.bigchickenblocks$additionalMetadata = additionalMetadata;
        this.bigchickenblocks$textureMetadata = textureMetadata;
    }

    @Override
    public NativeImage bigchickenblocks$originalImage() {
        return this.originalImage;
    }

    @Override
    public Optional<AnimationMetadataSection> bigchickenblocks$animationMetadata() {
        return this.bigchickenblocks$animationMetadata;
    }

    @Override
    public List<MetadataSectionType.WithValue<?>> bigchickenblocks$additionalMetadata() {
        return this.bigchickenblocks$additionalMetadata;
    }

    @Override
    public Optional<TextureMetadataSection> bigchickenblocks$textureMetadata() {
        return this.bigchickenblocks$textureMetadata;
    }
}
