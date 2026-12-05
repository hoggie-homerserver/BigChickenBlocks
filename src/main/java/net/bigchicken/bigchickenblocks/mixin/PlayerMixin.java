package net.bigchicken.bigchickenblocks.mixin;

import net.bigchicken.bigchickenblocks.BigChickenGameRules;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Player.class)
public abstract class PlayerMixin {

    @Inject(method = "canAddPassenger", at = @At("RETURN"), cancellable = true, require = 0)
    protected void bigchickenblocks$allowPlayersAsVehicles(Entity passenger, CallbackInfoReturnable<Boolean> cir) {
        if (!cir.getReturnValue()
                && BigChickenGameRules.playersCanBeRidden(((Player) (Object) this).level())
                && !((Player) (Object) this).isSpectator()
                && !((Player) (Object) this).isSleeping()
                && ((Player) (Object) this).isAlive()) {
            cir.setReturnValue(true);
        }
    }
}