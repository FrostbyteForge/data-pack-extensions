package frostbyteforge.datapackextensions;

import com.mojang.blaze3d.platform.InputConstants;
import frostbyteforge.datapackextensions.break_block.BreakBlockAdvancementCriteria;
import frostbyteforge.datapackextensions.break_block.BreakBlockEnchantmentCriteria;
import frostbyteforge.datapackextensions.config.ModConfig;
import frostbyteforge.datapackextensions.item.DataPackItems;
import frostbyteforge.datapackextensions.selection_screen.DataPackSelectionScreen;
import frostbyteforge.datapackextensions.selection_screen.GlobalDataPacksScreen;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.resource.v1.ResourceLoader;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.Identifier;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.packs.PackType;
import net.minecraft.server.permissions.Permissions;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.Map;

public class DataPackExtensions implements ModInitializer {
    public static final String MOD_ID = "data-pack-extensions";

    public static final Path GLOBAL_DATA_PACKS_DIRECTORY = FabricLoader.getInstance().getGameDir().resolve("datapacks");

    private static final KeyMapping.Category KEYMAPPING_CATEGORY = KeyMapping.Category.register(id("data-pack-extensions"));

    public static MinecraftServer server;

    public static Map<String, KeyMapping> keyMappings = new HashMap<>();

    @Override
    public void onInitialize() {
        ModConfig.loadModConfig();

        BreakBlockEnchantmentCriteria.init();
        BreakBlockAdvancementCriteria.init();

        registerKeybinds();

        ServerLifecycleEvents.SERVER_STARTED.register(minecraftServer -> server = minecraftServer);
        ServerLifecycleEvents.SERVER_STOPPING.register(minecraftServer -> server = null);

        ResourceLoader.get(PackType.SERVER_DATA).registerReloadListener(
                id("data_pack_items"),
                new DataPackItems()
        );

        ServerLifecycleEvents.SYNC_DATA_PACK_CONTENTS.register((player, joined) -> DataPackItems.reloadCreativeTabs());

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            if (keyMappings.get("OpenDataPacks").consumeClick() && server != null) {
                Minecraft.getInstance().setScreenAndShow(new DataPackSelectionScreen(server, null));
            }

            if (keyMappings.get("ReloadDataPacks").consumeClick() && server != null) {
                assert client.player != null;
                if (client.player.permissions().hasPermission(Permissions.COMMANDS_GAMEMASTER)) {
                    client.player.connection.sendCommand("reload");
                }
            }
        });

        try {
            Files.createDirectories(GLOBAL_DATA_PACKS_DIRECTORY);

            if (!Files.exists(GlobalDataPacksScreen.ENABLED_PACKS_PATH)) {
                GlobalDataPacksScreen.setEnabledPacks();
            }
        } catch (IOException e) {
            throw new RuntimeException(e);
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

    public static Identifier id(String path) {
        return Identifier.fromNamespaceAndPath(MOD_ID, path);
    }
}
