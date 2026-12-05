package net.bigchicken.bigchickenblocks.customBlocks;

import com.google.gson.JsonElement;
import com.mojang.serialization.JsonOps;
import net.bigchicken.bigchickenblocks.BigChickenBlocks;
import net.minecraft.resources.FileToIdConverter;
import net.minecraft.resources.Identifier;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.util.StrictJsonParser;

import java.io.Reader;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

/**
 * Loads custom block definitions from the literal {@code data/<namespace>/block/<id>.json} path.
 *
 * <p>This complements the dynamic registry ({@code data/<namespace>/bigchickenblocks/block/<id>.json}).
 */
public final class CustomBlockDataLoader {

    private static final FileToIdConverter LISTER = FileToIdConverter.json("block");
    private static volatile Map<Identifier, CustomBlockDefinition> definitions = Map.of();

    private CustomBlockDataLoader() {
    }

    public static void reload(ResourceManager resourceManager) {
        Map<Identifier, CustomBlockDefinition> loaded = new HashMap<>();
        LISTER.listMatchingResources(resourceManager).forEach((fileId, resource) -> {
            Identifier id = LISTER.fileToId(fileId);
            try (Reader reader = resource.openAsReader()) {
                JsonElement json = StrictJsonParser.parse(reader);
                CustomBlockDefinition definition = CustomBlockDefinition.CODEC.parse(JsonOps.INSTANCE, json)
                        .getOrThrow(msg -> new IllegalStateException(msg));
                loaded.put(id, definition);
            } catch (Exception e) {
                BigChickenBlocks.LOGGER.error("[BCB] Failed to load custom block definition {} from {}", id, fileId, e);
            }
        });
        definitions = Map.copyOf(loaded);
        validateReferences(resourceManager, loaded);
        BigChickenBlocks.LOGGER.info("[BCB] Loaded {} custom block definitions from data/<ns>/block", definitions.size());
    }

    private static void validateReferences(ResourceManager resourceManager, Map<Identifier, CustomBlockDefinition> loaded) {
        loaded.forEach((id, def) -> {
            def.tickReplaceDefinition().ifPresent(ref -> warnMissingReference(resourceManager, loaded, id, "tick_replace_definition", ref));
            def.onPoweredDefinition().ifPresent(ref -> warnMissingReference(resourceManager, loaded, id, "on_powered_definition", ref));
            def.onUnpoweredDefinition().ifPresent(ref -> warnMissingReference(resourceManager, loaded, id, "on_unpowered_definition", ref));
            def.onPlaceFunction().ifPresent(ref -> warnMissingFunction(resourceManager, id, "on_place_function", ref));
            def.onBreakFunction().ifPresent(ref -> warnMissingFunction(resourceManager, id, "on_break_function", ref));
            def.minToolTier().ifPresent(tier -> {
                switch (tier.toLowerCase()) {
                    case "wood", "wooden", "stone", "copper", "iron", "gold", "golden", "diamond", "netherite" -> {}
                    default -> BigChickenBlocks.LOGGER.warn("[BCB] Definition '{}' has unknown min_tool_tier '{}'", id, tier);
                }
            });
        });
    }

    private static void warnMissingFunction(ResourceManager resourceManager, Identifier sourceId, String field, Identifier ref) {
        Identifier path = Identifier.fromNamespaceAndPath(ref.getNamespace(), "function/" + ref.getPath() + ".mcfunction");
        if (resourceManager.getResource(path).isPresent()) return;
        BigChickenBlocks.LOGGER.warn("[BCB] Definition '{}' references missing function '{}' ({})", sourceId, field, ref);
    }

    private static void warnMissingReference(ResourceManager resourceManager, Map<Identifier, CustomBlockDefinition> loaded, Identifier sourceId, String field, Identifier ref) {
        if (loaded.containsKey(ref)) {
            return;
        }
        Identifier dynamicPath = Identifier.fromNamespaceAndPath(ref.getNamespace(), "bigchickenblocks/block/" + ref.getPath() + ".json");
        if (resourceManager.getResource(dynamicPath).isPresent()) {
            return;
        }
        BigChickenBlocks.LOGGER.warn("[BCB] Definition '{}' references missing {} '{}' (no matching file found in data/<ns>/block or data/<ns>/bigchickenblocks/block)", sourceId, field, ref);
    }

    public static Optional<CustomBlockDefinition> get(Identifier id) {
        return Optional.ofNullable(definitions.get(id));
    }
}
