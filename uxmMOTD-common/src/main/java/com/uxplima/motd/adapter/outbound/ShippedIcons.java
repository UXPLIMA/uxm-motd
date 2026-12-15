package com.uxplima.motd.adapter.outbound;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.List;
import java.util.Objects;
import java.util.function.Consumer;

public final class ShippedIcons {

    public static final List<String> SHIPPED = List.of("icons/uxm-mark.png", "icons/uxm-glow.png");

    private ShippedIcons() {}

    public static void extractIfAbsent(
            Path folder, ClassLoader loader, List<String> resources, Consumer<String> warnings) {
        Objects.requireNonNull(folder, "folder");
        Objects.requireNonNull(loader, "loader");
        Objects.requireNonNull(resources, "resources");
        Objects.requireNonNull(warnings, "warnings");
        for (String resource : resources) {
            Path target = folder.resolve(resource);
            if (Files.exists(target)) {
                continue;
            }
            try (InputStream shipped = loader.getResourceAsStream(resource)) {
                if (shipped == null) {
                    warnings.accept("the jar does not carry the icon " + resource);
                    continue;
                }
                Path parent = target.getParent();
                if (parent != null) {
                    Files.createDirectories(parent);
                }
                Files.copy(shipped, target, StandardCopyOption.REPLACE_EXISTING);
            } catch (IOException refused) {
                warnings.accept("could not write the icon " + resource + ": " + refused.getMessage());
            }
        }
    }
}
