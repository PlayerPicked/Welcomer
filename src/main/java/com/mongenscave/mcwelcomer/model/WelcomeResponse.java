package com.mongenscave.mcwelcomer.model;

import com.mongenscave.mcwelcomer.identifiers.WelcomeResult;
import org.jetbrains.annotations.NotNull;

public record WelcomeResponse(@NotNull WelcomeResult result, @NotNull String player, long cooldown) {

    public static @NotNull WelcomeResponse of(@NotNull WelcomeResult result) {
        return new WelcomeResponse(result, "", 0L);
    }

    public static @NotNull WelcomeResponse of(@NotNull WelcomeResult result, @NotNull String player) {
        return new WelcomeResponse(result, player, 0L);
    }

    public static @NotNull WelcomeResponse cooldown(@NotNull String player, long cooldown) {
        return new WelcomeResponse(WelcomeResult.COOLDOWN, player, cooldown);
    }
}