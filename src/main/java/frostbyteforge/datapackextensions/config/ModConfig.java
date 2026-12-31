package frostbyteforge.datapackextensions.config;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.reflect.TypeToken;
import frostbyteforge.datapackextensions.DataPackExtensions;
import net.fabricmc.loader.api.FabricLoader;

import java.io.IOException;
import java.io.Reader;
import java.lang.reflect.Modifier;
import java.nio.file.Files;
import java.nio.file.Path;

public class ModConfig {
    private static transient final Gson GSON = new GsonBuilder().setPrettyPrinting().excludeFieldsWithModifiers(Modifier.TRANSIENT).create();
    private static transient final Path CONFIG_PATH = FabricLoader.getInstance().getConfigDir().resolve(DataPackExtensions.MOD_ID + ".json");

    public static boolean canModifyPlayerData = true;
    public static boolean recipeInputsUseComponents = true;
    public static boolean breakBlockEnchantment = true;
    public static boolean breakBlockAdvancement = true;
    public static boolean bypassExperimentalFeaturesWarnings = true;
    public static clickEventBypass clickEventBypassMode = clickEventBypass.SKIP_WARNING;
    public static boolean customItemsEnabled = true;
    public static boolean guiCommandEnabled = true;
    public static boolean executeWithArguments = true;
    public static boolean executeDataMatches = true;
    public static int functionPermissionLevel = 2;

    public enum clickEventBypass {
        NONE,
        SKIP_WARNING,
        FULL
    }

    public static void loadModConfig() {
        if (Files.exists(CONFIG_PATH)) {
            try {
                GSON.fromJson(Files.readString(CONFIG_PATH), ModConfig.class);
            } catch (IOException e) {
                throw new RuntimeException(e);
            }
        }

        saveModConfig();
    }

    public static void saveModConfig() {
        try {
            Files.writeString(CONFIG_PATH, GSON.toJson(new ModConfig()));
        } catch (IOException e) {
            throw new RuntimeException(e);
        }

        if (DataPackExtensions.server != null) {
            DataPackExtensions.server.reloadResources(DataPackExtensions.server.getPackRepository().getSelectedIds());
        }
    }
}
