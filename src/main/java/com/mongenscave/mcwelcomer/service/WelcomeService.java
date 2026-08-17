package com.mongenscave.mcwelcomer.service;

import com.github.Anon8281.universalScheduler.scheduling.tasks.MyScheduledTask;
import com.mongenscave.mcwelcomer.McWelcomer;
import com.mongenscave.mcwelcomer.identifiers.keys.ConfigKeys;
import com.mongenscave.mcwelcomer.identifiers.keys.MessageKeys;
import com.mongenscave.mcwelcomer.model.WelcomeResponse;
import com.mongenscave.mcwelcomer.identifiers.WelcomeResult;
import com.mongenscave.mcwelcomer.model.WelcomeSession;
import com.mongenscave.mcwelcomer.processor.MessageProcessor;
import com.mongenscave.mcwelcomer.utils.SoundUtils;
import com.mongenscave.mcwelcomer.utils.TimeUtils;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ThreadLocalRandom;

@SuppressWarnings("deprecation")
public final class WelcomeService {
    private static final long DEFAULT_DURATION = 120L;
    private static final long DEFAULT_COOLDOWN = 10L;
    private static final long PURGE_INTERVAL = 100L;

    private final Map<UUID, WelcomeSession> sessions = new ConcurrentHashMap<>();
    private final Map<UUID, Long> cooldowns = new ConcurrentHashMap<>();

    private MyScheduledTask task;

    public void start() {
        stop();
        task = McWelcomer.getScheduler().runTaskTimer(this::purge, PURGE_INTERVAL, PURGE_INTERVAL);
    }

    public void stop() {
        if (task != null) {
            task.cancel();
            task = null;
        }

        sessions.clear();
        cooldowns.clear();
    }

    public void reload() {
        start();
    }

    public void handleJoin(@NotNull Player player) {
        if (!ConfigKeys.JOIN_ENABLED.getBoolean(true)) return;
        if (ConfigKeys.JOIN_ONLY_FIRST.getBoolean(true) && player.hasPlayedBefore()) return;

        long duration = duration();

        if (ConfigKeys.WELCOME_ENABLED.getBoolean(true) && duration > 0L) {
            sessions.put(player.getUniqueId(), WelcomeSession.create(player.getUniqueId(), player.getName(), duration));
        }

        announce(player, duration);
    }

    public void handleQuit(@NotNull Player player) {
        cooldowns.remove(player.getUniqueId());
        if (ConfigKeys.WELCOME_CANCEL_ON_QUIT.getBoolean(true)) sessions.remove(player.getUniqueId());
    }

    public @NotNull WelcomeResponse welcome(@NotNull Player welcomer, @Nullable Player target) {
        if (!ConfigKeys.WELCOME_ENABLED.getBoolean(true)) return WelcomeResponse.of(WelcomeResult.DISABLED);

        purge();

        boolean selfAllowed = ConfigKeys.WELCOME_SELF.getBoolean(false);
        Player newcomer = target == null ? latest(welcomer, selfAllowed) : target;

        if (newcomer == null) return WelcomeResponse.of(WelcomeResult.NO_NEWCOMER);

        String name = newcomer.getName();

        if (!selfAllowed && newcomer.getUniqueId().equals(welcomer.getUniqueId())) return WelcomeResponse.of(WelcomeResult.SELF, name);

        WelcomeSession session = sessions.get(newcomer.getUniqueId());

        if (session == null && ConfigKeys.WELCOME_ONLY_NEW.getBoolean(true)) return WelcomeResponse.of(WelcomeResult.NOT_WELCOMEABLE, name);
        if (session != null && session.hasWelcomed(welcomer.getUniqueId())) return WelcomeResponse.of(WelcomeResult.ALREADY, name);

        long remaining = getCooldown(welcomer);
        if (remaining > 0L) return WelcomeResponse.cooldown(name, remaining);

        int position = session != null && session.welcome(welcomer.getUniqueId()) ? session.welcomers().size() : 0;
        long cooldown = cooldown();

        if (cooldown > 0L) cooldowns.put(welcomer.getUniqueId(), System.currentTimeMillis() + cooldown * 1000L);

        speak(newcomer, welcomer);
        reward(newcomer, welcomer, position);

        return WelcomeResponse.of(WelcomeResult.SUCCESS, name);
    }

    public long getCooldown(@NotNull Player player) {
        Long until = cooldowns.get(player.getUniqueId());
        if (until == null) return 0L;

        long remaining = until - System.currentTimeMillis();

        if (remaining <= 0L) {
            cooldowns.remove(player.getUniqueId());
            return 0L;
        }

        return (remaining + 999L) / 1000L;
    }

