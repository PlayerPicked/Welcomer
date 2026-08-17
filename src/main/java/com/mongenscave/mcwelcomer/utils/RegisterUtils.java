package com.mongenscave.mcwelcomer.utils;

import com.mongenscave.mcwelcomer.McWelcomer;
import com.mongenscave.mcwelcomer.command.WelcomeCommand;
import com.mongenscave.mcwelcomer.command.WelcomerCommand;
import com.mongenscave.mcwelcomer.exception.WelcomerExceptionHandler;
import com.mongenscave.mcwelcomer.listener.PlayerListener;
import lombok.experimental.UtilityClass;
import org.bukkit.event.Listener;
import org.jetbrains.annotations.NotNull;
import revxrsal.commands.bukkit.BukkitLamp;

@UtilityClass
public class RegisterUtils {

    private final McWelcomer plugin = McWelcomer.getInstance();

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