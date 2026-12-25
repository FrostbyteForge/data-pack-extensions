package frostbyteforge.datapackextensions.mixin.screen;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import frostbyteforge.datapackextensions.selection_screen.GlobalDataPacksScreen;
import net.minecraft.client.Options;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.options.AccessibilityOptionsScreen;
import net.minecraft.client.gui.screens.options.OptionsScreen;
import net.minecraft.network.chat.Component;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;

import java.util.function.Supplier;

@Mixin(OptionsScreen.class)
public abstract class OptionsScreenMixin {
    @Shadow
    protected abstract Button openScreenButton(Component message, Supplier<Screen> screenToScreen);

    @Shadow
    @Final
    private Options options;

    @WrapMethod(
            method = "openScreenButton"
    )
    Button openButton(Component message, Supplier<Screen> screenToScreen, Operation<Button> original) {
        if (message.equals(Component.translatable("options.accessibility"))) {
            return original.call(
                    Component.literal("Data Packs..."),
                    (Supplier<Screen>) () -> new GlobalDataPacksScreen((OptionsScreen) (Object) this)
            );
        } else if (message.equals(Component.translatable("options.credits_and_attribution"))) {
            return original.call(
                    Component.translatable("options.accessibility"),
                    (Supplier<Screen>) () -> new AccessibilityOptionsScreen((OptionsScreen) (Object) this, options)
            );
        }

        return original.call(message, screenToScreen);
    }
}
