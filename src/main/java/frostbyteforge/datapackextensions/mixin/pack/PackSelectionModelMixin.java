package frostbyteforge.datapackextensions.mixin.pack;

import frostbyteforge.datapackextensions.selection_screen.GlobalDataPacksScreen;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.packs.PackSelectionModel;
import net.minecraft.server.packs.repository.Pack;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.List;

@Mixin(PackSelectionModel.class)
public class PackSelectionModelMixin {
    @Shadow
    @Final
    private List<Pack> selected;

    @Shadow
    @Final
    private List<Pack> unselected;

    @Inject(
            method = "findNewPacks",
            at = @At("TAIL")
    )
    void hideGlobalPacks(CallbackInfo ci) {
        if (!(Minecraft.getInstance().gui.screen() instanceof GlobalDataPacksScreen)) {
            selected.removeIf(pack -> pack.getPackSource().equals(GlobalDataPacksScreen.GLOBAL_PACK_SOURCE));
            unselected.removeIf(pack -> pack.getPackSource().equals(GlobalDataPacksScreen.GLOBAL_PACK_SOURCE));
        }
    }
}
