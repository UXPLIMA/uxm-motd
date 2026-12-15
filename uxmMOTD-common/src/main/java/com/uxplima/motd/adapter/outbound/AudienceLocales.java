package com.uxplima.motd.adapter.outbound;

import java.util.Locale;
import java.util.Objects;

import net.kyori.adventure.audience.Audience;
import net.kyori.adventure.identity.Identity;

import com.uxplima.motd.application.Settings;
import com.uxplima.uxmlib.text.message.LocaleSource;
import org.jspecify.annotations.Nullable;

public record AudienceLocales(
        Locale defaultLocale,
        boolean followClient,
        @Nullable Locale forced) implements LocaleSource {

    public AudienceLocales {
        Objects.requireNonNull(defaultLocale, "defaultLocale");
    }

    public AudienceLocales(Locale defaultLocale) {
        this(defaultLocale, true, null);
    }

    public static AudienceLocales of(Settings settings) {
        Objects.requireNonNull(settings, "settings");
        return new AudienceLocales(
                settings.defaultLocale(),
                settings.language().followClient(),
                settings.language().forcedLocale().orElse(null));
    }

    @Override
    public Locale localeOf(Audience viewer) {
        Objects.requireNonNull(viewer, "viewer");
        if (forced != null) {
            return forced;
        }
        return followClient ? viewer.getOrDefault(Identity.LOCALE, defaultLocale) : defaultLocale;
    }
}
