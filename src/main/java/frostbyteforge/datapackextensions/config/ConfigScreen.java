package frostbyteforge.datapackextensions.config;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import frostbyteforge.datapackextensions.DataPackExtensions;
import me.shedaniel.clothconfig2.api.ConfigBuilder;
import me.shedaniel.clothconfig2.api.ConfigCategory;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

import java.io.IOException;
import java.nio.file.Files;

public class ConfigScreen {
    public Screen createConfigScreen(Screen parent) {
        ConfigBuilder configBuilder = ConfigBuilder.create()
                .setTitle(Component.literal("Data Pack Extensions Config"))
                .setParentScreen(parent);

        ConfigCategory generalCategory = configBuilder.getOrCreateCategory(Component.literal("General"));
        ConfigCategory commandCategory = configBuilder.getOrCreateCategory(Component.literal("Commands"));
        ConfigCategory bypassCategory = configBuilder.getOrCreateCategory(Component.literal("Bypasses"));

        generalCategory.addEntry(configBuilder.entryBuilder().startBooleanToggle(
                Component.literal("Component Checks In Recipe Inputs"),
                ModConfig.recipeInputsUseComponents
                ).setDefaultValue(true)
                .setTooltip(Component.literal("Determines whether or not custom recipes can check for item components on inputs"))
                .setSaveConsumer(newValue -> ModConfig.recipeInputsUseComponents = newValue)
                .build()
        );

        generalCategory.addEntry(configBuilder.entryBuilder().startBooleanToggle(
                                Component.literal("Break Block Enchantments"),
                                ModConfig.breakBlockEnchantment
                        ).setDefaultValue(true)
                        .setTooltip(Component.literal("Determines whether or not custom enchantments can trigger when a block is broken"))
                        .setSaveConsumer(newValue -> ModConfig.breakBlockEnchantment = newValue)
                        .build()
        );

        generalCategory.addEntry(configBuilder.entryBuilder().startBooleanToggle(
                                Component.literal("Break Block Advancements"),
                                ModConfig.breakBlockAdvancement
                        ).setDefaultValue(true)
                        .setTooltip(Component.literal("Determines whether or not custom advancements can trigger when a block is broken"))
                        .setSaveConsumer(newValue -> ModConfig.breakBlockAdvancement = newValue)
                        .build()
        );

        generalCategory.addEntry(configBuilder.entryBuilder().startBooleanToggle(
                                Component.literal("Custom Items Enabled"),
                                ModConfig.customItemsEnabled
                        ).setDefaultValue(true)
                        .setTooltip(Component.literal("Determines whether or not data packs can register custom items to the creative inventory"))
                        .setSaveConsumer(newValue -> ModConfig.customItemsEnabled = newValue)
                        .build()
        );

        commandCategory.addEntry(configBuilder.entryBuilder().startBooleanToggle(
                                Component.literal("/gui Command Enabled"),
                                ModConfig.guiCommandEnabled
                        ).setDefaultValue(true)
                        .setTooltip(Component.literal("Determines whether or not the /gui command is enabled (Requires a game restart)"))
                        .setSaveConsumer(newValue -> ModConfig.guiCommandEnabled = newValue)
                        .build()
        );

        commandCategory.addEntry(configBuilder.entryBuilder().startBooleanToggle(
                                Component.literal("Execute With Arguments"),
                                ModConfig.executeWithArguments
                        ).setDefaultValue(true)
                        .setTooltip(Component.literal("Determines whether or not the /execute if function can pass function arguments (Requires a game restart)"))
                        .setSaveConsumer(newValue -> ModConfig.executeWithArguments = newValue)
                        .build()
        );

        commandCategory.addEntry(configBuilder.entryBuilder().startBooleanToggle(
                                Component.literal("Execute If Data Matches"),
                                ModConfig.executeDataMatches
                        ).setDefaultValue(true)
                        .setTooltip(Component.literal("Determines whether or not the /execute if data can check if data matches (Requires a game restart)"))
                        .setSaveConsumer(newValue -> ModConfig.executeDataMatches = newValue)
                        .build()
        );

        commandCategory.addEntry(configBuilder.entryBuilder().startBooleanToggle(
                                Component.literal("Can Modify Player Data"),
                                ModConfig.canModifyPlayerData
                        ).setDefaultValue(true)
                        .setTooltip(Component.literal("Determines whether or not the /data command can modify player data."))
                        .setSaveConsumer(newValue -> ModConfig.canModifyPlayerData = newValue)
                        .build()
        );

        bypassCategory.addEntry(configBuilder.entryBuilder().startBooleanToggle(
                                Component.literal("Bypass Experimental Features Warnings"),
                                ModConfig.bypassExperimentalFeaturesWarnings
                        ).setDefaultValue(true)
                        .setTooltip(Component.literal("Determines whether or not the mod will bypass experimental features warnings"))
                        .setSaveConsumer(newValue -> ModConfig.bypassExperimentalFeaturesWarnings = newValue)
                        .build()
        );

        bypassCategory.addEntry(configBuilder.entryBuilder().startEnumSelector(
                                Component.literal("Click Event Run Command Bypass"),
                                ModConfig.clickEventBypass.class,
                                ModConfig.clickEventBypassMode
                        ).setDefaultValue(ModConfig.clickEventBypass.SKIP_WARNING)
                        .setTooltip(Component.literal("The bypass method for run_command click events."))
                        .setSaveConsumer(newValue -> ModConfig.clickEventBypassMode = newValue)
                        .build()
        );

        Integer[] functionPermissionLevels = new Integer[] {
                1,
                2,
                3,
                4
        };

        bypassCategory.addEntry(configBuilder.entryBuilder().startSelector(
                Component.literal("Function Permission Level"),
                functionPermissionLevels,
                ModConfig.functionPermissionLevel
                ).setDefaultValue(2)
                        .setNameProvider(integer -> switch (integer) {
                            case 1 -> Component.literal("Moderator");
                            case 3 -> Component.literal("Admin");
                            case 4 -> Component.literal("Owner");
                            default -> Component.literal("Gamemaster");
                        })
                .setTooltip(Component.literal("The permission level of data pack functions"))
                .setSaveConsumer(newValue -> ModConfig.functionPermissionLevel = newValue)
                .build()
        );


        configBuilder.setSavingRunnable(() -> {
            ModConfig.saveModConfig();

            if (DataPackExtensions.server != null) {
                DataPackExtensions.server.reloadResources(DataPackExtensions.server.getPackRepository().getSelectedIds());
            }
        });
;
        return configBuilder.build();
    }
}
