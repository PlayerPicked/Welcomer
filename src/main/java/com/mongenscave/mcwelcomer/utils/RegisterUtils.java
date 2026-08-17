package com.mongenscave.mcwelcomer.utils;

import com.mongenscave.mcwelcomer.McWelcomer;
import lombok.experimental.UtilityClass;
import revxrsal.commands.bukkit.BukkitLamp;

@UtilityClass
public class RegisterUtils {

    private final McWelcomer plugin = McWelcomer.getInstance();

    public void registerCommands() {
        var lamp = BukkitLamp.builder(plugin).build();
    }

    public void registerListeners() {
    }
}