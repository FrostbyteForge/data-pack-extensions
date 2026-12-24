package frostbyteforge.datapackextensions;

import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.fabricmc.fabric.api.client.screen.v1.ScreenEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.inventory.CreativeModeInventoryScreen;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.resources.Identifier;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.permissions.Permissions;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class DataPackExtensions implements ModInitializer {
    public static final String MOD_ID = "data-pack-extensions";

    private static final KeyMapping.Category KEYMAPPING_CATEGORY = KeyMapping.Category.register(id("data-pack-extensions"));

    public static MinecraftServer server;

    public static Map<String, KeyMapping> keyMapping = new HashMap<>();

    @Override
    public void onInitialize() {
        registerKeybinds();

        ServerLifecycleEvents.SERVER_STARTED.register(minecraftServer -> server = minecraftServer);
        ServerLifecycleEvents.SERVER_STOPPING.register(minecraftServer -> server = null);

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (keyMapping.get("OpenDataPacks").consumeClick() && server != null) {
                Minecraft.getInstance().setScreenAndShow(new DataPackSelectionScreen(server, null));
            }

            while (keyMapping.get("ReloadDataPacks").consumeClick() && server != null) {
                assert client.player != null;
                if (client.player.permissions().hasPermission(Permissions.COMMANDS_GAMEMASTER)) {
                    client.player.connection.sendCommand("reload");
                }
            }
        });
    }

    private static void registerKeybinds() {
        keyMapping.put(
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

        keyMapping.put(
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
