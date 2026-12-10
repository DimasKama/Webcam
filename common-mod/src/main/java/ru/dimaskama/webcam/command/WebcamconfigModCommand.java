package ru.dimaskama.webcam.command;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.LiteralMessage;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.exceptions.DynamicCommandExceptionType;
import com.mojang.brigadier.suggestion.SuggestionProvider;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.arguments.StringArgument;
import net.minecraft.commands.suggestions.SuggestionProviders;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import ru.dimaskama.webcam.WebcamMod;

import static net.minecraft.commands.Commands.argument;
import static net.minecraft.commands.Commands.literal;

public class WebcamconfigModCommand {

    private static final DynamicCommandExceptionType EXCEPTION = new DynamicCommandExceptionType(o -> new LiteralMessage(o.toString()));
    // Since 26.4 suggestion providers must be vanilla CustomSuggestion. Source here is SuggestionContext, not CommandSourceStack
    private static final SuggestionProvider<CommandSourceStack> SUGGEST_FIELDS = SuggestionProviders.serverOnly((server, context, builder) -> {
        if (context.getSource().entity() instanceof ServerPlayer player
                && !WebcamMod.getService().checkWebcamconfigCommandPermission(player.createCommandSourceStack())) {
            return builder.buildFuture();
        }
        WebcamconfigCommand.suggestFields(builder.getRemaining()).forEach(builder::suggest);
        return builder.buildFuture();
    });

    public static void register(CommandDispatcher<CommandSourceStack> dispatcher) {
        // Since 26.4 requirements, argument types and suggestion providers must be of specific vanilla (or loader) types
        dispatcher.register(literal(WebcamconfigCommand.COMMAND_NAME)
                .requires(WebcamMod.getService().getWebcamconfigCommandRequirement())
                .then(argument("field", StringArgument.word())
                        .suggests(SUGGEST_FIELDS)
                        .executes(context -> {
                            checkPermission(context.getSource());
                            try {
                                String msg = WebcamconfigCommand.getField(StringArgument.getString(context, "field"));
                                context.getSource().sendSystemMessage(Component.literal(msg));
                            } catch (IllegalArgumentException e) {
                                throw EXCEPTION.create(e.getLocalizedMessage());
                            }
                            return 0;
                        })
                        .then(argument("new_value", StringArgument.word())
                                .executes(context -> {
                                    checkPermission(context.getSource());
                                    try {
                                        String msg = WebcamconfigCommand.setField(StringArgument.getString(context, "field"), StringArgument.getString(context, "new_value"));
                                        context.getSource().sendSystemMessage(Component.literal(msg));
                                    } catch (IllegalArgumentException e) {
                                        throw EXCEPTION.create(e.getLocalizedMessage());
                                    }
                                    return 1;
                                }))));
    }

    private static void checkPermission(CommandSourceStack source) throws CommandSyntaxException {
        if (!WebcamMod.getService().checkWebcamconfigCommandPermission(source)) {
            // Same error as for a command, that is not available to the source
            throw CommandSyntaxException.BUILT_IN_EXCEPTIONS.dispatcherUnknownCommand().create();
        }
    }

}
