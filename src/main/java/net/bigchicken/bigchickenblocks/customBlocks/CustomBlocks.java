package net.bigchicken.bigchickenblocks.customBlocks;

import net.fabricmc.fabric.api.object.builder.v1.block.entity.FabricBlockEntityTypeBuilder;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.PushReaction;
import net.bigchicken.bigchickenblocks.BigChickenBlocks;

public class CustomBlocks {
    public static final Identifier CUSTOM_BLOCK_ID = BigChickenBlocks.id("custom_block");

    public static final Block CUSTOM_BLOCK = Registry.register(
            BuiltInRegistries.BLOCK,
            CUSTOM_BLOCK_ID,
            new CustomBlock(BlockBehaviour.Properties.of()
                    .strength(-1.0F, 3600000.0F)
                    .noLootTable()
                    .noOcclusion()
                    .pushReaction(PushReaction.BLOCK)
                    .lightLevel(state -> state.getValue(CustomBlock.LIGHT))
                    .isValidSpawn((state, level, pos, type) -> false)
                    .isRedstoneConductor((state, level, pos) -> false)
                    .isSuffocating((state, level, pos) -> false)
                    .isViewBlocking((state, level, pos) -> false)
                    .setId(ResourceKey.create(Registries.BLOCK, CUSTOM_BLOCK_ID)))
    );

    public static final BlockEntityType<CustomBlockEntity> CUSTOM_BLOCK_ENTITY = Registry.register(
            BuiltInRegistries.BLOCK_ENTITY_TYPE,
            CUSTOM_BLOCK_ID,
            FabricBlockEntityTypeBuilder.create(CustomBlockEntity::new, CUSTOM_BLOCK).build()
    );

    public static final Item CUSTOM_BLOCK_ITEM = Registry.register(
            BuiltInRegistries.ITEM,
            CUSTOM_BLOCK_ID,
            new BlockItem(CUSTOM_BLOCK, new Item.Properties()
                    .setId(ResourceKey.create(Registries.ITEM, CUSTOM_BLOCK_ID))
                    .useBlockDescriptionPrefix())
    );

    public static void initialize() {
        // static init does registration
    }
}
