package io.github.mohcen.monoflow.condition;

import org.keycloak.models.KeycloakSession;
import org.keycloak.models.workflow.WorkflowConditionProviderFactory;

public class EmailDomainWorkflowConditionFactory implements WorkflowConditionProviderFactory<EmailDomainWorkflowConditionProvider> {

    public static final String ID = "has-email-domain";

    @Override
    public EmailDomainWorkflowConditionProvider create(KeycloakSession session, String domains) {
        EmailDomainWorkflowConditionProvider provider = new EmailDomainWorkflowConditionProvider(session, domains);
        provider.validate();
        return provider;
    }

    @Override
    public String getId() {
        return ID;
    }
}
