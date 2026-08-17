package com.mongenscave.mcwelcomer.utils;

import lombok.experimental.UtilityClass;
import org.bukkit.NamespacedKey;
import org.bukkit.Registry;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.Locale;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

@UtilityClass
public class SoundUtils {
    private final Set<String> warned = ConcurrentHashMap.newKeySet();

    public void play(@NotNull Player player, @Nullable String raw, float volume, float pitch) {
        String sound = parse(raw);
        if (sound == null) return;

        player.playSound(player.getLocation(), sound, volume, pitch);
    }

    public @Nullable String parse(@Nullable String raw) {
        if (raw == null || raw.isBlank()) return null;

        String sound = raw.trim().toLowerCase(Locale.ROOT);
        NamespacedKey key = NamespacedKey.fromString(sound);

        if (key == null) {
            if (warned.add(sound)) LoggerUtils.warn("Invalid sound key: '{}', it will be skipped.", sound);
            return null;
        }

        if (Registry.SOUNDS.get(key) == null && warned.add(sound)) {
            LoggerUtils.warn("Unknown sound: '{}', it is only played if a resource pack provides it.", sound);
        }

        return sound;
    }
}