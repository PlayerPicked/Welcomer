package com.mongenscave.mcwelcomer.identifiers.keys;

import com.mongenscave.mcwelcomer.McWelcomer;
import com.mongenscave.mcwelcomer.config.Config;
import com.mongenscave.mcwelcomer.processor.MessageProcessor;
import dev.dejvokep.boostedyaml.block.implementation.Section;
import org.jetbrains.annotations.NotNull;

import java.util.List;

public enum ConfigKeys {
    JOIN_ENABLED("settings.join.enabled"),
    JOIN_ONLY_FIRST("settings.join.only-first-join"),
    JOIN_BROADCAST_ENABLED("settings.join.broadcast.enabled"),
    JOIN_BROADCAST_MESSAGES("settings.join.broadcast.messages"),
    JOIN_BROADCAST_SOUND_ENABLED("settings.join.broadcast.sound.enabled"),
    JOIN_BROADCAST_SOUND_TYPE("settings.join.broadcast.sound.type"),
    JOIN_BROADCAST_SOUND_VOLUME("settings.join.broadcast.sound.volume"),
    JOIN_BROADCAST_SOUND_PITCH("settings.join.broadcast.sound.pitch"),
    JOIN_PERSONAL_ENABLED("settings.join.personal.enabled"),
    JOIN_PERSONAL_MESSAGES("settings.join.personal.messages"),
    JOIN_PERSONAL_TITLE_ENABLED("settings.join.personal.title.enabled"),
    JOIN_PERSONAL_TITLE("settings.join.personal.title.title"),
    JOIN_PERSONAL_SUBTITLE("settings.join.personal.title.subtitle"),
    JOIN_PERSONAL_TITLE_FADE_IN("settings.join.personal.title.fade-in"),
    JOIN_PERSONAL_TITLE_STAY("settings.join.personal.title.stay"),
    JOIN_PERSONAL_TITLE_FADE_OUT("settings.join.personal.title.fade-out"),
    JOIN_COMMANDS("settings.join.commands"),

    WELCOME_ENABLED("settings.welcome.enabled"),
    WELCOME_DURATION("settings.welcome.duration"),
    WELCOME_SELF("settings.welcome.self-welcome"),
    WELCOME_ONLY_NEW("settings.welcome.only-new-players"),
    WELCOME_COOLDOWN("settings.welcome.cooldown"),
    WELCOME_CANCEL_ON_QUIT("settings.welcome.cancel-on-quit"),
    WELCOME_VARIANTS("settings.welcome.variants"),
    WELCOME_SOUND_ENABLED("settings.welcome.sound.enabled"),
    WELCOME_SOUND_TYPE("settings.welcome.sound.type"),
    WELCOME_SOUND_VOLUME("settings.welcome.sound.volume"),
    WELCOME_SOUND_PITCH("settings.welcome.sound.pitch"),
    WELCOME_REWARD_ENABLED("settings.welcome.reward.enabled"),
    WELCOME_REWARD_LIMIT("settings.welcome.reward.limit"),
    WELCOME_REWARD_COMMANDS("settings.welcome.reward.commands"),

    UPDATE_CHECKER_ENABLED("update-checker.enabled");

    private static final Config config = McWelcomer.getInstance().getConfiguration();
    private final String path;

    ConfigKeys(@NotNull String path) {
        this.path = path;
    }

    public static @NotNull String getString(@NotNull String path) {
        return config.getString(path);
    }

    public @NotNull String getString() {
        return MessageProcessor.process(config.getString(path));
    }

    public boolean getBoolean() {
        return config.getBoolean(path);
    }

    public boolean getBoolean(boolean def) {
        return config.getBoolean(path, def);
    }

    public int getInt() {
        return config.getInt(path);
    }

    public int getInt(int def) {
        return config.getInt(path, def);
    }

    public long getLong() {
        return config.getLong(path);
    }

    public float getFloat(float def) {
        return config.getFloat(path, def);
    }

    public @NotNull String getRawString(@NotNull String def) {
        String value = config.getString(path, def);
        return value == null ? def : value;
    }

    public List<String> getList() {
        return config.getList(path);
    }

    public List<String> getList(List<String> def) {
        return config.getList(path, def);
    }

    public @NotNull Section getSection() {
        return config.getSection(path);
    }
}
