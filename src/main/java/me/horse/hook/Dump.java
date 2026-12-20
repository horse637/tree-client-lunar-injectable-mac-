package me.horse.hook;

import me.horse.Tree;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.stream.Stream;

// temporary: copies mixin's class export into ~/.weave so it can be read from outside the game folder
public final class Dump {
    private Dump() {
    }

    public static void run() {
        Path from = Paths.get(".mixin.out");
        Path to = Paths.get(System.getProperty("user.home"), ".weave", "mixin-out");
        if (!Files.isDirectory(from)) {
            Tree.LOGGER.info("no mixin export at {}", from.toAbsolutePath());
            return;
        }
        try (Stream<Path> files = Files.walk(from)) {
            files.filter(Files::isRegularFile).forEach(p -> {
                try {
                    Path dest = to.resolve(from.relativize(p).toString());
                    Files.createDirectories(dest.getParent());
                    Files.copy(p, dest, StandardCopyOption.REPLACE_EXISTING);
                } catch (IOException ignored) {
                }
            });
            Tree.LOGGER.info("copied mixin export to {}", to);
        } catch (IOException e) {
            Tree.LOGGER.warn("mixin export copy failed", e);
        }
    }
}
