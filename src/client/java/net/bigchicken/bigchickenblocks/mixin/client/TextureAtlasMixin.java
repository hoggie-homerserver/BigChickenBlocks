package net.bigchicken.bigchickenblocks.mixin.client;

import net.bigchicken.bigchickenblocks.particle.client.GrayscaleParticleAtlas;
import net.minecraft.client.renderer.texture.SpriteLoader;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.resources.Identifier;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(TextureAtlas.class)
public class TextureAtlasMixin {

    @Shadow
    @Final
    private Identifier location;

    @Inject(method = "upload", at = @At("TAIL"))
    private void bigchickenblocks$captureGrayscaleSprites(SpriteLoader.Preparations preparations, CallbackInfo ci) {
        if (!GrayscaleParticleAtlas.isParticleAtlas(this.location)) {
            return;
        }
        GrayscaleParticleAtlas.capture(preparations.regions());
    }
}
