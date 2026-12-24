package io.github.mohcen.monoflow.event;

import io.github.mohcen.monoflow.support.Globs;
import io.github.mohcen.monoflow.support.Params;
import java.util.List;
import org.keycloak.events.Event;
import org.keycloak.events.EventType;
import org.keycloak.models.KeycloakSession;
import org.keycloak.models.workflow.AbstractWorkflowEventProvider;
import org.keycloak.models.workflow.ResourceType;
import org.keycloak.models.workflow.WorkflowExecutionContext;

public class SignUpTrigger extends AbstractWorkflowEventProvider {

    static final String SCENARIO = "monogate_scenario";

    private final List<String> scenarios;

    public SignUpTrigger(KeycloakSession session, String configParameter, String providerId) {
        super(session, configParameter, providerId);
        this.scenarios = Params.list(configParameter);
    }

    @Override
    public ResourceType getSupportedResourceType() {
        return ResourceType.USERS;
    }

    @Override
    public boolean supports(Event event) {
        return event != null && event.getUserId() != null && event.getType() == EventType.UPDATE_PROFILE && scenario(event) != null;
    }

    @Override
    public boolean evaluate(WorkflowExecutionContext context) {
        return super.evaluate(context) && context.getEvent().getEvent() instanceof Event event && matches(scenario(event));
    }

    boolean matches(String scenario) {
        return scenarios.isEmpty() || scenarios.stream().anyMatch(p -> Globs.matches(p, scenario));
    }

    private static String scenario(Event event) {
        return event.getDetails() == null ? null : event.getDetails().get(SCENARIO);
    }
}
