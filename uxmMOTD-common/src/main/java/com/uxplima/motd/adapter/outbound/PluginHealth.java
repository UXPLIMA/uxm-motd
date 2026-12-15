package com.uxplima.motd.adapter.outbound;

import java.util.function.IntSupplier;
import java.util.function.Supplier;

import com.uxplima.uxmlib.health.HealthCheck;
import com.uxplima.uxmlib.health.HealthResult;

public final class PluginHealth {

    private PluginHealth() {}

    public static HealthCheck content(IntSupplier read) {
        return check("content", () -> {
            int count = read.getAsInt();
            return count == 0
                    ? HealthResult.fail("nothing was read: a server with no motd line answers the client with nothing")
                    : HealthResult.ok(count + " read");
        });
    }

    public static HealthCheck icons(IntSupplier named, IntSupplier read) {
        return check("icons", () -> {
            int wanted = named.getAsInt();
            int loaded = read.getAsInt();
            if (wanted == 0) {
                return HealthResult.ok("none named, so a ping carries the server's own picture");
            }
            if (loaded == 0) {
                return HealthResult.fail("none of the " + wanted + " named could be read: an icon has to be a"
                        + " 64 by 64 PNG, and every ping falls back");
            }
            return loaded == wanted
                    ? HealthResult.ok(loaded + " read")
                    : HealthResult.warn(
                            loaded + " of " + wanted + " read: a ping that asks for one of the" + " others falls back");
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
