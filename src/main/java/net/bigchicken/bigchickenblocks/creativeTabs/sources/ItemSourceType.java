package net.bigchicken.bigchickenblocks.creativeTabs.sources;

import com.mojang.serialization.Lifecycle;
import com.mojang.serialization.MapCodec;
import net.minecraft.core.MappedRegistry;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceKey;
import net.bigchicken.bigchickenblocks.BigChickenBlocks;

public record ItemSourceType<T extends ItemSource>(MapCodec<T> codec) {
    public static final Registry<ItemSourceType<?>> REGISTRY = new MappedRegistry<>(
            ResourceKey.createRegistryKey(BigChickenBlocks.id("item_source")), Lifecycle.stable()
    );
}
