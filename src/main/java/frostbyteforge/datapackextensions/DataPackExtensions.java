package frostbyteforge.datapackextensions;

import frostbyteforge.datapackextensions.break_block.BreakBlockAdvancementCriteria;
import frostbyteforge.datapackextensions.break_block.BreakBlockEnchantmentCriteria;
import frostbyteforge.datapackextensions.config.ModConfig;
import frostbyteforge.datapackextensions.command.GuiCommand;
import frostbyteforge.datapackextensions.item.DataPackItemGroups;
import frostbyteforge.datapackextensions.item.DataPackItems;
import frostbyteforge.datapackextensions.item.SyncDataPackItemsPayload;
import frostbyteforge.datapackextensions.run_command.RunCommandPayload;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.fabricmc.fabric.api.resource.v1.ResourceLoader;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.resources.Identifier;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.packs.PackType;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;

public class DataPackExtensions implements ModInitializer {
    public static final String MOD_ID = "data-pack-extensions";
    public static final Path GLOBAL_DATA_PACKS_DIRECTORY = FabricLoader.getInstance().getGameDir().resolve("datapacks");
    public static boolean executeWithArgs;
    public static boolean executeDataMatches;
    public static MinecraftServer server;

    @Override
    public void onInitialize() {
        ModConfig.loadModConfig();
        executeWithArgs = ModConfig.executeWithArguments;
        executeDataMatches = ModConfig.executeDataMatches;

        BreakBlockEnchantmentCriteria.init();
        BreakBlockAdvancementCriteria.init();

        if (ModConfig.guiCommandEnabled) {
            GuiCommand.registerGuiCommand();
        }

        PayloadTypeRegistry.clientboundPlay().register(
                SyncDataPackItemsPayload.TYPE,
                SyncDataPackItemsPayload.CODEC
        );

        PayloadTypeRegistry.clientboundPlay().register(
                RunCommandPayload.TYPE,
                RunCommandPayload.CODEC
        );

        ServerLifecycleEvents.SERVER_STARTED.register(minecraftServer -> server = minecraftServer);
        ServerLifecycleEvents.SERVER_STOPPING.register(minecraftServer -> server = null);
        ServerLifecycleEvents.SYNC_DATA_PACK_CONTENTS.register((player, joined) ->
            ServerPlayNetworking.send(player, new SyncDataPackItemsPayload(Map.copyOf(DataPackItems.dataPackItems), List.copyOf(DataPackItemGroups.dataPackItemGroups)))
        );

        ResourceLoader.get(PackType.SERVER_DATA).registerReloadListener(
                id("data_pack_items"),
                new DataPackItems()
        );

        ResourceLoader.get(PackType.SERVER_DATA).registerReloadListener(
                id("data_pack_item_groups"),
                new DataPackItemGroups()
        );


        try {
            Files.createDirectories(GLOBAL_DATA_PACKS_DIRECTORY);
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    public static Identifier id(String path) {
        return Identifier.fromNamespaceAndPath(MOD_ID, path);
    }
}
