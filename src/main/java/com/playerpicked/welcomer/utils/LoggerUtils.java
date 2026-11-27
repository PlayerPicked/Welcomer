package com.playerpicked.welcomer.utils;

import com.playerpicked.welcomer.Welcomer;
import lombok.experimental.UtilityClass;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.jetbrains.annotations.NotNull;

@UtilityClass
public class LoggerUtils {
    private final Logger logger = LogManager.getLogger("Welcomer");

    public void info(@NotNull String msg, @NotNull Object... objs) {
        logger.info(msg, objs);
    }

    public void warn(@NotNull String msg, @NotNull Object... objs) {
        logger.warn(msg, objs);
    }

    public void error(@NotNull String msg, @NotNull Object... objs) {
        logger.error(msg, objs);
    }

    public void printStartup() {
        String main = "\u001B[38;2;255;138;101m";
        String reset = "\u001B[0m";
        String software = Welcomer.getInstance().getServer().getName();
        String version = Welcomer.getInstance().getServer().getVersion();

        info("");
        info("{}   __        __ _____  _       ____   ___   __  __  _____  ____  {}", main, reset);
        info("{}   \\ \\      / /| ____|| |     / ___| / _ \\ |  \\/  || ____||  _ \\ {}", main, reset);
        info("{}    \\ \\ /\\ / / |  _|  | |    | |    | | | || |\\/| ||  _|  | |_) |{}", main, reset);
        info("{}     \\ V  V /  | |___ | |___ | |___ | |_| || |  | || |___ |  _ < {}", main, reset);
        info("{}      \\_/\\_/   |_____||_____| \\____| \\___/ |_|  |_||_____||_| \\_\\ {}", main, reset);
        info("");
        info("{}   The plugin successfully started.{}", main, reset);
        info("{}   Welcomer {} {}{}", main, software, version, reset);
        info("{}   Discord @ dc.playerpicked.com{}", main, reset);
        info("");
    }
}