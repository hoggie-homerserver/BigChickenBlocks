package net.bigchicken.bigchickenblocks.mixin;

import net.bigchicken.bigchickenblocks.BigChickenGameRules;
import net.bigchicken.bigchickenblocks.playerdata.VisualFireable;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import org.jetbrains.annotations.Nullable;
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
    @Nullable
    private Entity vehicle;

    @Shadow
    protected abstract void setSharedFlag(int index, boolean value);
    @Shadow
    public abstract boolean isPassenger();
    @Shadow
    public abstract void stopRiding();
    @Shadow
    public abstract boolean canRide(Entity vehicle);
    @Shadow
    protected abstract boolean canAddPassenger(Entity passenger);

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

    @Inject(method = "startRiding(Lnet/minecraft/world/entity/Entity;ZZ)Z", at = @At("HEAD"), cancellable = true)
    private void bigchickenblocks$allowRidingPlayer(Entity vehicle, boolean force, boolean silent, CallbackInfoReturnable<Boolean> cir) {
        if (vehicle == null) return;
        if (!(vehicle instanceof ServerPlayer player)) return;
        if (!BigChickenGameRules.playersCanBeRidden(player.level())) return;

        Entity self = (Entity) (Object) this;
        if (vehicle == this.vehicle) {
            cir.setReturnValue(false);
            return;
        }
        // loop check
        Entity e = vehicle;
        while (e.getVehicle() != null) {
            if (e.getVehicle() == self) {
                cir.setReturnValue(false);
                return;
            }
            e = e.getVehicle();
        }
        if (!force && (!this.canRide(vehicle) || !((EntityAccessor) vehicle).bigchickenblocks$canAddPassenger(self))) {
            cir.setReturnValue(false);
            return;
        }
        if (this.isPassenger()) {
            this.stopRiding();
        }
        this.vehicle = vehicle;
        ((EntityAccessor) vehicle).bigchickenblocks$addPassenger(self);
        cir.setReturnValue(true);
    }
}
