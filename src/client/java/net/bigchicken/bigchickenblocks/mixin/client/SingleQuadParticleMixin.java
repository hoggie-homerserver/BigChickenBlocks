package net.bigchicken.bigchickenblocks.mixin.client;

import net.bigchicken.bigchickenblocks.particle.ColoredParticleMode;
import net.bigchicken.bigchickenblocks.particle.client.GrayscaleParticleAtlas;
import net.bigchicken.bigchickenblocks.particle.client.RecoloredParticle;
import net.minecraft.client.particle.SingleQuadParticle;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.util.ARGB;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;

import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(SingleQuadParticle.class)
public abstract class SingleQuadParticleMixin implements RecoloredParticle {

    @Shadow
    protected TextureAtlasSprite sprite;

    @Shadow
    protected float rCol;
    @Shadow
    protected float gCol;
    @Shadow
    protected float bCol;
    @Shadow
    protected float alpha;

    @Unique
    private float bigchickenblocks$red = 1.0F;
    @Unique
    private float bigchickenblocks$green = 1.0F;
    @Unique
    private float bigchickenblocks$blue = 1.0F;
    @Unique
    private float bigchickenblocks$alpha = 1.0F;
    @Unique
    private ColoredParticleMode bigchickenblocks$mode;
    @Unique
    private TextureAtlasSprite bigchickenblocks$lastSprite;
    @Unique
    private TextureAtlasSprite bigchickenblocks$grayscaleSprite;

    @Override
    public void bigchickenblocks$setParticleColor(float red, float green, float blue, float alpha, ColoredParticleMode mode) {
        this.bigchickenblocks$red = red;
        this.bigchickenblocks$green = green;
        this.bigchickenblocks$blue = blue;
        this.bigchickenblocks$alpha = alpha;
        this.bigchickenblocks$mode = mode;
        this.bigchickenblocks$lastSprite = null;
        this.bigchickenblocks$grayscaleSprite = null;

        // Apply directly to vanilla particle color fields. The grayscale sprite supplies
        // luminance; vertex color multiplies it, so this works without intercepting colorFromFloat.
        if (mode == ColoredParticleMode.RECOLOR) {
            this.rCol = red;
            this.gCol = green;
            this.bCol = blue;
            this.alpha = this.alpha * alpha;
        } else if (mode == ColoredParticleMode.TINT) {
            this.rCol = this.rCol * red;
            this.gCol = this.gCol * green;
            this.bCol = this.bCol * blue;
            this.alpha = this.alpha * alpha;
        }
    }

    @Inject(method = "getU0", at = @At("HEAD"), cancellable = true)
    private void bigchickenblocks$u0(CallbackInfoReturnable<Float> cir) {
        TextureAtlasSprite grayscale = bigchickenblocks$grayscaleSprite();
        if (grayscale != null) {
            cir.setReturnValue(grayscale.getU0());
        }
    }

    @Inject(method = "getU1", at = @At("HEAD"), cancellable = true)
    private void bigchickenblocks$u1(CallbackInfoReturnable<Float> cir) {
        TextureAtlasSprite grayscale = bigchickenblocks$grayscaleSprite();
        if (grayscale != null) {
            cir.setReturnValue(grayscale.getU1());
        }
    }

    @Inject(method = "getV0", at = @At("HEAD"), cancellable = true)
    private void bigchickenblocks$v0(CallbackInfoReturnable<Float> cir) {
        TextureAtlasSprite grayscale = bigchickenblocks$grayscaleSprite();
        if (grayscale != null) {
            cir.setReturnValue(grayscale.getV0());
        }
    }

    @Inject(method = "getV1", at = @At("HEAD"), cancellable = true)
    private void bigchickenblocks$v1(CallbackInfoReturnable<Float> cir) {
        TextureAtlasSprite grayscale = bigchickenblocks$grayscaleSprite();
        if (grayscale != null) {
            cir.setReturnValue(grayscale.getV1());
        }
    }



    @Unique
    private TextureAtlasSprite bigchickenblocks$grayscaleSprite() {
        if (this.bigchickenblocks$mode != ColoredParticleMode.RECOLOR) {
            return null;
        }
        TextureAtlasSprite current = this.sprite;
        if (current == null) {
            return null;
        }
        if (current != this.bigchickenblocks$lastSprite) {
            this.bigchickenblocks$lastSprite = current;
            this.bigchickenblocks$grayscaleSprite = GrayscaleParticleAtlas.getGrayscaleSprite(
                    GrayscaleParticleAtlas.grayscaleId(current.contents().name()));
        }
        return this.bigchickenblocks$grayscaleSprite;
    }
}
