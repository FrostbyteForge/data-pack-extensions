package frostbyteforge.datapackextensions;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.reflect.TypeToken;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.packs.PackSelectionScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.server.packs.PackType;
import net.minecraft.server.packs.repository.FolderRepositorySource;
import net.minecraft.server.packs.repository.PackRepository;
import net.minecraft.server.packs.repository.PackSource;

import java.io.*;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.function.Consumer;

public class GlobalDataPacksScreen extends PackSelectionScreen {
    public static final Path ENABLED_PACKS_PATH = DataPackExtensions.GLOBAL_DATA_PACKS_DIRECTORY.resolve("enabled_packs.json");
    public static final PackSource GLOBAL_PACK_SOURCE = PackSource.create(component -> Component.literal("(global)"), false);

    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();

    public static FolderRepositorySource repositorySource = new FolderRepositorySource(
            DataPackExtensions.GLOBAL_DATA_PACKS_DIRECTORY,
            PackType.SERVER_DATA,
            GLOBAL_PACK_SOURCE,
            Minecraft.getInstance().directoryValidator()
    );

    public static PackRepository packRepository = new PackRepository(repositorySource);

    public GlobalDataPacksScreen(Screen parent) {packRepository.reload();
        packRepository.setSelected(getEnabledPacks());

        super(
                packRepository,
                new Consumer<PackRepository>() {
                    @Override
                    public void accept(PackRepository packRepository) {
                        try (FileWriter fileWriter = new FileWriter(ENABLED_PACKS_PATH.toFile())) {
                            if (!Files.exists(ENABLED_PACKS_PATH)) {
                                Files.createFile(ENABLED_PACKS_PATH);
                            }

                            GSON.toJson(packRepository.getSelectedIds(), fileWriter);
                        } catch (IOException e) {
                            throw new RuntimeException(e);
                        }

                        DataPackExtensions.server.reloadResources(DataPackExtensions.server.getPackRepository().getSelectedIds());

                        Minecraft.getInstance().setScreenAndShow(parent);
                    }
                },
                DataPackExtensions.GLOBAL_DATA_PACKS_DIRECTORY,
                Component.literal("Select Data Packs")
        );
    }

    public static List<String> getEnabledPacks() {
        try (Reader reader = Files.newBufferedReader(ENABLED_PACKS_PATH)) {
            return GSON.fromJson(reader, TypeToken.get(List.class).getType());
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }
}
