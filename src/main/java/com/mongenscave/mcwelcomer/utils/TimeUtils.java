package com.mongenscave.mcwelcomer.utils;

import lombok.experimental.UtilityClass;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

@UtilityClass
public class TimeUtils {
    private final Pattern TOKEN_PATTERN = Pattern.compile("(\\d+)\\s*([smhd])", Pattern.CASE_INSENSITIVE);
    private final Pattern RAW_PATTERN = Pattern.compile("^\\d+$");

    public long parseSeconds(@Nullable String input, long def) {
        if (input == null) return def;

        String trimmed = input.trim();

        if (trimmed.isEmpty()) return def;
        if (RAW_PATTERN.matcher(trimmed).matches()) return Long.parseLong(trimmed);

        Matcher matcher = TOKEN_PATTERN.matcher(trimmed);
        long seconds = 0L;
        boolean matched = false;

        while (matcher.find()) {
            matched = true;
            long amount = Long.parseLong(matcher.group(1));

            seconds += switch (Character.toLowerCase(matcher.group(2).charAt(0))) {
                case 'd' -> amount * 86400L;
                case 'h' -> amount * 3600L;
                case 'm' -> amount * 60L;
                default -> amount;
            };
        }

        return matched ? seconds : def;
    }

    public @NotNull String format(long seconds) {
        if (seconds <= 0L) return "0s";

        long days = seconds / 86400L;
        long hours = (seconds % 86400L) / 3600L;
        long minutes = (seconds % 3600L) / 60L;
        long remaining = seconds % 60L;

        StringBuilder builder = new StringBuilder();

        if (days > 0L) builder.append(days).append("d ");
        if (hours > 0L) builder.append(hours).append("h ");
        if (minutes > 0L) builder.append(minutes).append("m ");
        if (remaining > 0L) builder.append(remaining).append("s");

        return builder.toString().trim();
    }
}