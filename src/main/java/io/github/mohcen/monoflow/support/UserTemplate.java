package io.github.mohcen.monoflow.support;

import java.time.Instant;
import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import org.keycloak.models.RealmModel;
import org.keycloak.models.UserModel;

public final class UserTemplate {

    private static final Pattern VAR = Pattern.compile("\\$\\{([a-zA-Z0-9_.:-]+)}");

    private UserTemplate() {
    }

    public static String render(String template, RealmModel realm, UserModel user, String eventName, boolean json) {
        return render(template, realm, user, Users.EventInfo.named(eventName), json);
    }

    public static String render(String template, RealmModel realm, UserModel user, Users.EventInfo event, boolean json) {
        if (template == null) {
            return null;
        }
        Matcher m = VAR.matcher(template);
        StringBuilder out = new StringBuilder();
        while (m.find()) {
            String value = resolve(m.group(1), realm, user, event);
            if (json) {
                value = jsonEscape(value);
            }
            m.appendReplacement(out, Matcher.quoteReplacement(value));
        }
        m.appendTail(out);
        return out.toString();
    }

    public static String resolve(String name, RealmModel realm, UserModel user, Users.EventInfo event) {
        if (name.startsWith("attr.")) {
            return user == null ? "" : nz(user.getFirstAttribute(name.substring(5)));
        }
        if (name.startsWith("eventDetail.")) {
            return nz(event.details().get(name.substring(12)));
        }
        return switch (name) {
            case "id" -> user == null ? "" : nz(user.getId());
            case "username" -> user == null ? "" : nz(user.getUsername());
            case "email" -> user == null ? "" : nz(user.getEmail());
            case "emailDomain" -> emailDomain(user == null ? null : user.getEmail());
            case "firstName" -> user == null ? "" : nz(user.getFirstName());
            case "lastName" -> user == null ? "" : nz(user.getLastName());
            case "emailVerified" -> user == null ? "" : String.valueOf(user.isEmailVerified());
            case "enabled" -> user == null ? "" : String.valueOf(user.isEnabled());
            case "createdTimestamp" -> user == null || user.getCreatedTimestamp() == null ? "" : String.valueOf(user.getCreatedTimestamp());
            case "realm" -> realm == null ? "" : nz(realm.getName());
            case "event" -> nz(event.name());
            case "eventClient" -> nz(event.client());
            case "eventIp" -> nz(event.ip());
            case "now" -> Instant.now().toString();
            default -> "";
        };
    }

    public static String emailDomain(String email) {
        if (email == null) {
            return "";
        }
        int at = email.lastIndexOf('@');
        return at < 0 ? "" : email.substring(at + 1).toLowerCase(Locale.ROOT);
    }

    public static String jsonEscape(String s) {
        StringBuilder sb = new StringBuilder(s.length() + 8);
        for (char c : s.toCharArray()) {
            if (c == '"') {
                sb.append("\\\"");
            } else if (c == '\\') {
                sb.append("\\\\");
            } else if (c == '\n') {
                sb.append("\\n");
            } else if (c == '\r') {
                sb.append("\\r");
            } else if (c == '\t') {
                sb.append("\\t");
            } else if (c < 0x20) {
                sb.append(String.format("\\u%04x", (int) c));
            } else {
                sb.append(c);
            }
        }
        return sb.toString();
    }

    private static String nz(String s) {
        return s == null ? "" : s;
    }
}
