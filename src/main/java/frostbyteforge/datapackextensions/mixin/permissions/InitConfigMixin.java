package frostbyteforge.datapackextensions.mixin.permissions;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import frostbyteforge.datapackextensions.config.ModConfig;
import net.minecraft.server.WorldLoader;
import net.minecraft.server.permissions.LevelBasedPermissionSet;
import net.minecraft.server.permissions.PermissionSet;
import org.spongepowered.asm.mixin.Mixin;

@Mixin(WorldLoader.InitConfig.class)
public class InitConfigMixin {
    @WrapMethod(
            method = "functionCompilationPermissions"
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
