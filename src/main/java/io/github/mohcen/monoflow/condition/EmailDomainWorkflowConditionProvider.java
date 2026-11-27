package io.github.mohcen.monoflow.condition;

import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.CriteriaQuery;
import jakarta.persistence.criteria.Expression;
import jakarta.persistence.criteria.Predicate;
import jakarta.persistence.criteria.Root;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import org.keycloak.models.KeycloakSession;
import org.keycloak.models.RealmModel;
import org.keycloak.models.UserModel;
import org.keycloak.models.workflow.ResourceType;
import org.keycloak.models.workflow.WorkflowConditionProvider;
import org.keycloak.models.workflow.WorkflowExecutionContext;
import org.keycloak.models.workflow.WorkflowInvalidStateException;

public class EmailDomainWorkflowConditionProvider implements WorkflowConditionProvider {

    private final KeycloakSession session;
    private final List<String> suffixes;

    public EmailDomainWorkflowConditionProvider(KeycloakSession session, String domains) {
        this.session = session;
        this.suffixes = parse(domains);
    }

    static List<String> parse(String domains) {
        if (domains == null) {
            return List.of();
        }
        return Arrays.stream(domains.split(","))
                .map(String::trim)
                .map(d -> d.startsWith("@") ? d.substring(1) : d)
                .filter(d -> !d.isEmpty())
                .map(d -> "@" + d.toLowerCase(Locale.ROOT))
                .toList();
    }

    static boolean matches(List<String> suffixes, String value) {
        if (value == null) {
            return false;
        }
        String v = value.toLowerCase(Locale.ROOT);
        return suffixes.stream().anyMatch(v::endsWith);
    }

    @Override
    public ResourceType getSupportedResourceType() {
        return ResourceType.USERS;
    }

    @Override
    public boolean evaluate(WorkflowExecutionContext context) {
        validate();
        RealmModel realm = session.getContext().getRealm();
        UserModel user = session.users().getUserById(realm, context.getResourceId());
        if (user == null) {
            return false;
        }
        return matches(suffixes, user.getEmail()) || matches(suffixes, user.getUsername());
    }

    @Override
    public Predicate toPredicate(CriteriaBuilder cb, CriteriaQuery<String> query, Root<?> path) {
        validate();
        Expression<String> email = cb.lower(path.get("email"));
        Expression<String> username = cb.lower(path.get("username"));
        Predicate[] any = suffixes.stream()
                .flatMap(s -> java.util.stream.Stream.of(cb.like(email, "%" + s), cb.like(username, "%" + s)))
                .toArray(Predicate[]::new);
        return cb.or(any);
    }

    @Override
    public void validate() {
        if (suffixes.isEmpty()) {
            throw new WorkflowInvalidStateException("has-email-domain needs at least one domain, e.g. has-email-domain(example.com)");
        }
    }

    @Override
    public void close() {
    }
}
