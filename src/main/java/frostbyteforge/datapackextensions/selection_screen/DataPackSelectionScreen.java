package frostbyteforge.datapackextensions.selection_screen;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.packs.PackSelectionScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.packs.repository.PackRepository;
import net.minecraft.world.level.storage.LevelResource;

import java.util.function.Consumer;

public class DataPackSelectionScreen extends PackSelectionScreen {
    public DataPackSelectionScreen(MinecraftServer server, Screen parent) {
        super(
                server.getPackRepository(),
                new Consumer<PackRepository>() {
                    @Override
                    public void accept(PackRepository packRepository) {
                        Minecraft.getInstance().setScreenAndShow(parent);

                        server.reloadResources(server.getPackRepository().getSelectedIds());
                    }
                },
                server.getWorldPath(LevelResource.DATAPACK_DIR),
                Component.literal("Select Data Packs")
        );
    }
}
