package net.bigchicken.bigchickenblocks.client.sound;

import net.bigchicken.bigchickenblocks.BigChickenBlocks;
import net.bigchicken.bigchickenblocks.mixin.client.WeighedSoundEventsAccessor;
import net.minecraft.client.resources.sounds.Sound;
import net.minecraft.client.sounds.WeighedSoundEvents;
import net.minecraft.client.sounds.Weighted;
import net.minecraft.resources.Identifier;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

public final class SoundVariants {
    private SoundVariants() {}

    public static void addVariants(Map<Identifier, WeighedSoundEvents> registry) {
        Map<Identifier, WeighedSoundEvents> extra = new HashMap<>();
        int added = 0;

        for (Map.Entry<Identifier, WeighedSoundEvents> entry : registry.entrySet()) {
            WeighedSoundEvents base = entry.getValue();
            List<Weighted<Sound>> sounds = ((WeighedSoundEventsAccessor) base).bigchickenblocks$getList();
            if (sounds.size() < 2) continue;

            for (int i = 0; i < sounds.size(); i++) {
                Identifier id = Identifier.fromNamespaceAndPath(
                        entry.getKey().getNamespace(),
                        entry.getKey().getPath() + "_" + (i + 1)
                );
                if (registry.containsKey(id) || extra.containsKey(id)) continue; // never override a real event

                WeighedSoundEvents variant = new WeighedSoundEvents(id, null);
                ((WeighedSoundEventsAccessor) variant).bigchickenblocks$setSubtitle(((WeighedSoundEventsAccessor) base).bigchickenblocks$getSubtitle());
                variant.addSound(sounds.get(i));
                extra.put(id, variant);
                added++;
            }
        }

        registry.putAll(extra);
        BigChickenBlocks.LOGGER.info("[BCB] Registered {} sound variant event(s)", added);
    }
}
