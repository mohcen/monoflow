package io.github.mohcen.monoflow.support;

import java.util.Locale;

public final class Durations {

    private Durations() {
    }

    public static long toMillis(String value) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException("duration is empty");
        }
        String v = value.trim().toLowerCase(Locale.ROOT);
        char unit = v.charAt(v.length() - 1);
        long multiplier = switch (unit) {
            case 's' -> 1_000L;
            case 'm' -> 60_000L;
            case 'h' -> 3_600_000L;
            case 'd' -> 86_400_000L;
            case 'w' -> 604_800_000L;
            default -> throw new IllegalArgumentException("duration needs a unit s, m, h, d or w: " + value);
        };
        long amount;
        try {
            amount = Long.parseLong(v.substring(0, v.length() - 1));
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("invalid duration: " + value);
        }
        if (amount < 0) {
            throw new IllegalArgumentException("duration must not be negative: " + value);
        }
        return amount * multiplier;
    }
}
