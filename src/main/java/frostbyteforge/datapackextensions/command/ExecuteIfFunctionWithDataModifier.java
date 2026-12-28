package frostbyteforge.datapackextensions.command;

import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.context.ContextChain;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import me.shedaniel.cloth.clothconfig.shadowed.blue.endless.jankson.annotation.Nullable;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.arguments.CompoundTagArgument;
import net.minecraft.commands.arguments.NbtPathArgument;
import net.minecraft.commands.arguments.item.FunctionArgument;
import net.minecraft.commands.execution.ChainModifiers;
import net.minecraft.commands.execution.CustomModifierExecutor;
import net.minecraft.commands.execution.ExecutionControl;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.server.commands.ArgProvider;
import net.minecraft.server.commands.ExecuteCommand;
import net.minecraft.server.commands.FunctionCommand;
import net.minecraft.server.commands.data.DataAccessor;
import org.jspecify.annotations.NonNull;

import java.util.List;

public record ExecuteIfFunctionWithDataModifier(
        boolean expected,
        @Nullable ArgProvider<DataAccessor> sourceProvider
) implements CustomModifierExecutor.ModifierAdapter<CommandSourceStack> {
    @Override
    public void apply(
            @NonNull CommandSourceStack originalSource,
            @NonNull List<CommandSourceStack> currentSources,
            @NonNull ContextChain<CommandSourceStack> currentStep,
            @NonNull ChainModifiers modifiers,
            @NonNull ExecutionControl<CommandSourceStack> output
    ) {
        CommandContext<CommandSourceStack> context = currentStep.getTopContext().copyFor(originalSource);

        CompoundTag parameters = null;

        if (sourceProvider == null) {
            parameters = CompoundTagArgument.getCompoundTag(context, "arguments");
        } else {
            try {
                DataAccessor dataAccessor = sourceProvider.access(context);
                NbtPathArgument.NbtPath path = NbtPathArgument.getPath(context, "path");

                List<Tag> tags = path.get(dataAccessor.getData());

                if (tags.getFirst() instanceof CompoundTag compoundTag) {
                    parameters = compoundTag;
                }
            } catch (CommandSyntaxException e) {
                throw new RuntimeException(e);
            }
        }

        ExecuteCommand.scheduleFunctionConditionsAndTest(
                originalSource,
                currentSources,
                FunctionCommand::modifySenderForExecution,
                this.expected ? value -> value != 0 : value -> value == 0,
                currentStep,
                parameters,
                output,
                c -> FunctionArgument.getFunctions(c, "name"),
                modifiers
        );
    }
}
