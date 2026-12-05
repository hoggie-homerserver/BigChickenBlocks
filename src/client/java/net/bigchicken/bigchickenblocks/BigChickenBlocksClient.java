package net.bigchicken.bigchickenblocks;

import net.bigchicken.bigchickenblocks.client.ExampleGuiCommand;
import net.bigchicken.bigchickenblocks.client.creativeTabs.ClientTabManager;
import net.bigchicken.bigchickenblocks.client.customBlocks.CustomBlockRenderer;
import net.bigchicken.bigchickenblocks.customBlocks.CustomBlocks;
import net.bigchicken.bigchickenblocks.mixin.client.ParticleEngineAccessor;
import net.bigchicken.bigchickenblocks.particle.BigChickenParticles;
import net.bigchicken.bigchickenblocks.particle.client.ParticleRecolorer;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.particle.v1.ParticleFactoryRegistry;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderers;

public class BigChickenBlocksClient implements ClientModInitializer {

    @Override
    public void onInitializeClient() {
        ExampleGuiCommand.initialize();
        ClientTabManager.initialize();
        BlockEntityRenderers.register(CustomBlocks.CUSTOM_BLOCK_ENTITY, CustomBlockRenderer::new);

        ParticleFactoryRegistry.getInstance().register(BigChickenParticles.COLORED, (effect, level, x, y, z, dx, dy, dz, random) -> {
            BigChickenBlocks.LOGGER.info("[BCB] factory inner={} r={} g={} b={} a={} mode={}",
                    effect.particle(), effect.red(), effect.green(), effect.blue(), effect.alpha(), effect.mode());
            System.out.println("[BCB] factory inner=" + effect.particle() + " r=" + effect.red() + " g=" + effect.green() + " b=" + effect.blue() + " mode=" + effect.mode());
            ParticleEngineAccessor engine = (ParticleEngineAccessor) Minecraft.getInstance().particleEngine;
            return ParticleRecolorer.create(engine.bigchickenblocks$getResourceManager(), level, random, effect, x, y, z, dx, dy, dz);
        });
    }
}
