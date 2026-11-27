package io.github.mohcen.monoflow.event;

import io.github.mohcen.monoflow.support.Params;
import java.util.Locale;
import java.util.Set;
import java.util.stream.Collectors;
import org.keycloak.events.Event;
import org.keycloak.events.EventType;
import org.keycloak.models.KeycloakSession;
import org.keycloak.models.workflow.AbstractWorkflowEventProvider;
import org.keycloak.models.workflow.ResourceType;
import org.keycloak.models.workflow.WorkflowExecutionContext;

public class UserEventTrigger extends AbstractWorkflowEventProvider {

    private final Set<EventType> listened;
    private final Set<String> wanted;

    public UserEventTrigger(KeycloakSession session, String configParameter, String providerId, Set<EventType> listened) {
        super(session, configParameter, providerId);
        this.listened = listened;
        this.wanted = Params.list(configParameter).stream()
                .map(s -> s.toUpperCase(Locale.ROOT))
                .collect(Collectors.toSet());
    }

    @Override
    public ResourceType getSupportedResourceType() {
        return ResourceType.USERS;
    }

    @Override
    public boolean supports(Event event) {
        return event != null && event.getUserId() != null && listened.contains(event.getType());
    }

    @Override
    public boolean evaluate(WorkflowExecutionContext context) {
        if (!super.evaluate(context)) {
            return false;
        }
        if (wanted.isEmpty()) {
            return true;
        }
        Object e = context.getEvent().getEvent();
        return e instanceof Event ue && wanted.contains(ue.getType().name());
    }
}
