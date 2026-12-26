package frostbyteforge.datapackextensions.mixin.run_command;

import frostbyteforge.datapackextensions.DataPackExtensions;
import frostbyteforge.datapackextensions.config.ModConfig;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.ClickEvent;
import org.jspecify.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Screen.class)
public class ScreenMixin {
    @Shadow
    protected static void defaultHandleGameClickEvent(ClickEvent event, Minecraft minecraft, @Nullable Screen activeScreen) {
        throw new UnsupportedOperationException("Implemented via mixin");
    }

    @Inject(
            method = "defaultHandleGameClickEvent",
            at = @At("HEAD"),
            cancellable = true
    )
    private static void onHandleClickEvent(ClickEvent event, Minecraft minecraft, Screen activeScreen, CallbackInfo ci) {
        if (event instanceof ClickEvent.Custom(
                net.minecraft.resources.Identifier id, java.util.Optional<Tag> payload
        ) && id.equals(DataPackExtensions.id("run_command"))) {
            payload.ifPresent(tag -> {
                if (!(tag instanceof CompoundTag compound)) {
                    return;
                }

                String command = compound.getString("command").orElse("");
                if (command.isEmpty()) {
                    return;
                }

                for (String key : compound.keySet()) {
                    if (key.equals("command")) {
                        continue;
                    }

                    Tag input = compound.get(key);
                    assert input != null;
                    command = command.replace("$(" + key + ")", input.toString());
                }

                ci.cancel();
                defaultHandleGameClickEvent(new ClickEvent.RunCommand(command), minecraft, activeScreen);
            });
        }
    }
}
