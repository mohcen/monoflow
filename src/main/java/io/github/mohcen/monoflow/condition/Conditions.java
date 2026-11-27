package io.github.mohcen.monoflow.condition;

import io.github.mohcen.monoflow.support.Durations;
import io.github.mohcen.monoflow.support.Globs;
import io.github.mohcen.monoflow.support.Params;
import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.CriteriaQuery;
import jakarta.persistence.criteria.Predicate;
import jakarta.persistence.criteria.Root;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import org.keycloak.models.KeycloakSession;
import org.keycloak.models.UserModel;

public final class Conditions {

    static final Set<String> CORE_FIELDS = Set.of("username", "email", "firstName", "lastName");
    static final Set<String> FLAGS = Set.of("emailVerified", "enabled");

    private Conditions() {
    }

    public static class FieldLike extends UserCondition {

        private final String field;
        private final List<String> globs;

        public FieldLike(KeycloakSession session, String param) {
            super(session, param);
            String[] kv = Params.keyValue(param);
            this.field = kv == null ? null : kv[0];
            this.globs = kv == null ? List.of() : List.of(kv[1].split("\\|"));
        }

        @Override
        protected String name() {
            return "user-field-like";
        }

        @Override
        protected boolean valid() {
            return field != null && !globs.isEmpty();
        }

        @Override
        protected boolean test(UserModel user) {
            List<String> values = CORE_FIELDS.contains(field)
                    ? java.util.Collections.singletonList(core(user, field))
                    : user.getAttributeStream(field).toList();
            return values.stream().anyMatch(v -> globs.stream().anyMatch(g -> Globs.matches(g, v)));
        }

        @Override
        protected Predicate predicate(CriteriaBuilder cb, CriteriaQuery<String> query, Root<?> path) {
            if (CORE_FIELDS.contains(field)) {
                return cb.or(globs.stream()
                        .map(g -> cb.like(cb.lower(path.get(field)), Globs.toLike(g), Globs.LIKE_ESCAPE))
                        .toArray(Predicate[]::new));
            }
            return exists(cb, query, path, "attributes", (c, a) -> c.and(
                    c.equal(a.get("name"), field),
                    c.or(globs.stream()
                            .map(g -> c.like(c.lower(a.get("value")), Globs.toLike(g), Globs.LIKE_ESCAPE))
                            .toArray(Predicate[]::new))));
        }

        static String core(UserModel user, String field) {
            return switch (field) {
                case "username" -> user.getUsername();
                case "email" -> user.getEmail();
                case "firstName" -> user.getFirstName();
                case "lastName" -> user.getLastName();
                default -> null;
            };
        }
    }

    public static class Flag extends UserCondition {

        private final String flag;
        private final boolean expected;

        public Flag(KeycloakSession session, String param) {
            super(session, param);
            String p = param == null ? "" : param.trim();
            this.expected = !p.startsWith("!");
            this.flag = p.startsWith("!") ? p.substring(1).trim() : p;
        }

        @Override
        protected String name() {
            return "user-flag";
        }

        @Override
        protected boolean valid() {
            return FLAGS.contains(flag);
        }

        @Override
        protected boolean test(UserModel user) {
            boolean actual = "enabled".equals(flag) ? user.isEnabled() : user.isEmailVerified();
            return actual == expected;
        }

        @Override
        protected Predicate predicate(CriteriaBuilder cb, CriteriaQuery<String> query, Root<?> path) {
            return expected ? cb.isTrue(path.get(flag)) : cb.isFalse(path.get(flag));
        }
    }

    public static class RequiredAction extends UserCondition {

        private final List<String> actions;

        public RequiredAction(KeycloakSession session, String param) {
            super(session, param);
            this.actions = Params.list(param);
        }

        @Override
        protected String name() {
            return "has-required-action";
        }

        @Override
        protected boolean valid() {
            return !actions.isEmpty();
        }

        @Override
        protected boolean test(UserModel user) {
            return user.getRequiredActionsStream().anyMatch(actions::contains);
        }

        @Override
        protected Predicate predicate(CriteriaBuilder cb, CriteriaQuery<String> query, Root<?> path) {
            return exists(cb, query, path, "requiredActions", (c, ra) -> ra.get("action").in(actions));
        }
    }

    public static class Credential extends UserCondition {

        private final List<String> types;

        public Credential(KeycloakSession session, String param) {
            super(session, param);
            this.types = Params.list(param).stream().map(s -> s.toLowerCase(Locale.ROOT)).toList();
        }

        @Override
        protected String name() {
            return "has-credential";
        }

        @Override
        protected boolean valid() {
            return !types.isEmpty();
        }

        @Override
        protected boolean test(UserModel user) {
            return types.stream().anyMatch(t -> user.credentialManager().getStoredCredentialsByTypeStream(t).findAny().isPresent());
        }

        @Override
        protected Predicate predicate(CriteriaBuilder cb, CriteriaQuery<String> query, Root<?> path) {
            return exists(cb, query, path, "credentials", (c, cr) -> cr.get("type").in(types));
        }
    }

    public static class CreatedAge extends UserCondition {

        private final boolean within;
        private final Long millis;

        public CreatedAge(KeycloakSession session, String param, boolean within) {
            super(session, param);
            this.within = within;
            Long m;
            try {
                m = Durations.toMillis(param);
            } catch (IllegalArgumentException e) {
                m = null;
            }
            this.millis = m;
        }

        @Override
        protected String name() {
            return within ? "created-within" : "created-older-than";
        }

        @Override
        protected boolean valid() {
            return millis != null;
        }

        @Override
        protected boolean test(UserModel user) {
            Long created = user.getCreatedTimestamp();
            if (created == null) {
                return !within;
            }
            long cutoff = System.currentTimeMillis() - millis;
            return within ? created >= cutoff : created < cutoff;
        }

        @Override
        protected Predicate predicate(CriteriaBuilder cb, CriteriaQuery<String> query, Root<?> path) {
            long cutoff = System.currentTimeMillis() - millis;
            return within
                    ? cb.greaterThanOrEqualTo(path.get("createdTimestamp"), cutoff)
                    : cb.or(cb.isNull(path.get("createdTimestamp")), cb.lessThan(path.get("createdTimestamp"), cutoff));
        }
    }
}
