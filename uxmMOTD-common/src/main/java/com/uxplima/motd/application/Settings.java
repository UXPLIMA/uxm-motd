package com.uxplima.motd.application;

import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

import com.uxplima.motd.domain.MotdEntry;
import com.uxplima.motd.domain.PlayerCountMode;
import com.uxplima.motd.domain.Rotation;

public record Settings(
        String locale,
        List<MotdEntry> motds,
        Rotation rotation,
        PlayerCountMode countMode,
        int countOffset,
        List<String> hoverLines,
        VersionText version,
        int centreBoxPixels,
        Icons icons,
        Maintenance maintenance,
        Language language) {

    public Settings(
            String locale,
            List<MotdEntry> motds,
            Rotation rotation,
            PlayerCountMode countMode,
            int countOffset,
            List<String> hoverLines,
            VersionText version,
            int centreBoxPixels,
            Icons icons,
            Maintenance maintenance) {
        this(
                locale,
                motds,
                rotation,
                countMode,
                countOffset,
                hoverLines,
                version,
                centreBoxPixels,
                icons,
                maintenance,
                Language.FOLLOWING);
    }

    public Settings {
        Objects.requireNonNull(locale, "locale");
        Objects.requireNonNull(language, "language");
        Objects.requireNonNull(rotation, "rotation");
        Objects.requireNonNull(countMode, "countMode");
        Objects.requireNonNull(version, "version");
        Objects.requireNonNull(icons, "icons");
        Objects.requireNonNull(maintenance, "maintenance");
        motds = List.copyOf(Objects.requireNonNull(motds, "motds"));
        hoverLines = List.copyOf(Objects.requireNonNull(hoverLines, "hoverLines"));
        if (centreBoxPixels < 1) {
            throw new IllegalArgumentException(
                    "the centring box must be at least one pixel wide, got: " + centreBoxPixels);
        }
    }

    public record Language(boolean followClient, String force) {

        public static final Language FOLLOWING = new Language(true, "");

        public Language {
            Objects.requireNonNull(force, "force");
        }

        public Optional<Locale> forcedLocale() {
            Locale forced = Locale.forLanguageTag(force.strip());
            return force.isBlank() || forced.getLanguage().isEmpty() ? Optional.empty() : Optional.of(forced);
        }
    }

    public Locale defaultLocale() {
        return Locale.forLanguageTag(locale);
    }

    public List<String> iconFiles() {
        Set<String> files = new LinkedHashSet<>();
        files.add(icons.normalFile());
        files.add(icons.maintenanceFile());
        for (MotdEntry entry : motds) {
            if (entry.hasIcon()) {
                files.add(entry.icon());
            }
        }
        if (maintenance.motd().hasIcon()) {
            files.add(maintenance.motd().icon());
        }
        return List.copyOf(files);
    }

    public record VersionText(boolean enabled, String text, boolean forceMismatch) {
        public VersionText {
            Objects.requireNonNull(text, "text");
        }
    }

    public record Icons(String normalFile, String maintenanceFile) {
        public Icons {
            Objects.requireNonNull(normalFile, "normalFile");
            Objects.requireNonNull(maintenanceFile, "maintenanceFile");
        }
    }

    public record Maintenance(
            MotdEntry motd,
            List<String> hoverLines,
            VersionText version,
            Set<String> exemptNames,
            Set<UUID> exemptIds) {

        public Maintenance {
            Objects.requireNonNull(motd, "motd");
            Objects.requireNonNull(version, "version");
            hoverLines = List.copyOf(Objects.requireNonNull(hoverLines, "hoverLines"));
            exemptNames = Set.copyOf(Objects.requireNonNull(exemptNames, "exemptNames"));
            exemptIds = Set.copyOf(Objects.requireNonNull(exemptIds, "exemptIds"));
        }
    }
}
