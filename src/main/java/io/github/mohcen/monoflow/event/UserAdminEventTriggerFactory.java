package io.github.mohcen.monoflow.event;

import org.keycloak.models.KeycloakSession;
import org.keycloak.models.workflow.WorkflowEventProviderFactory;

public class UserAdminEventTriggerFactory implements WorkflowEventProviderFactory<UserAdminEventTrigger> {

    public static final String ID = "user-admin-event";

    @Override
    public UserAdminEventTrigger create(KeycloakSession session, String configParameter) {
        return new UserAdminEventTrigger(session, configParameter, ID);
    }

    @Override
    public String getId() {
        return ID;
    }
}
