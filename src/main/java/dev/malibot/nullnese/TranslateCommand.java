package dev.malibot.nullnese;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.arguments.StringArgumentType;
import net.fabricmc.fabric.api.client.command.v2.FabricClientCommandSource;
import net.minecraft.ChatFormatting;
import net.minecraft.commands.CommandBuildContext;
import net.minecraft.network.chat.Component;

import static net.fabricmc.fabric.api.client.command.v2.ClientCommandManager.argument;
import static net.fabricmc.fabric.api.client.command.v2.ClientCommandManager.literal;

final class TranslateCommand {
    private TranslateCommand() {
    }

    static void register(CommandDispatcher<FabricClientCommandSource> dispatcher,
                         CommandBuildContext registryAccess) {
        dispatcher.register(literal("translate")
                .executes(context -> showHelp(context.getSource()))
                .then(argument("username", StringArgumentType.word())
                        .executes(context -> translate(context.getSource(),
                                StringArgumentType.getString(context, "username"), 1))
                        .then(argument("number", IntegerArgumentType.integer(1, PlayerMessageHistory.MAX_MESSAGES_PER_PLAYER))
                                .executes(context -> translate(context.getSource(),
                                        StringArgumentType.getString(context, "username"),
                                        IntegerArgumentType.getInteger(context, "number")))))
                .then(literal("on").executes(context -> setAutoTranslate(context.getSource(), true)))
                .then(literal("off").executes(context -> setAutoTranslate(context.getSource(), false)))
                .then(literal("status").executes(context -> showStatus(context.getSource())))
                .then(literal("clear").executes(context -> clearHistory(context.getSource())))
                .then(literal("reset").executes(context -> resetSettings(context.getSource())))
                .then(literal("help").executes(context -> showHelp(context.getSource()))));
    }

    private static int translate(FabricClientCommandSource source, String username, int index) {
        var storedMessage = NullneseTranslatorClient.HISTORY.get(username, index);
        if (storedMessage.isEmpty()) {
            source.sendError(Component.literal("No message #" + index + " from " + username
                    + " is stored. Only the latest 100 messages per player are kept."));
            return 0;
        }

        var message = storedMessage.get();
        source.sendFeedback(Component.literal(message.username() + " [#" + message.index() + "]: ")
                .withStyle(ChatFormatting.GRAY)
                .append(Component.literal(CaesarCipher.toEnglish(message.message()))
                        .withStyle(ChatFormatting.WHITE)));
        return 1;
    }

    private static int setAutoTranslate(FabricClientCommandSource source, boolean enabled) {
        try {
            NullneseTranslatorClient.settings.setAutoTranslate(enabled);
        } catch (java.io.IOException exception) {
            NullneseTranslatorClient.LOGGER.error("Could not save Nullnese Translator settings", exception);
            source.sendError(Component.literal("Could not save the setting. Check the game log for details."));
            return 0;
        }
        source.sendFeedback(Component.literal("Automatic outgoing translation "
                + (enabled ? "enabled." : "disabled.")).withStyle(ChatFormatting.GREEN));
        return 1;
    }

    private static int showStatus(FabricClientCommandSource source) {
        boolean enabled = NullneseTranslatorClient.settings.isAutoTranslate();
        source.sendFeedback(Component.literal("Automatic outgoing translation is "
                + (enabled ? "enabled." : "disabled."))
                .withStyle(enabled ? ChatFormatting.GREEN : ChatFormatting.YELLOW));
        return 1;
    }

    private static int clearHistory(FabricClientCommandSource source) {
        NullneseTranslatorClient.HISTORY.clear();
        source.sendFeedback(Component.literal("Stored chat history cleared.").withStyle(ChatFormatting.GREEN));
        return 1;
    }

    private static int resetSettings(FabricClientCommandSource source) {
        try {
            NullneseTranslatorClient.settings.setAutoTranslate(false);
        } catch (java.io.IOException exception) {
            NullneseTranslatorClient.LOGGER.error("Could not reset Nullnese Translator settings", exception);
            source.sendError(Component.literal("Could not reset settings. Check the game log for details."));
            return 0;
        }
        source.sendFeedback(Component.literal("Settings reset. Automatic outgoing translation is disabled.")
                .withStyle(ChatFormatting.GREEN));
        return 1;
    }

    private static int showHelp(FabricClientCommandSource source) {
        source.sendFeedback(Component.literal("Nullnese Translator commands:").withStyle(ChatFormatting.GOLD));
        source.sendFeedback(Component.literal("/translate <username> [number] - Translate a stored message (1 is newest)."));
        source.sendFeedback(Component.literal("/translate on|off|status - Control automatic outgoing translation."));
        source.sendFeedback(Component.literal("/translate clear - Clear stored incoming chat history."));
        source.sendFeedback(Component.literal("/translate reset - Disable automatic translation and reset settings."));
        return 1;
    }
}
