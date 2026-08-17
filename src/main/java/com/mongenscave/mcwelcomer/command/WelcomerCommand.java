package com.mongenscave.mcwelcomer.command;

import com.mongenscave.mcwelcomer.McWelcomer;
import com.mongenscave.mcwelcomer.identifiers.keys.MessageKeys;
import org.bukkit.command.CommandSender;
import org.jetbrains.annotations.NotNull;
import revxrsal.commands.annotation.Command;
import revxrsal.commands.annotation.Subcommand;
import revxrsal.commands.bukkit.annotation.CommandPermission;

@Command("mcwelcomer")
@CommandPermission("mcwelcomer.admin")
@SuppressWarnings("unused")
public final class WelcomerCommand {

    @Subcommand("reload")
    public void reload(@NotNull CommandSender sender) {
        McWelcomer plugin = McWelcomer.getInstance();

        plugin.getConfiguration().reload();
        plugin.getLanguage().reload();
        plugin.getWelcomeService().reload();

        send(sender, MessageKeys.RELOAD.getMessage());
    }

    private void send(@NotNull CommandSender sender, @NotNull String message) {
        if (message.isEmpty()) return;
        sender.sendMessage(message);
    }
}