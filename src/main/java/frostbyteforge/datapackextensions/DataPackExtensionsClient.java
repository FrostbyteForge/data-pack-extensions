package frostbyteforge.datapackextensions;

import com.mojang.blaze3d.platform.InputConstants;
import frostbyteforge.datapackextensions.item.DataPackItemGroups;
import frostbyteforge.datapackextensions.item.DataPackItems;
import frostbyteforge.datapackextensions.item.SyncDataPackItemsPayload;
import frostbyteforge.datapackextensions.run_command.RunCommandPayload;
import frostbyteforge.datapackextensions.selection_screen.DataPackSelectionScreen;
import frostbyteforge.datapackextensions.selection_screen.GlobalDataPacksScreen;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.creativetab.v1.CreativeModeTabEvents;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.ClickEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.server.permissions.Permissions;
import net.minecraft.world.flag.FeatureFlagSet;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

import java.nio.file.Files;
import java.util.*;

public class DataPackExtensionsClient implements ClientModInitializer {
    private static final KeyMapping.Category KEYMAPPING_CATEGORY = KeyMapping.Category.register(DataPackExtensions.id("data-pack-extensions"));

    public static Map<String, KeyMapping> keyMappings = new HashMap<>();

    private static boolean pendingCreativeTabsReload = false;

    @Override
    public void onInitializeClient() {
        registerKeybinds();

        registerDataPackItems();

        ClientPlayNetworking.registerGlobalReceiver(
                RunCommandPayload.TYPE,
                (payload, context) -> context.client().execute(() -> {
                    ClickEvent clickEvent = new ClickEvent.RunCommand(payload.command());

                    new Screen(Component.empty()) {
                        void run() {
                            defaultHandleGameClickEvent(new ClickEvent.RunCommand(payload.command()), Minecraft.getInstance(), null);
                        }
                    }.run();
                })
        );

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
        ClientPlayNetworking.registerGlobalReceiver(SyncDataPackItemsPayload.TYPE, (payload, context) ->
                context.client().execute(() -> {
                    DataPackItems.dataPackItems.clear();
                    DataPackItems.dataPackItems.putAll(payload.dataPackItems());

                    DataPackItemGroups.dataPackItemGroups.clear();
                    DataPackItemGroups.dataPackItemGroups.addAll(payload.dataPackItemGroups());

                    pendingCreativeTabsReload = true;
                })
        );

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            if (pendingCreativeTabsReload) {
                reloadCreativeTabs(client);
            }
        });

        BuiltInRegistries.CREATIVE_MODE_TAB.registryKeySet().forEach(creativeModeTab -> {
            CreativeModeTabEvents.modifyOutputEvent(creativeModeTab).register(output -> {
                DataPackItemGroups.dataPackItemGroups.stream().sorted(
                        Comparator.comparingInt(itemGroup -> itemGroup.weight().orElse(DataPackItemGroups.dataPackItemGroups.size()))
                ).forEach(itemGroup -> {
                    if (itemGroup.creative_categories().contains(creativeModeTab.identifier().getPath())) {
                        List<DataPackItems.DataPackItem> dataPackItems = new ArrayList<>();

                        itemGroup.items().forEach(identifier ->
                                dataPackItems.add(DataPackItems.dataPackItems.get(identifier))
                        );

                        dataPackItems.stream().sorted(Comparator.comparingInt(item -> item.weight().orElse(DataPackItems.dataPackItems.size()))
                        ).forEach(dataPackItem -> {
                            ItemStack itemStack = new ItemStack(BuiltInRegistries.ITEM.getValue(Identifier.parse(dataPackItem.base())));
                            itemStack.applyComponents(dataPackItem.components());

                            output.accept(itemStack);
                        });
                    }
                });
            });
        });
    }

    private static void reloadCreativeTabs(Minecraft client) {
        if (client.level != null && client.player != null) {
            pendingCreativeTabsReload = false;

            FeatureFlagSet enabledFeatures = client.player.connection.enabledFeatures();
            boolean hasPermissions = client.player.canUseGameMasterBlocks();
            HolderLookup.Provider registries = client.level.registryAccess();

            CreativeModeTabs.tryRebuildTabContents(enabledFeatures, !hasPermissions, registries);
            CreativeModeTabs.tryRebuildTabContents(enabledFeatures, hasPermissions, registries);
        }
    }
}
