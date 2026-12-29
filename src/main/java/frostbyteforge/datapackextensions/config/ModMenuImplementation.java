package frostbyteforge.datapackextensions.config;

import com.terraformersmc.modmenu.api.ConfigScreenFactory;
import com.terraformersmc.modmenu.api.ModMenuApi;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.toasts.SystemToast;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.TextColor;
import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;

public class ModMenuImplementation implements ModMenuApi {
    private static final SystemToast.SystemToastId MISSING_CLOTH_CONFIG = new SystemToast.SystemToastId();

    @Override
    public @NonNull ConfigScreenFactory<?> getModConfigScreenFactory() {
        return new ConfigScreenFactory<Screen>() {
            @Override
            public @Nullable Screen create(@NonNull Screen parent) {
                if (FabricLoader.getInstance().isModLoaded("cloth-config")) {
                    return new ConfigScreen().createConfigScreen(parent);
                }

                SystemToast.add(
                        Minecraft.getInstance().gui.toastManager(),
                        MISSING_CLOTH_CONFIG,
                        Component.literal("Missing Cloth Config API!").withColor(TextColor.RED),
                        Component.literal("Install Cloth Config API to access mod settings, or edit the config file directly.")
                );

                return null;
            }
        };
    }
}
