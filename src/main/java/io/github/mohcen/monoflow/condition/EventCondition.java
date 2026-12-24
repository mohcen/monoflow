package io.github.mohcen.monoflow.condition;

import io.github.mohcen.monoflow.support.Globs;
import io.github.mohcen.monoflow.support.Params;
import io.github.mohcen.monoflow.support.Users;
import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.CriteriaQuery;
import jakarta.persistence.criteria.Predicate;
import jakarta.persistence.criteria.Root;
import java.util.List;
import org.keycloak.models.KeycloakSession;
import org.keycloak.models.UserModel;
import org.keycloak.models.workflow.WorkflowExecutionContext;

public class EventCondition extends UserCondition {

    private final String name;
    private final String detail;
    private final List<String> globs;

    public EventCondition(KeycloakSession session, String param, String name) {
        super(session, param);
        this.name = name;
        if (name.equals("event-client")) {
            this.detail = null;
            this.globs = globs(param);
        } else {
            String[] kv = Params.keyValue(param);
            this.detail = kv == null ? null : kv[0];
            this.globs = kv == null ? List.of() : globs(kv[1]);
        }
    }

    private static List<String> globs(String value) {
        return value == null ? List.of() : List.of(value.split("\\|")).stream().map(String::trim).filter(s -> !s.isEmpty()).toList();
    }

    @Override
    protected String name() {
        return name;
    }

    @Override
    protected boolean valid() {
        return !globs.isEmpty();
    }

    @Override
    public boolean evaluate(WorkflowExecutionContext context) {
        validate();
        Users.EventInfo event = Users.event(context);
        return matches(detail == null ? event.client() : event.details().get(detail));
    }

    boolean matches(String value) {
        return value != null && globs.stream().anyMatch(g -> Globs.matches(g, value));
    }

    @Override
    protected boolean test(UserModel user) {
        return false;
    }

    @Override
    protected Predicate predicate(CriteriaBuilder cb, CriteriaQuery<String> query, Root<?> path) {
        return cb.disjunction();
    }
}
