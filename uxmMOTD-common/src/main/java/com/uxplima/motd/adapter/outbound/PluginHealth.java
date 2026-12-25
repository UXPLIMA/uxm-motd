package com.uxplima.motd.adapter.outbound;

import java.util.function.IntSupplier;
import java.util.function.Supplier;

import com.uxplima.motd.application.message.Keys;
import com.uxplima.uxmlib.health.HealthCheck;
import com.uxplima.uxmlib.health.HealthResult;

public final class PluginHealth {

    private PluginHealth() {}

    public static HealthCheck content(IntSupplier read) {
        return check("content", () -> {
            int count = read.getAsInt();
            return count == 0
                    ? HealthResult.fail(Keys.DOCTOR_CONTENT_NONE)
                    : HealthResult.ok(Keys.DOCTOR_CONTENT_READ, "count", count);
        });
    }

    public static HealthCheck icons(IntSupplier named, IntSupplier read) {
        return check("icons", () -> {
            int wanted = named.getAsInt();
            int loaded = read.getAsInt();
            if (wanted == 0) {
                return HealthResult.ok(Keys.DOCTOR_ICONS_NONE);
            }
            if (loaded == 0) {
                return HealthResult.fail(Keys.DOCTOR_ICONS_UNREADABLE, "wanted", wanted);
            }
            return loaded == wanted
                    ? HealthResult.ok(Keys.DOCTOR_ICONS_READ, "loaded", loaded)
                    : HealthResult.warn(Keys.DOCTOR_ICONS_SOME, "loaded", loaded, "wanted", wanted);
        });
    }

    private static HealthCheck check(String name, Supplier<HealthResult> answer) {
        return new HealthCheck() {

            @Override
            public String name() {
                return name;
            }

            @Override
            public HealthResult check() {
                return answer.get();
            }
        };
    }
}
