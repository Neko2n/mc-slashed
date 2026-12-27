## Slashed Datapacks

### Weapon Types

Use json files in *<namespace>/slashed/weapon_type/* to define the attributes of different weapon types.

Weapon type files contain the following fields:
- *attack_type* - Valid values: *cooldown*, *spam*, *hold*, *charge*
- *effects.swing* - The particles/sounds played on swing. Values are formatted as "namespace:location".
- *effects.hit* - The particles/sounds played on hit. Values are formatted as "namespace:location".
- *destruction_action* - How the weapon destroys blocks when used to mine. Values are formatted as "namespace:location".
- *has_block_capability* - Whether you can block attacks with this weapon using RMB. Valid values: *true*, *false*.
- *dual_wield* - Whether you can dual-wield this weapon. Valid values: *true*, *false*.

### Weapon Overrides

Use *weapon_overrides.json* to assign specific weapon types to specific items.

Format is "namespace:location": "namespace:location"

Example: "minecraft:iron_pickaxe": "slashed:heavy"