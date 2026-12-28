package frostbyteforge.datapackextensions.mixin;

import frostbyteforge.datapackextensions.command.GuiCommand;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ServerPlayer.class)
public class ServerPlayerMixin {
    @Redirect(
            method = {"tick", "doTick"},
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/world/inventory/AbstractContainerMenu;stillValid(Lnet/minecraft/world/entity/player/Player;)Z"
            )
    )
    private boolean bypassDistance(AbstractContainerMenu instance, Player player) {
        if (GuiCommand.openedMenus.contains(instance)) {
            return true;
        }

        return instance.stillValid(player);
    }
}
