package net.bigchicken.bigchickenblocks.mixin;

import net.bigchicken.bigchickenblocks.BigChickenGameRules;
import net.bigchicken.bigchickenblocks.playerdata.VisualFireable;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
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

    @Inject(method = "couldAcceptPassenger", at = @At("RETURN"), cancellable = true, require = 0)
    protected void bigchickenblocks$allowPlayersCouldAcceptPassenger(CallbackInfoReturnable<Boolean> cir) {
        if (!cir.getReturnValue()
                && (Object) this instanceof ServerPlayer player
                && BigChickenGameRules.playersCanBeRidden(player.level())
                && !player.isSpectator()
                && !player.isSleeping()
                && player.isAlive()) {
            cir.setReturnValue(true);
        }
    }

    @Redirect(method = "startRiding(Lnet/minecraft/world/entity/Entity;ZZ)Z", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/EntityType;canSerialize()Z"))
    private boolean bigchickenblocks$allowPlayerVehicleSerialize(EntityType<?> type, Entity vehicle, boolean force, boolean silent) {
        if (type == EntityType.PLAYER && vehicle instanceof ServerPlayer player && BigChickenGameRules.playersCanBeRidden(player.level())) {
            return true;
        }
        return type.canSerialize();
    }
}