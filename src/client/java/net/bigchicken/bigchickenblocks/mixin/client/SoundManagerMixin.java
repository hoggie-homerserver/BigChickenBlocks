package net.bigchicken.bigchickenblocks.mixin.client;

import net.bigchicken.bigchickenblocks.client.sound.SoundVariants;
import net.minecraft.client.sounds.SoundManager;
import net.minecraft.client.sounds.WeighedSoundEvents;
import net.minecraft.resources.Identifier;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.util.profiling.ProfilerFiller;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Coerce;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.Map;

@Mixin(SoundManager.class)
public class SoundManagerMixin {

    @Shadow
    @Final
    private Map<Identifier, WeighedSoundEvents> registry;

    @Inject(
            method = "apply(Lnet/minecraft/client/sounds/SoundManager$Preparations;Lnet/minecraft/server/packs/resources/ResourceManager;Lnet/minecraft/util/profiling/ProfilerFiller;)V",
            at = @At("TAIL"),
            require = 1
    )
    private void bigchickenblocks$addVariants(@Coerce Object preparations, ResourceManager resourceManager, ProfilerFiller profiler, CallbackInfo ci) {
        SoundVariants.addVariants(this.registry);
    }
}
