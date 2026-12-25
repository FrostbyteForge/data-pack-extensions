# Data Pack Extensions

Adds some useful features relating to data packs.

# Data Pack Selection Screen

This mod adds a data pack selection screen to the world options menu, similar to the one for resource packs. It can also be opened by pressing 'M'

This mod also adds a hotkey to reload data packs. It uses 'N' by default.

# Global Data Packs

This mod adds a global data packs menu next to the resource packs menu. All data packs enabled in this menu will be enabled in every world you join.

# Modifying Player Data

This mod bypasses the player check when using /data, so you can modify player data. This feature can be disabled in the mod's settings.

# Mod Check

This mod includes a built-in function to check if it's installed to prevent issues like your data pack trying to modify player data without the mod being installed. You can run the check with `execute if function data-pack-extensions:exists run (command)`

# Recipes With Component Checks On Inputs

Using this mod, custom recipes can check for components on the inputs. Example:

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