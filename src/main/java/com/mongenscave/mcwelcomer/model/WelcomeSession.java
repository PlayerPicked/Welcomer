package com.mongenscave.mcwelcomer.model;

import org.jetbrains.annotations.NotNull;

import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public record WelcomeSession(@NotNull UUID uniqueId, @NotNull String name, long startedAt, long expiresAt, @NotNull Set<UUID> welcomers) {

    public static @NotNull WelcomeSession create(@NotNull UUID uniqueId, @NotNull String name, long duration) {
        long now = System.currentTimeMillis();
        return new WelcomeSession(uniqueId, name, now, now + duration * 1000L, ConcurrentHashMap.newKeySet());
    }

    public boolean isExpired() {
        return System.currentTimeMillis() >= expiresAt;
    }

    public boolean hasWelcomed(@NotNull UUID welcomer) {
        return welcomers.contains(welcomer);
    }

    public boolean welcome(@NotNull UUID welcomer) {
        return welcomers.add(welcomer);
    }
}