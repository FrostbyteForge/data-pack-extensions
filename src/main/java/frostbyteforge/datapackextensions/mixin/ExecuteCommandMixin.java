package frostbyteforge.datapackextensions.mixin;

import com.mojang.brigadier.builder.ArgumentBuilder;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.tree.CommandNode;
import frostbyteforge.datapackextensions.DataPackExtensions;
import frostbyteforge.datapackextensions.config.ModConfig;
import frostbyteforge.datapackextensions.command.ExecuteIfFunctionWithDataModifier;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.CompoundTagArgument;
import net.minecraft.commands.arguments.NbtPathArgument;
import net.minecraft.commands.arguments.item.FunctionArgument;
import net.minecraft.server.commands.ExecuteCommand;
import net.minecraft.server.commands.FunctionCommand;
import net.minecraft.server.commands.data.DataCommands;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(ExecuteCommand.class)
public class ExecuteCommandMixin {
    @Inject(
            method = "addConditionals",
            at = @At("RETURN")
    )
    private static void reformatFunction(
            CommandNode<CommandSourceStack> execute,
            LiteralArgumentBuilder<CommandSourceStack> parent,
            boolean expected,
            CallbackInfoReturnable<ArgumentBuilder<CommandSourceStack, ?>> cir
    ) {
        if (DataPackExtensions.executeWithArgs) {
            LiteralArgumentBuilder<CommandSourceStack> withLiteral = Commands.literal("with");

            DataCommands.SOURCE_PROVIDERS.forEach(provider -> {
                provider.wrap(
                        withLiteral,
                        builder -> builder
                                .then(
                                        Commands.argument("path", NbtPathArgument.nbtPath())
                                                .fork(execute, new ExecuteIfFunctionWithDataModifier(expected, provider))
                                )
                );
            });

            parent.then(
                    Commands.literal("function")
                            .then(
                                    Commands.literal("with_arguments")
                                            .then(
                                                    Commands.argument("name", FunctionArgument.functions())
                                                            .suggests(FunctionCommand.SUGGEST_FUNCTION)
                                                            .then(
                                                                    Commands.argument("arguments", CompoundTagArgument.compoundTag())
                                                                            .fork(execute, new ExecuteIfFunctionWithDataModifier(expected, null))
                                                            )
                                                            .then(withLiteral)
                                            )
                            )
            );
        }
    }
}
