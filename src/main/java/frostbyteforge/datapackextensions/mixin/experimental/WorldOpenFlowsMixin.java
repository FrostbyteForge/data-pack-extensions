package frostbyteforge.datapackextensions.mixin.experimental;

import frostbyteforge.datapackextensions.config.ModConfig;
import net.minecraft.client.gui.screens.worldselection.WorldOpenFlows;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

@Mixin(WorldOpenFlows.class)
public class WorldOpenFlowsMixin {
    @ModifyVariable(
            method = "confirmWorldCreation",
            at = @At("HEAD"),
            argsOnly = true,
            name = "skipWarning"
    )
    private static boolean bypassExperimentalFeaturesWarning(boolean skipWarning) {
        return ModConfig.bypassExperimentalFeaturesWarnings;
    }
}
