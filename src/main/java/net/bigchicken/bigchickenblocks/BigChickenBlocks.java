package net.bigchicken.bigchickenblocks;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.minecraft.resources.Identifier;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import net.bigchicken.bigchickenblocks.creativeTabs.TabManager;
import net.bigchicken.bigchickenblocks.customBlocks.CustomBlockDataLoader;

public class BigChickenBlocks implements ModInitializer {
    public static final String MOD_ID = "bigchickenblocks";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    @Override
    public void onInitialize() {
        BigChickenBlocksRegistries.initialize();
        BigChickenGameRules.initialize();
        net.bigchicken.bigchickenblocks.particle.BigChickenParticles.initialize();
        net.bigchicken.bigchickenblocks.customBlocks.CustomBlocks.initialize();
        TabManager.initialize();

        ServerLifecycleEvents.END_DATA_PACK_RELOAD.register((server, resourceManager, success) ->
                CustomBlockDataLoader.reload(resourceManager));
        ServerLifecycleEvents.SERVER_STARTED.register(server ->
                CustomBlockDataLoader.reload(server.getResourceManager()));
    }

    public static Identifier id(String path) {
        return Identifier.fromNamespaceAndPath(MOD_ID, path);
    }
}
