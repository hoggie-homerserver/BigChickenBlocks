package net.bigchicken.bigchickenblocks.mixin;

import net.bigchicken.bigchickenblocks.BigChickenGameRules;
import net.bigchicken.bigchickenblocks.playerdata.VisualFireable;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Entity.class)
public abstract class EntityMixin implements VisualFireable {

    @Shadow
    @Final
    protected static int FLAG_ONFIRE;
    @Shadow
    private boolean hasVisualFire;

    @Shadow
    protected abstract void setSharedFlag(int index, boolean value);

    @Override
    public void bigchickenblocks$setHasVisualFire(boolean hasVisualFire) {
        this.hasVisualFire = hasVisualFire;
        setSharedFlag(FLAG_ONFIRE, hasVisualFire);
    }

    @Inject(method = "canAddPassenger", at = @At("RETURN"), cancellable = true)
    protected void bigchickenblocks$allowPlayersAsVehicles(Entity passenger, CallbackInfoReturnable<Boolean> cir) {
        if (!cir.getReturnValue()
                && (Object) this instanceof ServerPlayer player
                && BigChickenGameRules.playersCanBeRidden(player.level())
                && !player.isSpectator()
                && !player.isSleeping()
                && player.isAlive()) {
            cir.setReturnValue(true);
        }
    }
}
