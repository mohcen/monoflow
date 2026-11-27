package io.github.mohcen.monoflow.condition;

import io.github.mohcen.monoflow.support.Users;
import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.CriteriaQuery;
import jakarta.persistence.criteria.Join;
import jakarta.persistence.criteria.Predicate;
import jakarta.persistence.criteria.Root;
import jakarta.persistence.criteria.Subquery;
import java.util.function.BiFunction;
import org.keycloak.models.KeycloakSession;
import org.keycloak.models.UserModel;
import org.keycloak.models.workflow.ResourceType;
import org.keycloak.models.workflow.WorkflowConditionProvider;
import org.keycloak.models.workflow.WorkflowExecutionContext;
import org.keycloak.models.workflow.WorkflowInvalidStateException;

public abstract class UserCondition implements WorkflowConditionProvider {

    protected final KeycloakSession session;
    protected final String param;

    protected UserCondition(KeycloakSession session, String param) {
        this.session = session;
        this.param = param;
    }

    protected abstract String name();

    protected abstract boolean test(UserModel user);

    protected abstract Predicate predicate(CriteriaBuilder cb, CriteriaQuery<String> query, Root<?> path);

    protected abstract boolean valid();

    @Override
    public ResourceType getSupportedResourceType() {
        return ResourceType.USERS;
    }

    @Override
    public boolean evaluate(WorkflowExecutionContext context) {
        validate();
        UserModel user = Users.of(session, context);
        return user != null && test(user);
    }

    @Override
    public Predicate toPredicate(CriteriaBuilder cb, CriteriaQuery<String> query, Root<?> path) {
        validate();
        return predicate(cb, query, path);
    }

    @Override
    public void validate() {
        if (!valid()) {
            throw new WorkflowInvalidStateException("Invalid parameter for " + name() + ": '" + param + "'");
        }
    }

    @Override
    public void close() {
    }

    @SuppressWarnings({"unchecked", "rawtypes"})
    protected static Predicate exists(CriteriaBuilder cb, CriteriaQuery<String> query, Root<?> path, String collection,
                                      BiFunction<CriteriaBuilder, Join<?, ?>, Predicate> where) {
        Subquery<Integer> sq = query.subquery(Integer.class);
        Root correlated = sq.correlate((Root) path);
        Join<?, ?> j = correlated.join(collection);
        sq.select(cb.literal(1)).where(where.apply(cb, j));
        return cb.exists(sq);
    }
}
