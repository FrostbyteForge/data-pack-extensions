package frostbyteforge.datapackextensions.command;

import com.mojang.brigadier.Command;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import frostbyteforge.datapackextensions.config.ModConfig;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.fabricmc.fabric.api.permission.v1.PermissionPredicates;
import net.minecraft.ChatFormatting;
import net.minecraft.commands.CommandPermissionLevels;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.commands.arguments.coordinates.BlockPosArgument;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.TextColor;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.level.block.entity.BlockEntity;

import java.util.Collections;
import java.util.Set;
import java.util.WeakHashMap;

public class GuiCommand {
    public static Set<AbstractContainerMenu> openedMenus = Collections.newSetFromMap(new WeakHashMap<>());

    public static void registerGuiCommand() {
        CommandRegistrationCallback.EVENT.register((dispatcher, buildContext, selection) ->
            dispatcher.register(
                    Commands.literal("gui")
                            .requires(Commands.hasPermission(CommandPermissionLevels.LEVEL_GAMEMASTERS))
                            .then(
                                    Commands.argument("targets", EntityArgument.players())
                                            .then(
                                                    Commands.literal("open")
                                                            .then(
                                                                    Commands.literal("block")
                                                                            .then(
                                                                                    Commands.argument("block", BlockPosArgument.blockPos())
                                                                                            .executes(context -> {
                                                                                                EntityArgument.getPlayers(context, "targets").forEach(serverPlayer -> {
                                                                                                    BlockEntity blockEntity = serverPlayer.level().getBlockEntity(BlockPosArgument.getBlockPos(context, "block"));

                                                                                                    if (!(blockEntity instanceof MenuProvider)) {
                                                                                                        context.getSource().sendFailure(Component.literal("Target block is not a valid menu provider!")
                                                                                                                .withColor(TextColor.RED)
                                                                                                        );

                                                                                                        return;
                                                                                                    }

                                                                                                    serverPlayer.openMenu((MenuProvider) blockEntity);
                                                                                                    openedMenus.add(serverPlayer.containerMenu);
                                                                                                });

                                                                                                return Command.SINGLE_SUCCESS;
                                                                                            })
                                                                            )
                                                            )
                                                            .then(
                                                                    Commands.literal("entity")
                                                                            .then(
                                                                                    Commands.argument("entity", EntityArgument.entity())
                                                                                            .executes(context -> {
                                                                                                EntityArgument.getPlayers(context, "targets").forEach(serverPlayer -> {
                                                                                                    Entity entity = null;
                                                                                                    try {
                                                                                                        entity = EntityArgument.getEntity(context, "entity");
                                                                                                    } catch (CommandSyntaxException e) {
                                                                                                        context.getSource().sendFailure(Component.literal("Entity not found")
                                                                                                                .withColor(TextColor.RED)
                                                                                                        );

                                                                                                        return;
                                                                                                    }

                                                                                                    if (!(entity instanceof MenuProvider)) {
                                                                                                        context.getSource().sendFailure(Component.literal("Target entity is not a valid menu provider!")
                                                                                                                .withColor(TextColor.RED)
                                                                                                        );

                                                                                                        return;
                                                                                                    }

                                                                                                    serverPlayer.openMenu((MenuProvider) entity);
                                                                                                    openedMenus.add(serverPlayer.containerMenu);
                                                                                                });

                                                                                                return Command.SINGLE_SUCCESS;
                                                                                            })
                                                                            )
                                                            )
                                            )
                                            .then(
                                                    Commands.literal("close")
                                                            .executes(context -> {
                                                                EntityArgument.getPlayers(context, "targets").forEach(serverPlayer -> {
                                                                    if (serverPlayer.hasContainerOpen()) {
                                                                        serverPlayer.closeContainer();
                                                                    }
                                                                });

                                                                return Command.SINGLE_SUCCESS;
                                                            })
                                            )
                            )
            )
        );
    }
}
