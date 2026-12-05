![modloader: fabric](https://img.shields.io/badge/modloader-fabric-dbd0b4)
![environment: client and server](https://img.shields.io/badge/environment-client%20and%20server-b01fe0)

[![ko-fi](https://ko-fi.com/img/githubbutton_sm.svg)](https://ko-fi.com/G2Z820M9XT)

# BigChickenBlocks

Datapack-driven custom content for Fabric (currently 1.21.11). Create custom blocks with vanilla models, custom shapes/collision, waterlogging, light, growth, redstone, and creative-tab entries.

Depends on **BigChickenLibrary**.

## Datapack paths

Custom block definitions are loaded from either path:
- `data/<namespace>/bigchickenblocks/block/<id>.json` (dynamic registry)
- `data/<namespace>/block/<id>.json` (literal fallback)

After changing datapack files, run `/reload`. Some properties (like light) are baked into block state at placement, so place a new block to test.

## Custom block definition (`.../block/<id>.json`)

```json
{
  "model": "minecraft:stone",
  "shape": [
    { "from": [0, 0, 0], "to": [16, 16, 16] }
  ],
  "collision_shape": [
    { "from": [0, 0, 0], "to": [16, 16, 16] }
  ],
  "waterloggable": false,
  "stair_connecting": false,
  "walk_through": false,
  "light_level": 0,
  "destroy_time": 1.5,
  "blast_resistance": 6.0,
  "random_ticks": false,
  "growth_chance": 1.0,
  "growth_items": ["minecraft:bone_meal"],
  "tick_replace_definition": "practicebot:example_crop_grown",
  "can_place_on": ["minecraft:farmland", "minecraft:dirt"],
  "redstone_power": 0,
  "strong_redstone_power": 0,
  "comparator_output": 0,
  "on_powered_definition": "practicebot:example_redstone_on",
  "on_unpowered_definition": "practicebot:example_redstone",
  "on_powered_command": "say powered",
  "on_unpowered_command": "say unpowered"
}
```

### Fields

- `shape` - outline/selection boxes (16x16x16 model units). Default full block.
- `collision_shape` - collision boxes. Empty list = no collision.
- `model` - vanilla block id whose model/state is rendered.
- `waterloggable` - allow waterlogging (default `true`, also requires gamerule).
- `stair_connecting` - allow stair corner connections for stair-like models (default `true`, also requires gamerule).
- `walk_through` - removes collision but keeps outline (default `false`).
- `light_level` - emitted light 0-15 (default `0`). Baked at placement.
- `destroy_time` - mining hardness; negative = unbreakable (default `-1.0`).
- `blast_resistance` - blast resistance (default `3600000.0`).
- `random_ticks` - receive random ticks (default `false`).
- `growth_chance` - chance to advance on random tick, 0.0-1.0 (default `1.0`).
- `growth_items` - items that advance growth when used on the block (e.g. bonemeal).
- `tick_replace_definition` - definition id to swap to on growth/random tick.
- `can_place_on` - block ids this block may be placed on.
- `redstone_power` - weak redstone output 0-15.
- `strong_redstone_power` - strong/direct redstone output 0-15.
- `comparator_output` - comparator output 0-15.
- `on_powered_definition` / `on_unpowered_definition` - definition swaps on redstone edge.
- `on_powered_command` / `on_unpowered_command` - command/function run on redstone edge.

## Creative tabs

BigChickenBlocks provides datapack-defined creative tabs and item sources.

### Item Source (`bigchickenblocks/item_source`)

Types: `bigchickenblocks:item`, `bigchickenblocks:loot`, `bigchickenblocks:group`.

Example custom block item:
```json
{
  "type": "bigchickenblocks:item",
  "item": {
    "id": "bigchickenblocks:custom_block",
    "components": {
      "minecraft:item_model": "minecraft:stone",
      "minecraft:block_entity_data": {
        "id": "bigchickenblocks:custom_block",
        "definition": "practicebot:example_stone"
      },
      "minecraft:item_name": {"text":"Example Stone","color":"gray"}
    }
  }
}
```

### Creative Tab (`bigchickenblocks/creative_tab`)

```json
{
  "icon": { "id": "minecraft:diamond" },
  "title": "My Tab",
  "items": [ ... ]
}
```

## Gamerules

- `custom_block_waterlogging` - enable/disable custom block waterlogging.
- `custom_block_stair_connecting` - enable/disable stair corner connecting.

Both also require the per-block JSON flags (`waterloggable`, `stair_connecting`).

## Notes

- Use the exact block definition id in `minecraft:block_entity_data.definition`.
- For crops/growth, use multiple definition files chained with `tick_replace_definition`.
- Redstone commands run server-side at the block position.


