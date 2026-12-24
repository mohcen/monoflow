package io.github.mohcen.monoflow.condition;

import org.keycloak.models.KeycloakSession;
import org.keycloak.models.workflow.WorkflowConditionProvider;
import org.keycloak.models.workflow.WorkflowConditionProviderFactory;

public final class ConditionFactories {

    private ConditionFactories() {
    }

    static WorkflowConditionProvider checked(UserCondition condition) {
        condition.validate();
        return condition;
    }

    public static class FieldLike implements WorkflowConditionProviderFactory<WorkflowConditionProvider> {
        @Override
        public WorkflowConditionProvider create(KeycloakSession session, String param) {
            return checked(new Conditions.FieldLike(session, param));
        }

        @Override
        public String getId() {
            return "user-field-like";
        }
    }

    public static class Flag implements WorkflowConditionProviderFactory<WorkflowConditionProvider> {
        @Override
        public WorkflowConditionProvider create(KeycloakSession session, String param) {
            return checked(new Conditions.Flag(session, param));
        }

        @Override
        public String getId() {
            return "user-flag";
        }
    }

    public static class RequiredAction implements WorkflowConditionProviderFactory<WorkflowConditionProvider> {
        @Override
        public WorkflowConditionProvider create(KeycloakSession session, String param) {
            return checked(new Conditions.RequiredAction(session, param));
        }

        @Override
        public String getId() {
            return "has-required-action";
        }
    }

    public static class Credential implements WorkflowConditionProviderFactory<WorkflowConditionProvider> {
        @Override
        public WorkflowConditionProvider create(KeycloakSession session, String param) {
            return checked(new Conditions.Credential(session, param));
        }

        @Override
        public String getId() {
            return "has-credential";
        }
    }

    public static class EventClient implements WorkflowConditionProviderFactory<WorkflowConditionProvider> {
        @Override
        public WorkflowConditionProvider create(KeycloakSession session, String param) {
            return checked(new EventCondition(session, param, "event-client"));
        }

        @Override
        public String getId() {
            return "event-client";
        }
    }

    public static class EventDetail implements WorkflowConditionProviderFactory<WorkflowConditionProvider> {
        @Override
        public WorkflowConditionProvider create(KeycloakSession session, String param) {
            return checked(new EventCondition(session, param, "event-detail"));
        }

        @Override
        public String getId() {
            return "event-detail";
        }
    }

    public static class CreatedWithin implements WorkflowConditionProviderFactory<WorkflowConditionProvider> {
        @Override
        public WorkflowConditionProvider create(KeycloakSession session, String param) {
            return checked(new Conditions.CreatedAge(session, param, true));
        }

        @Override
        public String getId() {
            return "created-within";
        }
    }

    public static class CreatedOlderThan implements WorkflowConditionProviderFactory<WorkflowConditionProvider> {
        @Override
        public WorkflowConditionProvider create(KeycloakSession session, String param) {
            return checked(new Conditions.CreatedAge(session, param, false));
        }

        @Override
        public String getId() {
            return "created-older-than";
        }
    }
}
