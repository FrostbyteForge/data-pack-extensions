package frostbyteforge.datapackextensions.mixin.experimental;

import com.mojang.serialization.Lifecycle;
import frostbyteforge.datapackextensions.config.ModConfig;
import net.minecraft.world.level.storage.PrimaryLevelData;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(PrimaryLevelData.class)
public class PrimaryLevelDataMixin {
    @Inject(
            method = "worldGenSettingsLifecycle",
            at = @At("HEAD"),
            cancellable = true
    )
    void bypassExperimentalFeaturesWarning(CallbackInfoReturnable<Lifecycle> cir) {
        if (ModConfig.bypassExperimentalFeaturesWarnings) {
            cir.setReturnValue(Lifecycle.stable());
        }
    }
}
