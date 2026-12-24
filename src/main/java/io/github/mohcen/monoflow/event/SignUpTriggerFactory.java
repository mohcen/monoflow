package io.github.mohcen.monoflow.event;

import org.keycloak.models.KeycloakSession;
import org.keycloak.models.workflow.WorkflowEventProviderFactory;

public class SignUpTriggerFactory implements WorkflowEventProviderFactory<SignUpTrigger> {

    public static final String ID = "sign-up";

    @Override
    public SignUpTrigger create(KeycloakSession session, String configParameter) {
        return new SignUpTrigger(session, configParameter, ID);
    }

    @Override
    public String getId() {
        return ID;
    }
}
