package frostbyteforge.datapackextensions.command;

import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.context.ContextChain;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.arguments.NbtPathArgument;
import net.minecraft.commands.execution.ChainModifiers;
import net.minecraft.commands.execution.CustomModifierExecutor;
import net.minecraft.commands.execution.ExecutionControl;
import net.minecraft.commands.execution.tasks.BuildContexts;
import net.minecraft.commands.execution.tasks.CallFunction;
import net.minecraft.server.commands.ArgProvider;
import net.minecraft.server.commands.data.DataAccessor;
import org.jspecify.annotations.NonNull;

import java.util.List;

public record ExecuteIfDataMatchesModifier(
        boolean expected,
        ArgProvider<DataAccessor> sourceProvider1,
        ArgProvider<DataAccessor> sourceProvider2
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

        try {
            DataAccessor dataAccessor1 = sourceProvider1.access(context);
            NbtPathArgument.NbtPath path1 = NbtPathArgument.getPath(context, "path1");

            DataAccessor dataAccessor2 = sourceProvider2.access(context);
            NbtPathArgument.NbtPath path2 = NbtPathArgument.getPath(context, "path2");

            if (path1.get(dataAccessor1.getData()).equals(path2.get(dataAccessor2.getData())) != expected) {
                return;
            }

            ContextChain<CommandSourceStack> nextChain = currentStep.nextStage();
            if (nextChain == null) {
                nextChain = currentStep;
            }

            output.queueNext(new BuildContexts.Continuation<>(
                    nextChain.getTopContext().getInput(),
                    nextChain,
                    modifiers,
                    originalSource,
                    currentSources
            ));
        } catch (CommandSyntaxException e) {
            throw new RuntimeException(e);
        }
    }
}
