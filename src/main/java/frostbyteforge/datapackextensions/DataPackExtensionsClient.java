package frostbyteforge.datapackextensions;

import com.mojang.blaze3d.platform.InputConstants;
import frostbyteforge.datapackextensions.item.DataPackItems;
import frostbyteforge.datapackextensions.item.SyncDataPackItemsPayload;
import frostbyteforge.datapackextensions.selection_screen.DataPackSelectionScreen;
import frostbyteforge.datapackextensions.selection_screen.GlobalDataPacksScreen;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.creativetab.v1.CreativeModeTabEvents;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.server.permissions.Permissions;
import net.minecraft.world.flag.FeatureFlagSet;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

import java.nio.file.Files;
import java.util.HashMap;
import java.util.Map;

public class DataPackExtensionsClient implements ClientModInitializer {
    private static final KeyMapping.Category KEYMAPPING_CATEGORY = KeyMapping.Category.register(DataPackExtensions.id("data-pack-extensions"));

    public static Map<String, KeyMapping> keyMappings = new HashMap<>();

    @Override
    public void onInitializeClient() {
        registerKeybinds();

        registerDataPackItems();

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            if (keyMappings.get("OpenDataPacks").consumeClick() && DataPackExtensions.server != null) {
                Minecraft.getInstance().setScreenAndShow(new DataPackSelectionScreen(DataPackExtensions.server, null));
            }

            if (keyMappings.get("ReloadDataPacks").consumeClick() && client.player != null) {
                if (client.player.permissions().hasPermission(Permissions.COMMANDS_GAMEMASTER)) {
                    client.player.connection.sendCommand("reload");
                }
            }
        });

        if (!Files.exists(GlobalDataPacksScreen.ENABLED_PACKS_PATH)) {
            GlobalDataPacksScreen.setEnabledPacks();
        }
    }

    private static void registerKeybinds() {
        keyMappings.put(
                "OpenDataPacks",
                KeyMappingHelper.registerKeyMapping(
                        new KeyMapping(
                                "Open Data Pack Selection Screen",
                                InputConstants.Type.KEYBOARD,
                                InputConstants.KEY_M,
                                KEYMAPPING_CATEGORY
                        )
                )
        );

        keyMappings.put(
                "ReloadDataPacks",
                KeyMappingHelper.registerKeyMapping(
                        new KeyMapping(
                                "Reload Data Packs",
                                InputConstants.Type.KEYBOARD,
                                InputConstants.KEY_N,
                                KEYMAPPING_CATEGORY
                        )
                )
        );
    }

    private static void registerDataPackItems() {
        BuiltInRegistries.CREATIVE_MODE_TAB.registryKeySet().forEach(creativeModeTab -> {
            CreativeModeTabEvents.modifyOutputEvent(creativeModeTab).register(output -> {
                DataPackItems.dataPackItems.forEach(item -> {
                    Item baseItem = BuiltInRegistries.ITEM.getValue(Identifier.parse(item.base()));
                    if (baseItem != Items.AIR && item.creative_categories().contains(creativeModeTab.identifier().getPath())) {
                        ItemStack stack = new ItemStack(baseItem);
                        stack.applyComponents(item.components());
                        output.accept(stack);
                    }
                });
            });
        });

        ClientPlayNetworking.registerGlobalReceiver(SyncDataPackItemsPayload.TYPE, (payload, context) -> {
            System.out.println("3");

            context.client().execute(() -> {
                DataPackItems.dataPackItems.clear();
                DataPackItems.dataPackItems.addAll(payload.dataPackItems());
                reloadCreativeTabs(context.client());
            });
        });
    }

    private static void reloadCreativeTabs(Minecraft client) {
        if (client.level != null && client.player != null) {
            FeatureFlagSet enabledFeatures = client.player.connection.enabledFeatures();
            boolean hasPermissions = client.player.canUseGameMasterBlocks();
            HolderLookup.Provider registries = client.level.registryAccess();

            CreativeModeTabs.tryRebuildTabContents(enabledFeatures, !hasPermissions, registries);
            CreativeModeTabs.tryRebuildTabContents(enabledFeatures, hasPermissions, registries);
        }
    }
}