    private void announce(@NotNull Player newcomer, long duration) {
        if (ConfigKeys.JOIN_BROADCAST_ENABLED.getBoolean(true)) {
            List<String> messages = ConfigKeys.JOIN_BROADCAST_MESSAGES.getList(List.of());

            String sound = ConfigKeys.JOIN_BROADCAST_SOUND_TYPE.getRawString("");
            boolean playSound = ConfigKeys.JOIN_BROADCAST_SOUND_ENABLED.getBoolean(true);

            for (Player online : Bukkit.getOnlinePlayers()) {
                messages.forEach(line -> send(online, format(line, newcomer.getName(), online.getName(), duration)));

                if (playSound) {
                    SoundUtils.play(online, sound,
                            ConfigKeys.JOIN_BROADCAST_SOUND_VOLUME.getFloat(1.0F),
                            ConfigKeys.JOIN_BROADCAST_SOUND_PITCH.getFloat(1.0F));
                }
            }
        }

        if (ConfigKeys.JOIN_PERSONAL_ENABLED.getBoolean(true)) {
            String name = newcomer.getName();

            ConfigKeys.JOIN_PERSONAL_MESSAGES.getList(List.of()).forEach(line -> send(newcomer, format(line, name, name, duration)));

            if (ConfigKeys.JOIN_PERSONAL_TITLE_ENABLED.getBoolean(true)) {
                newcomer.sendTitle(
                        format(ConfigKeys.JOIN_PERSONAL_TITLE.getRawString(""), name, name, duration),
                        format(ConfigKeys.JOIN_PERSONAL_SUBTITLE.getRawString(""), name, name, duration),
                        ConfigKeys.JOIN_PERSONAL_TITLE_FADE_IN.getInt(10),
                        ConfigKeys.JOIN_PERSONAL_TITLE_STAY.getInt(60),
                        ConfigKeys.JOIN_PERSONAL_TITLE_FADE_OUT.getInt(10)
                );
            }
        }

        dispatch(ConfigKeys.JOIN_COMMANDS.getList(List.of()), newcomer.getName(), newcomer.getName());
    }

    private void speak(@NotNull Player newcomer, @NotNull Player welcomer) {
        List<String> variants = ConfigKeys.WELCOME_VARIANTS.getList(List.of());
        if (variants.isEmpty()) return;

        String variant = variants.get(ThreadLocalRandom.current().nextInt(variants.size()));
        String message = format(variant, newcomer.getName(), welcomer.getName(), duration());

        if (message.isEmpty()) return;

        welcomer.chat(message);

        if (ConfigKeys.WELCOME_SOUND_ENABLED.getBoolean(true)) {
            String sound = ConfigKeys.WELCOME_SOUND_TYPE.getRawString("");

            for (Player online : Bukkit.getOnlinePlayers()) {
                SoundUtils.play(online, sound,
                        ConfigKeys.WELCOME_SOUND_VOLUME.getFloat(1.0F),
                        ConfigKeys.WELCOME_SOUND_PITCH.getFloat(1.0F));
            }
        }

        send(newcomer, MessageKeys.WELCOME_THANKS.getMessage()
                .replace("{player}", newcomer.getName())
                .replace("{welcomer}", welcomer.getName()));
    }

    private void reward(@NotNull Player newcomer, @NotNull Player welcomer, int position) {
        if (!ConfigKeys.WELCOME_REWARD_ENABLED.getBoolean(false)) return;

        int limit = ConfigKeys.WELCOME_REWARD_LIMIT.getInt(0);
        if (limit > 0 && position > limit) return;

        dispatch(ConfigKeys.WELCOME_REWARD_COMMANDS.getList(List.of()), newcomer.getName(), welcomer.getName());

        send(welcomer, MessageKeys.WELCOME_REWARD.getMessage()
                .replace("{player}", newcomer.getName())
                .replace("{welcomer}", welcomer.getName()));
    }

    private void dispatch(@NotNull List<String> commands, @NotNull String player, @NotNull String welcomer) {
        if (commands.isEmpty()) return;

        McWelcomer.getScheduler().runTask(() -> {
            for (String command : commands) {
                if (command == null || command.isBlank()) continue;

                Bukkit.dispatchCommand(Bukkit.getConsoleSender(), command
                        .replace("{player}", player)
                        .replace("{welcomer}", welcomer));
            }
        });
    }

    private @Nullable Player latest(@NotNull Player welcomer, boolean selfAllowed) {
        WelcomeSession best = null;
        WelcomeSession fallback = null;

        for (WelcomeSession session : sessions.values()) {
            if (session.isExpired()) continue;
            if (!selfAllowed && session.uniqueId().equals(welcomer.getUniqueId())) continue;
            if (Bukkit.getPlayer(session.uniqueId()) == null) continue;

            if (session.hasWelcomed(welcomer.getUniqueId())) {
                if (fallback == null || session.startedAt() > fallback.startedAt()) fallback = session;
                continue;
            }

            if (best == null || session.startedAt() > best.startedAt()) best = session;
        }

        WelcomeSession chosen = best == null ? fallback : best;
        return chosen == null ? null : Bukkit.getPlayer(chosen.uniqueId());
    }

    private void purge() {
        long now = System.currentTimeMillis();

        sessions.values().removeIf(WelcomeSession::isExpired);
        cooldowns.values().removeIf(until -> until <= now);
    }

    private long duration() {
        return TimeUtils.parseSeconds(ConfigKeys.WELCOME_DURATION.getRawString("2m"), DEFAULT_DURATION);
    }

    private long cooldown() {
        return TimeUtils.parseSeconds(ConfigKeys.WELCOME_COOLDOWN.getRawString("10s"), DEFAULT_COOLDOWN);
    }

    private @NotNull String format(@NotNull String line, @NotNull String player, @NotNull String welcomer, long duration) {
        return MessageProcessor.process(line)
                .replace("%prefix%", MessageProcessor.process(McWelcomer.getInstance().getLanguage().getString("prefix")))
                .replace("{player}", player)
                .replace("{welcomer}", welcomer)
                .replace("{online}", String.valueOf(Bukkit.getOnlinePlayers().size()))
                .replace("{duration}", TimeUtils.format(duration));
    }

    private void send(@NotNull Player player, @NotNull String message) {
        if (message.isEmpty()) return;
        player.sendMessage(message);
    }
}