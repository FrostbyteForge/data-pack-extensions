# Data Pack Extensions

Adds some useful features relating to data packs.

# Data Pack Selection Screen

This mod adds a data pack selection screen to the world options menu, similar to the one for resource packs. It can also be opened by pressing `M`

This mod also adds a hotkey to reload data packs. It uses `N` by default.

# Global Data Packs

This mod adds a global data packs menu next to the resource packs menu. All data packs enabled in this menu will be enabled in every world you join.

# Modifying Player Data

This mod bypasses the player check when using /data, so you can modify player data. This feature is quite unstable, and may not work for all player data. This feature can be disabled in the mod's settings.

# Mod Check

This mod includes a built-in function to check if it's installed to prevent issues like your data pack trying to modify player data without the mod being installed. You can run the check with `execute if function datapackextensions:exists run (command)`

# Recipes With Component Checks On Inputs

Using this mod, custom recipes can check for components on the inputs.

**Recipe With Component Check Example:**

``` json
{
  "type": "crafting_shapeless",
  "ingredients": [
    {
      "item": "diamond",
      "components": {
        "custom_data": {
          "magic": true
        }
      }
    }
  ],
  "result": {
    "id": "diamond_block"
  }
}

```

Using this recipe, a diamond with the custom data {magic:true} can be crafted into a diamond block. This feature can be disabled in the mod's settings. Data packs with component checks will still be loaded if the feature is disabled, but the component check will be skipped.

# Break Block Triggers

This mod adds a break block trigger for both advancements and enchantments.

**Advancement Example**:

``` json
{
  "criteria": {
    "trigger": {
      "trigger": "datapackextensions:break_block",
      "conditions": {
        "block": {
          "blocks": "diamond_block"
        }
      }
    }
  },
  "rewards": {
    "experience": 100
  }
}
```

This advancement would grant a player 100 experience the first time they break a diamond block. This feature can be disabled in the mod's settings. Any advancements that use this feature will not be loaded.

**Enchantment Example**:

``` json
{
  "description": "Diamond Ping",
  "supported_items": "#minecraft:pickaxes",
  "weight": 1,
  "max_level": 1,
  "min_cost": {
    "base": 0,
    "per_level_above_first": 0
  },
  "max_cost": {
    "base": 0,
    "per_level_above_first": 0
  },
  "anvil_cost": 0,
  "slots": [
    "mainhand"
  ],
  "effects": {
    "datapackextensions:break_block": [
      {
        "requirements": {
          "type": "match_block",
          "blocks": "diamond_block"
        },
        "effect": {
          "type": "play_sound",
          "sound": "entity.player.levelup",
          "volume": 1,
          "pitch": 1
        }
      }
    ]
  }
}
```

This enchantment plays the level up sound when you break a diamond block with a pickaxe that has this enchantment. This feature can be disabled in the mod's settings. Any enchantments that use this feature will not be loaded.

# Experimental Features Bypass

This mod bypasses the warning about using experimental features when joining a world. This feature can be disabled in the mod's settings.

# Custom Items

This mod lets you add custom items to the creative inventory. Custom items can be created through JSON files in the folder "item" under your namespace. You also must create an item_group, that keeps your items grouped together.

**Custom Item Example:**

``` json
{
  "base": "apple",
  "components": {
    "item_name": "Edible Stick",
    "item_model": "stick"
  },
  "weight": 1
}
```

**Item Group Example**

``` json
{
  "weight": 2,
  "creative_categories": [
    "food_and_drinks"
  ],
  "items": [
    "edible_items:edible_stick"
  ]
}
```

This item would add an apple that looks like a stick to the food and drinks creative tab. Weight determines the order that the items are added. A lower weight means added earlier. The components and weight field are optional. This feature can be disabled in the mod's settings.

# Click Event Run Command Bypass

This mod lets you bypass the permission level check, as well as the warnings for the run_command click event using the custom event `datapackextensions:run_command`

**Dialog Click Event Permission Level Bypass Example:**

``` json
{
  "type": "notice",
  "title": "Title",
  "inputs": [
    {
      "type": "text",
      "key": "input",
      "label": "Print to chat"
    }
  ],
  "action": {
    "label": "OK",
    "action": {
      "type": "dynamic/custom",
      "id": "datapackextensions:run_command",
      "additions": {
        "command": "setblock ~ ~ ~ $(input)"
      }
    }
  }
}
```

This dialog lets the user input a block, and when the action is triggered, the block at the player's location will be set to their input block.

This feature can be controlled in the mod's settings. There are 3 options:

**NONE:** The vanilla `run_command` click event will be used.

**SKIP_WARNING:** The warning screen will be skipped.

**FULL:** The warning screen will be skipped, and the command will run at the function permission level. This setting is EXTREMELY dangerous, as clients may be able to send fake click event packets to the server. Only use this setting with people you trust.

# /gui Command

This mod adds a /gui command that allows you to open or close a block entity or an entity's gui for a player. This command only supports block entities and entities that implement the `MenuProvider` interface, so it may not support all entities and block entities with a gui. This feature can be disabled in the mod's settings, but it requires a game restart.

**Open Block Entity Gui Example:**

`/gui @a open block 0 0 0`

This command would open the gui of a block entity at 0 0 0 for all players.

**Open Entity Gui Example:**

`/gui @a open entity @n[type=chest_minecart]`

This command would open the gui of the nearest chest minecart to the source of the command for all players.

**Close Gui Example:**

`/gui @a close`

This command would close the gui of all players with a container open.

# Function Permission Level Override

This mod lets you set the permission level for data pack functions in singleplayer. The permission level can be set in the mod's settings.

# Execute If Function With Arguments

This mod lets you pass arguments into functions when using `/execute if function` or `/execute unless function` This feature can be disabled in the mod's settings, but it requires a game restart.

You can do this with the `with_arguments` tag. You can then either pass the arguments directly: `{argument:value}` or give the path to some nbt data: `with entity @s {}` The `{}` grabs the root of the data, so our function can access any nbt value on the entity.

**Execute With Arguments Example:**

Using the function:
`$execute if data entity @s {Health:$(Health)f} run return 1`

You could run the command:
`/execute if function with_arguments namespace:health_check with entity Player2 {} run kill @s`

That command would kill the entity who ran the command if they have the same amount of health as 'Player2'

# Execute If Data Matches

This mod lets you compare data when using `/execute if data` or `/execute unless data` This feature can be disabled in the mod's settings, but it requires a game restart.

You can do this by using the `matches` tag. You then pass two NBT sources to compare. You can use the `{}` for the path to grab the root of the source's data, so you could check if two sources share **all** of their data.

**Execute If Data Matches Example:**

`/execute if data matches entity @s Health entity Player2 Health run kill @s`

That command would kill the entity who ran the command if they have the same amount of health as 'Player2'
