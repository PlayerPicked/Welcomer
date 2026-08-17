package com.mongenscave.mcwelcomer.identifiers.keys;

import com.mongenscave.mcwelcomer.McWelcomer;
import com.mongenscave.mcwelcomer.config.Config;
import com.mongenscave.mcwelcomer.processor.MessageProcessor;
import lombok.Getter;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Unmodifiable;

import java.util.List;

@Getter
public enum MessageKeys {
    RELOAD("messages.reload"),
    UPDATE_AVAILABLE("messages.update-available"),
    NO_PERMISSION("messages.no-permission"),
    PLAYER_REQUIRED("messages.player-required"),
    PLAYER_NOT_FOUND("messages.player-not-found"),
    MISSING_ARGUMENT("messages.missing-argument"),

    WELCOME_DISABLED("messages.welcome-disabled"),
    WELCOME_NO_NEWCOMER("messages.welcome-no-newcomer"),
    WELCOME_EXPIRED("messages.welcome-expired"),
    WELCOME_SELF("messages.welcome-self"),
    WELCOME_ALREADY("messages.welcome-already"),
    WELCOME_COOLDOWN("messages.welcome-cooldown"),
    WELCOME_REWARD("messages.welcome-reward"),
    WELCOME_THANKS("messages.welcome-thanks");

    private final String path;
    private static final Config config = McWelcomer.getInstance().getLanguage();

    MessageKeys(@NotNull String path) {
        this.path = path;
    }

    public boolean isEmpty() {
        String raw = config.getString(path);
        return raw == null || raw.isEmpty();
    }

    public @NotNull String getMessage() {
        return MessageProcessor.process(config.getString(path)).replace("%prefix%", MessageProcessor.process(config.getString("prefix")));
    }

    @NotNull
    public @Unmodifiable List<String> getMessages() {
        return config.getStringList(path)
                .stream()
                .map(MessageProcessor::process)
                .toList();
    }
}
