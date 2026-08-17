package com.mongenscave.mcwelcomer.exception;

import com.mongenscave.mcwelcomer.identifiers.keys.MessageKeys;
import org.jetbrains.annotations.NotNull;
import revxrsal.commands.bukkit.actor.BukkitCommandActor;
import revxrsal.commands.bukkit.exception.BukkitExceptionHandler;
import revxrsal.commands.bukkit.exception.InvalidPlayerException;
import revxrsal.commands.bukkit.exception.SenderNotPlayerException;
import revxrsal.commands.exception.MissingArgumentException;
import revxrsal.commands.exception.NoPermissionException;
import revxrsal.commands.node.ParameterNode;

public final class WelcomerExceptionHandler extends BukkitExceptionHandler {

    @Override
    public void onSenderNotPlayer(@NotNull SenderNotPlayerException exception, @NotNull BukkitCommandActor actor) {
        send(actor, MessageKeys.PLAYER_REQUIRED.getMessage());
    }

    @Override
    public void onNoPermission(@NotNull NoPermissionException exception, @NotNull BukkitCommandActor actor) {
        send(actor, MessageKeys.NO_PERMISSION.getMessage());
    }

    @Override
    public void onMissingArgument(@NotNull MissingArgumentException exception, @NotNull BukkitCommandActor actor, @NotNull ParameterNode<BukkitCommandActor, ?> parameter) {
        send(actor, MessageKeys.MISSING_ARGUMENT.getMessage().replace("{argument}", parameter.name()));
    }

    @Override
    public void onInvalidPlayer(@NotNull InvalidPlayerException exception, @NotNull BukkitCommandActor actor) {
        send(actor, MessageKeys.PLAYER_NOT_FOUND.getMessage().replace("{player}", exception.input()));
    }

    private void send(@NotNull BukkitCommandActor actor, @NotNull String message) {
        if (message.isEmpty()) return;
        actor.sender().sendMessage(message);
    }
}