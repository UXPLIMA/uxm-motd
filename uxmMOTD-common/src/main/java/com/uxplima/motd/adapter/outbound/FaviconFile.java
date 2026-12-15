package com.uxplima.motd.adapter.outbound;

import java.awt.image.BufferedImage;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Objects;

import javax.imageio.ImageIO;

public final class FaviconFile {

    public static final int REQUIRED_SIZE = 64;

    private FaviconFile() {}

    public static Result load(Path file) {
        Objects.requireNonNull(file, "file");
        if (!Files.isRegularFile(file)) {
            return new Result.Absent(file);
        }
        BufferedImage image;
        try (InputStream stream = Files.newInputStream(file)) {
            image = ImageIO.read(stream);
        } catch (IOException unreadable) {
            return new Result.Unreadable(file, String.valueOf(unreadable.getMessage()));
        }
        if (image == null) {
            return new Result.Unreadable(file, "the file is not an image this server can read");
        }
        if (image.getWidth() != REQUIRED_SIZE || image.getHeight() != REQUIRED_SIZE) {
            return new Result.WrongSize(file, image.getWidth(), image.getHeight());
        }
        return new Result.Loaded(image);
    }

    public sealed interface Result {

        record Loaded(BufferedImage image) implements Result {}

        record Absent(Path file) implements Result {}

        record WrongSize(Path file, int width, int height) implements Result {}

        record Unreadable(Path file, String reason) implements Result {}
    }
}
