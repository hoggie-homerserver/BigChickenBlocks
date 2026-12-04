package net.bigchicken.bigchickenblocks.mixin.client;

import net.bigchicken.bigchickenblocks.particle.client.GrayscaleParticleAtlas;
import net.minecraft.client.renderer.texture.SpriteContents;
import net.minecraft.client.renderer.texture.SpriteLoader;
import net.minecraft.resources.Identifier;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

import java.util.List;

@Mixin(SpriteLoader.class)
public class SpriteLoaderMixin {

    @Shadow
    @Final
    private Identifier location;

    @ModifyVariable(method = "stitch", at = @At("HEAD"), argsOnly = true)
    private List<SpriteContents> bigchickenblocks$addGrayscaleVariants(List<SpriteContents> sprites) {
        if (!GrayscaleParticleAtlas.isParticleAtlas(this.location)) {
            return sprites;
        }
        return GrayscaleParticleAtlas.addGrayscaleVariants(sprites);
    }
}
