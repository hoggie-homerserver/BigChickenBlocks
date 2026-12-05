package net.bigchicken.bigchickenblocks.mixin;

import net.bigchicken.bigchickenblocks.BigChickenGameRules;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.network.chat.Component;
import net.minecraft.server.commands.RideCommand;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(RideCommand.class)
public class RideCommandMixin {

    @Inject(method = "mount", at = @At("HEAD"), cancellable = true)
    private static void bigchickenblocks$allowPlayerMount(CommandSourceStack source, Entity rider, Entity vehicle, CallbackInfoReturnable<Integer> cir) throws Exception {
        if (vehicle.getType() != EntityType.PLAYER) {
            return;
        }
        if (!(vehicle.level() instanceof ServerLevel serverLevel) || !BigChickenGameRules.playersCanBeRidden(serverLevel)) {
            return; // vanilla will throw ERROR_MOUNTING_PLAYER
        }

        Entity currentVehicle = rider.getVehicle();
        if (currentVehicle != null) {
            throw new com.mojang.brigadier.exceptions.Dynamic2CommandExceptionType(
                    (a, b) -> Component.translatable("commands.ride.mount.failure.already_riding", a, b)
            ).create(rider.getDisplayName(), currentVehicle.getDisplayName());
        }
        if (rider.getSelfAndPassengers().anyMatch(e -> e == vehicle)) {
            throw new com.mojang.brigadier.exceptions.SimpleCommandExceptionType(
                    Component.translatable("commands.ride.mount.failure.loop")
            ).create();
        }
        if (rider.level() != vehicle.level()) {
            throw new com.mojang.brigadier.exceptions.SimpleCommandExceptionType(
                    Component.translatable("commands.ride.mount.failure.wrong_dimension")
            ).create();
        }
        if (!rider.startRiding(vehicle, true, true)) {
            throw new com.mojang.brigadier.exceptions.Dynamic2CommandExceptionType(
                    (a, b) -> Component.translatable("commands.ride.mount.failure.generic", a, b)
            ).create(rider.getDisplayName(), vehicle.getDisplayName());
        }
        serverLevel.getChunkSource().sendToTrackingPlayersAndSelf(vehicle, new net.minecraft.network.protocol.game.ClientboundSetPassengersPacket(vehicle));
        source.sendSuccess(() -> Component.translatable("commands.ride.mount.success", rider.getDisplayName(), vehicle.getDisplayName()), true);
        cir.setReturnValue(1);
    }
}
