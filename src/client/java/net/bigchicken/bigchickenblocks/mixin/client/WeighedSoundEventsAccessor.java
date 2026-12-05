package net.bigchicken.bigchickenblocks.mixin.client;

import net.minecraft.client.sounds.WeighedSoundEvents;
import net.minecraft.client.sounds.Weighted;
import net.minecraft.client.resources.sounds.Sound;
import net.minecraft.network.chat.Component;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Mutable;
import org.spongepowered.asm.mixin.gen.Accessor;

import java.util.List;

@Mixin(WeighedSoundEvents.class)
public interface WeighedSoundEventsAccessor {

    @Accessor("list")
    List<Weighted<Sound>> bigchickenblocks$getList();

    @Accessor("subtitle")
    Component bigchickenblocks$getSubtitle();

    @Accessor("subtitle")
    @Mutable
    void bigchickenblocks$setSubtitle(Component subtitle);
}
