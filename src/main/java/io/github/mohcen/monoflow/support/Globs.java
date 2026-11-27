package io.github.mohcen.monoflow.support;

import java.util.Locale;
import java.util.regex.Pattern;

public final class Globs {

    public static final char LIKE_ESCAPE = '!';

    private Globs() {
    }

    public static boolean matches(String glob, String value) {
        if (value == null) {
            return false;
        }
        return toRegex(glob).matcher(value.toLowerCase(Locale.ROOT)).matches();
    }

    public static Pattern toRegex(String glob) {
        StringBuilder sb = new StringBuilder();
        for (char c : glob.toLowerCase(Locale.ROOT).toCharArray()) {
            if (c == '*') {
                sb.append(".*");
            } else if (c == '?') {
                sb.append('.');
            } else {
                sb.append(Pattern.quote(String.valueOf(c)));
            }
        }
        return Pattern.compile(sb.toString(), Pattern.DOTALL);
    }

    public static String toLike(String glob) {
        StringBuilder sb = new StringBuilder();
        for (char c : glob.toLowerCase(Locale.ROOT).toCharArray()) {
            if (c == '*') {
                sb.append('%');
            } else if (c == '?') {
                sb.append('_');
            } else if (c == '%' || c == '_' || c == LIKE_ESCAPE) {
                sb.append(LIKE_ESCAPE).append(c);
            } else {
                sb.append(c);
            }
        }
        return sb.toString();
    }
}
