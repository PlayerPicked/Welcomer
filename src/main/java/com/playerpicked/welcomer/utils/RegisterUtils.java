package com.playerpicked.welcomer.utils;

import com.playerpicked.welcomer.Welcomer;
import com.playerpicked.welcomer.command.WelcomeCommand;
import com.playerpicked.welcomer.command.WelcomerCommand;
import com.playerpicked.welcomer.exception.WelcomerExceptionHandler;
import com.playerpicked.welcomer.listener.PlayerListener;
import lombok.experimental.UtilityClass;
import org.bukkit.event.Listener;
import org.jetbrains.annotations.NotNull;
import revxrsal.commands.bukkit.BukkitLamp;

@UtilityClass
public class RegisterUtils {

    private final Welcomer plugin = Welcomer.getInstance();

    public void registerCommands() {
        var lamp = BukkitLamp.builder(plugin)
                .exceptionHandler(new WelcomerExceptionHandler())
                .build();

        lamp.register(new WelcomeCommand());
        lamp.register(new WelcomerCommand());
    }

    public void registerListeners() {
        register(new PlayerListener());
    }

    private void register(@NotNull Listener listener) {
        plugin.getServer().getPluginManager().registerEvents(listener, plugin);
    }
}