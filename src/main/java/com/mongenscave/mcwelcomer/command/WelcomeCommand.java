package com.mongenscave.mcwelcomer.command;

import com.mongenscave.mcwelcomer.McWelcomer;
import com.mongenscave.mcwelcomer.identifiers.keys.MessageKeys;
import com.mongenscave.mcwelcomer.model.WelcomeResponse;
import com.mongenscave.mcwelcomer.utils.TimeUtils;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import revxrsal.commands.annotation.Command;
import revxrsal.commands.annotation.Optional;
import revxrsal.commands.bukkit.annotation.CommandPermission;

@SuppressWarnings("unused")
public final class WelcomeCommand {

    @Command("welcome")
    @CommandPermission("mcwelcomer.welcome")
    public void welcome(@NotNull Player player, @Optional @Nullable Player target) {
        WelcomeResponse response = McWelcomer.getInstance().getWelcomeService().welcome(player, target);

        String message = switch (response.result()) {
            case SUCCESS -> "";
            case DISABLED -> MessageKeys.WELCOME_DISABLED.getMessage();
            case NO_NEWCOMER -> MessageKeys.WELCOME_NO_NEWCOMER.getMessage();
            case NOT_WELCOMEABLE -> MessageKeys.WELCOME_EXPIRED.getMessage();
            case SELF -> MessageKeys.WELCOME_SELF.getMessage();
            case ALREADY -> MessageKeys.WELCOME_ALREADY.getMessage();
            case COOLDOWN -> MessageKeys.WELCOME_COOLDOWN.getMessage();
        };

        if (message.isEmpty()) return;

        player.sendMessage(message
                .replace("{player}", response.player())
                .replace("{welcomer}", player.getName())
                .replace("{time}", TimeUtils.format(response.cooldown())));
    }
}