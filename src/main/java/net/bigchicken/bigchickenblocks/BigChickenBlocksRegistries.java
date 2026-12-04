package net.bigchicken.bigchickenblocks;

import net.fabricmc.fabric.api.event.registry.DynamicRegistries;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceKey;
import net.bigchicken.bigchickenblocks.creativeTabs.CreativeTabConfig;
import net.bigchicken.bigchickenblocks.creativeTabs.sources.ItemSource;
import net.bigchicken.bigchickenblocks.creativeTabs.sources.ItemSourceTypes;
import net.bigchicken.bigchickenblocks.customBlocks.CustomBlockDefinition;

public class BigChickenBlocksRegistries {
    public static final ResourceKey<Registry<CreativeTabConfig>> CREATIVE_TABS_REGISTRY_KEY =
            ResourceKey.createRegistryKey(BigChickenBlocks.id("creative_tab"));

    public static final ResourceKey<Registry<ItemSource>> ITEM_SOURCE_REGISTRY_KEY =
            ResourceKey.createRegistryKey(BigChickenBlocks.id("item_source"));

    /**
     * Datapack path: {@code data/<namespace>/bigchickenblocks/block/<id>.json}.
     */
    public static final ResourceKey<Registry<CustomBlockDefinition>> CUSTOM_BLOCK_REGISTRY_KEY =
            ResourceKey.createRegistryKey(BigChickenBlocks.id("block"));

    public static void initialize() {
        DynamicRegistries.register(CREATIVE_TABS_REGISTRY_KEY, CreativeTabConfig.CODEC);
        DynamicRegistries.register(ITEM_SOURCE_REGISTRY_KEY, ItemSourceTypes.CODEC);
        DynamicRegistries.registerSynced(CUSTOM_BLOCK_REGISTRY_KEY, CustomBlockDefinition.CODEC);
    }
}
