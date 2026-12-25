package frostbyteforge.datapackextensions.mixin.pack;

import frostbyteforge.datapackextensions.selection_screen.GlobalDataPacksScreen;
import net.minecraft.server.packs.PackResources;
import net.minecraft.server.packs.PackType;
import net.minecraft.server.packs.repository.Pack;
import net.minecraft.server.packs.resources.MultiPackResourceManager;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

import java.util.ArrayList;
import java.util.List;

@Mixin(MultiPackResourceManager.class)
public abstract class MultiPackResourceManagerMixin {
    @ModifyVariable(
            method = "<init>",
            at = @At("HEAD"),
            argsOnly = true,
            name = "packs"
    )
    private static List<PackResources> injectGlobalDataPacks(List<PackResources> packs, PackType type) {
        List<PackResources> selectedPacks = new ArrayList<>(packs);

        GlobalDataPacksScreen.packRepository.reload();

        GlobalDataPacksScreen.getEnabledPacks().forEach(s -> {
            Pack pack = GlobalDataPacksScreen.packRepository.getPack(s);

            if (pack != null) {
                pack.open().forEach(selectedPacks::add);
            }
        });

        return selectedPacks;
    }
}
