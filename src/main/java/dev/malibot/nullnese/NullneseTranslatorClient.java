package dev.malibot.nullnese;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandRegistrationCallback;
import net.fabricmc.fabric.api.client.message.v1.ClientReceiveMessageEvents;
import net.fabricmc.fabric.api.client.message.v1.ClientSendMessageEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.fabricmc.loader.api.FabricLoader;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public final class NullneseTranslatorClient implements ClientModInitializer {
    public static final String MOD_ID = "nullnese-translator";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    static final PlayerMessageHistory HISTORY = new PlayerMessageHistory();
    static TranslatorSettings settings;

    @Override
    public void onInitializeClient() {
        settings = new TranslatorSettings(
                FabricLoader.getInstance().getConfigDir().resolve("nullnese-translator.properties"));

        ClientReceiveMessageEvents.CHAT.register((message, signedMessage, sender, params, receptionTimestamp) -> {
            if (sender != null) {
                String originalText = signedMessage == null ? message.getString() : signedMessage.signedContent();
                HISTORY.add(sender.name(), originalText);
            } else {
                FormattedPlayerChat.parse(message.getString())
                        .ifPresent(playerMessage -> HISTORY.add(playerMessage.username(), playerMessage.message()));
            }
        });

        ClientReceiveMessageEvents.GAME.register((message, overlay) ->
                FormattedPlayerChat.parse(message.getString())
                        .ifPresent(playerMessage -> HISTORY.add(playerMessage.username(), playerMessage.message())));

        ClientSendMessageEvents.MODIFY_CHAT.register(settings::translateOutgoing);

        ClientPlayConnectionEvents.DISCONNECT.register((handler, client) -> HISTORY.clear());
        ClientCommandRegistrationCallback.EVENT.register(TranslateCommand::register);
    }
}
