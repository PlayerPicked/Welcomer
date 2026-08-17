package com.mongenscave.mcwelcomer.listener;

import com.mongenscave.mcwelcomer.McWelcomer;
import com.mongenscave.mcwelcomer.service.WelcomeService;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.jetbrains.annotations.NotNull;

public final class PlayerListener implements Listener {

    private final WelcomeService service = McWelcomer.getInstance().getWelcomeService();

    @EventHandler(priority = EventPriority.MONITOR)
    public void onJoin(@NotNull PlayerJoinEvent event) {
        service.handleJoin(event.getPlayer());
    }

    @EventHandler(priority = EventPriority.MONITOR)
    public void onQuit(@NotNull PlayerQuitEvent event) {
        service.handleQuit(event.getPlayer());
    }
}