package com.playerpicked.welcomer.model;

import org.jetbrains.annotations.NotNull;

import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;

public final class WelcomeSession {
    private final UUID uniqueId;
    private final String name;
    private final long startedAt;
    private final long expiresAt;
    private final Set<UUID> welcomers = ConcurrentHashMap.newKeySet();
    private final AtomicInteger counter = new AtomicInteger();

    private WelcomeSession(@NotNull UUID uniqueId, @NotNull String name, long startedAt, long expiresAt) {
        this.uniqueId = uniqueId;
        this.name = name;
        this.startedAt = startedAt;
        this.expiresAt = expiresAt;
    }

    public static @NotNull WelcomeSession create(@NotNull UUID uniqueId, @NotNull String name, long duration) {
        long now = System.currentTimeMillis();
        return new WelcomeSession(uniqueId, name, now, now + duration * 1000L);
    }

    public @NotNull UUID uniqueId() {
        return uniqueId;
    }

    public @NotNull String name() {
        return name;
    }

    public long startedAt() {
        return startedAt;
    }

    public long expiresAt() {
        return expiresAt;
    }

    public boolean isExpired() {
        return System.currentTimeMillis() >= expiresAt;
    }

    public boolean hasWelcomed(@NotNull UUID welcomer) {
        return welcomers.contains(welcomer);
    }

    public int welcome(@NotNull UUID welcomer) {
        return welcomers.add(welcomer) ? counter.incrementAndGet() : 0;
    }
}