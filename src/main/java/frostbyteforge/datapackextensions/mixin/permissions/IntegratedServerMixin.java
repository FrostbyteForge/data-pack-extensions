package frostbyteforge.datapackextensions.mixin.permissions;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import frostbyteforge.datapackextensions.config.ModConfig;
import net.minecraft.client.server.IntegratedServer;
import net.minecraft.server.permissions.LevelBasedPermissionSet;
import net.minecraft.server.permissions.PermissionSet;
import org.spongepowered.asm.mixin.Mixin;

@Mixin(IntegratedServer.class)
public class IntegratedServerMixin {
    @WrapMethod(
            method = "getFunctionCompilationPermissions()Lnet/minecraft/server/permissions/PermissionSet;"
    )
    PermissionSet setFunctionCompilationPermissions(Operation<PermissionSet> original) {
        return switch (ModConfig.functionPermissionLevel) {
            case 1 -> LevelBasedPermissionSet.MODERATOR;
            case 3 -> LevelBasedPermissionSet.ADMIN;
            case 4 -> LevelBasedPermissionSet.OWNER;
            default -> LevelBasedPermissionSet.GAMEMASTER;
        };
    }
}
