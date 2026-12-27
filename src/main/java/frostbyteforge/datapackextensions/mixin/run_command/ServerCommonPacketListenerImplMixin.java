package frostbyteforge.datapackextensions.mixin.run_command;

import com.mojang.authlib.GameProfile;
import frostbyteforge.datapackextensions.config.ModConfig;
import frostbyteforge.datapackextensions.run_command.RunCommandPayload;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.Connection;
import net.minecraft.network.chat.ClickEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.Style;
import net.minecraft.network.protocol.common.ClientboundCustomPayloadPacket;
import net.minecraft.network.protocol.common.ServerboundCustomClickActionPacket;
import net.minecraft.resources.Identifier;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.network.ServerCommonPacketListenerImpl;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ServerCommonPacketListenerImpl.class)
public abstract class ServerCommonPacketListenerImplMixin {
    @Shadow
    protected abstract GameProfile playerProfile();

    @Shadow
    @Final
    protected Connection connection;

    @Shadow
    public abstract GameProfile getOwner();

    @Shadow
    @Final
    protected MinecraftServer server;

    @Inject(
            method = "handleCustomClickAction",
            at = @At("HEAD"),
            cancellable = true
    )
    void runCommand(ServerboundCustomClickActionPacket packet, CallbackInfo ci) {
        if (packet.id().equals(Identifier.parse("datapackextensions:run_command"))) {
            ci.cancel();

            packet.payload().ifPresent(tag -> {
                if (tag instanceof CompoundTag compound && compound.contains("command")) {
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
                        command = command.replace("$(" + key + ")", input.asString().orElse(""));
                    }

                    final String finalCommand = command;

                    server.execute(() -> {
                        ServerPlayer player = server.getPlayerList().getPlayer(playerProfile().id());

                        if (ModConfig.clickEventBypassMode == ModConfig.clickEventBypass.NONE) {
                            assert player != null;
                            player.connection.send(new ClientboundCustomPayloadPacket(new RunCommandPayload(finalCommand)));

                            return;
                        }

                        CommandSourceStack elevatedPermissions = server.createCommandSourceStack();
                        assert elevatedPermissions != null;
                        assert player != null;
                        elevatedPermissions = elevatedPermissions
                                .withEntity(player)
                                .withLevel((ServerLevel) player.level())
                                .withPosition(player.position())
                                .withRotation(player.getRotationVector())
                                .withSuppressedOutput();

                        if (ModConfig.clickEventBypassMode == ModConfig.clickEventBypass.FULL) {
                            elevatedPermissions = elevatedPermissions.withPermission(server.getFunctionCompilationPermissions());
                        } else {
                            elevatedPermissions = elevatedPermissions.withPermission(player.permissions());
                        }

                        server.getCommands().performPrefixedCommand(elevatedPermissions, finalCommand);
                    });
                }
            });
        }
    }
}
