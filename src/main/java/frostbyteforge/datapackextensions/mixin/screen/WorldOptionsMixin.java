package frostbyteforge.datapackextensions.mixin.screen;

import com.llamalad7.mixinextras.sugar.Local;
import frostbyteforge.datapackextensions.selection_screen.DataPackSelectionScreen;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.layouts.GridLayout;
import net.minecraft.client.gui.layouts.LinearLayout;
import net.minecraft.client.gui.screens.WorldOptionsScreen;
import net.minecraft.client.server.IntegratedServer;
import net.minecraft.network.chat.Component;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(WorldOptionsScreen.class)
public class WorldOptionsMixin {
    @Inject(
            method = "generalOptions",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/world/level/storage/WorldData;getGameType()Lnet/minecraft/world/level/GameType;"
            )
    )
    void injectDataPacksButton(LinearLayout content, IntegratedServer singleplayerServer, CallbackInfo ci, @Local(name = "rowHelper") GridLayout.RowHelper rowHelper) {
        rowHelper.addChild(
                Button.builder(
                        Component.literal("Data Packs..."),
                        button -> Minecraft.getInstance().setScreenAndShow(new DataPackSelectionScreen(singleplayerServer, Minecraft.getInstance().gui.screen()))
                ).width(308).build(),
                2
        );
    }
}
