package io.github.mohcen.monoflow.support;

import java.util.Arrays;
import java.util.List;

public final class Params {

    private Params() {
    }

    public static List<String> list(String raw) {
        if (raw == null) {
            return List.of();
        }
        return Arrays.stream(raw.split(","))
                .map(String::trim)
                .filter(s -> !s.isEmpty())
                .toList();
    }

    public static String[] keyValue(String raw) {
        if (raw == null) {
            return null;
        }
        int i = raw.indexOf('=');
        if (i <= 0) {
            return null;
        }
        String key = raw.substring(0, i).trim();
        String value = raw.substring(i + 1).trim();
        if (key.isEmpty() || value.isEmpty()) {
            return null;
        }
        return new String[]{key, value};
    }
}
