package com.uxplima.motd.adapter.outbound.style;

import java.nio.file.Path;
import java.util.Objects;
import java.util.function.Consumer;

import com.uxplima.uxmlib.config.HoconConfig;
import com.uxplima.uxmlib.text.style.Styler;
import com.uxplima.uxmlib.text.style.Theme;
import com.uxplima.uxmlib.text.style.ThemeFiles;
import org.spongepowered.configurate.ConfigurateException;

public final class Themes {

    private static final String THEME_FOLDER = "uxmTheme";

    private Themes() {}

    public static Styler loadOrExtract(Path file, ClassLoader loader, Consumer<String> warnings) {
        return new Styler(themeOf(file, loader, warnings));
    }

    public static Theme themeOf(Path file, ClassLoader loader, Consumer<String> warnings) {
        Objects.requireNonNull(file, "file");
        Objects.requireNonNull(loader, "loader");
        Objects.requireNonNull(warnings, "warnings");
        Path folder = file.getParent();
        Path shared = folder != null ? ThemeFiles.shared(folder, THEME_FOLDER) : file;
        try {
            HoconConfig.loadOrExtract(shared, "theme.conf", loader);
            return ThemeFiles.load(shared, file);
        } catch (ConfigurateException | RuntimeException unreadableTheme) {
            warnings.accept("cannot read " + shared + ", using the shipped palette: " + unreadableTheme.getMessage());
            return Theme.defaults();
        }
    }
}
