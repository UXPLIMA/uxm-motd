package com.uxplima.motd.adapter.outbound;

import java.io.IOException;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.function.Consumer;

import net.kyori.adventure.text.minimessage.tag.resolver.TagResolver;

import com.uxplima.motd.application.message.Keys;
import com.uxplima.uxmlib.config.HoconConfig;
import com.uxplima.uxmlib.text.language.LanguageFileUpdates;
import com.uxplima.uxmlib.text.language.LanguageFiles;
import com.uxplima.uxmlib.text.message.MessageCatalog;
import com.uxplima.uxmlib.text.message.MessageCatalogLoader;
import com.uxplima.uxmlib.text.message.Messages;
import com.uxplima.uxmlib.text.style.Styler;
import org.spongepowered.configurate.ConfigurationNode;

public final class MessageCatalogs {

    private static final String MESSAGES = "messages";

    private MessageCatalogs() {}

    public static Messages load(
            Path folder, ClassLoader loader, Styler styler, Locale defaultLocale, Consumer<String> warnings) {
        return load(folder, loader, styler, new AudienceLocales(defaultLocale), warnings);
    }

    public static Messages load(
            Path folder, ClassLoader loader, Styler styler, AudienceLocales locales, Consumer<String> warnings) {
        Objects.requireNonNull(locales, "locales");
        return new Messages(catalog(folder, loader, styler, locales.defaultLocale(), warnings), locales);
    }

    public static void reload(
            Messages messages,
            Path folder,
            ClassLoader loader,
            Styler styler,
            AudienceLocales locales,
            Consumer<String> warnings) {
        Objects.requireNonNull(messages, "messages");
        Objects.requireNonNull(locales, "locales");
        messages.reload(
                catalog(folder, loader, styler, locales.defaultLocale(), warnings),
                locales,
                Map.of(),
                TagResolver.empty());
    }

    private static MessageCatalog catalog(
            Path folder, ClassLoader loader, Styler styler, Locale defaultLocale, Consumer<String> warnings) {
        Objects.requireNonNull(folder, "folder");
        Objects.requireNonNull(loader, "loader");
        Objects.requireNonNull(styler, "styler");
        Objects.requireNonNull(defaultLocale, "defaultLocale");
        Objects.requireNonNull(warnings, "warnings");

        Map<Locale, ConfigurationNode> trees = new HashMap<>();
        try {
            LanguageFileUpdates.Report report = LanguageFileUpdates.bringUpToDate(loader, MESSAGES, folder);
            if (!report.updated().isEmpty()) {
                warnings.accept("corrected " + report.updated().size() + " language lines nobody had changed: "
                        + report.updated());
            }
        } catch (RuntimeException unwritable) {
            warnings.accept("cannot write the message catalogs in " + folder + ": " + unwritable.getMessage());
        }
        Map<Locale, Path> present;
        try {
            present = LanguageFiles.in(folder);
        } catch (IOException unlistable) {
            warnings.accept("cannot list the message folder " + folder + ": " + unlistable.getMessage());
            present = Map.of();
        }
        for (Map.Entry<Locale, Path> file : present.entrySet()) {
            try {
                trees.put(file.getKey(), HoconConfig.load(file.getValue()).root());
            } catch (RuntimeException unreadable) {
                warnings.accept("cannot read the message catalog " + file.getValue() + ": " + unreadable.getMessage());
            }
        }

        MessageCatalog catalog = MessageCatalogLoader.fromNodes(trees, defaultLocale);
        Map<Locale, Map<String, String>> files = new HashMap<>();
        for (var entry : trees.entrySet()) {
            files.put(entry.getKey(), flatten(entry.getValue()));
        }
        return styler.style(catalog, List.of(Keys.values()), files, defaultLocale);
    }

    private static Map<String, String> flatten(ConfigurationNode root) {
        Map<String, String> templates = new LinkedHashMap<>();
        collect(root, "", templates);
        return templates;
    }

    private static void collect(ConfigurationNode node, String path, Map<String, String> into) {
        if (node.isMap()) {
            for (var child : node.childrenMap().entrySet()) {
                String key = String.valueOf(child.getKey());
                collect(child.getValue(), path.isEmpty() ? key : path + "." + key, into);
            }
            return;
        }
        String value = node.getString();
        if (!path.isEmpty() && value != null) {
            into.put(path, value);
        }
    }
}
