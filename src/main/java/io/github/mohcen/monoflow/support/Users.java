package io.github.mohcen.monoflow.support;

import java.util.Map;
import org.keycloak.events.Event;
import org.keycloak.events.admin.AdminEvent;
import org.keycloak.models.KeycloakSession;
import org.keycloak.models.RealmModel;
import org.keycloak.models.UserModel;
import org.keycloak.models.workflow.WorkflowExecutionContext;

public final class Users {

    private Users() {
    }

    public static UserModel of(KeycloakSession session, WorkflowExecutionContext context) {
        RealmModel realm = session.getContext().getRealm();
        if (realm == null || context.getResourceId() == null) {
            return null;
        }
        return session.users().getUserById(realm, context.getResourceId());
    }

    public record EventInfo(String name, String client, String ip, Map<String, String> details) {

        static EventInfo named(String name) {
            return new EventInfo(name, null, null, Map.of());
        }
    }

    public static EventInfo event(WorkflowExecutionContext context) {
        String name = eventName(context);
        if (context.getEvent() != null && context.getEvent().getEvent() instanceof Event e) {
            return new EventInfo(name, e.getClientId(), e.getIpAddress(), e.getDetails() == null ? Map.of() : e.getDetails());
        }
        return EventInfo.named(name);
    }

    public static String eventName(WorkflowExecutionContext context) {
        if (context.getEvent() == null) {
            return "";
        }
        Object e = context.getEvent().getEvent();
        if (e instanceof Event ue) {
            return ue.getType().name();
        }
        if (e instanceof AdminEvent ae) {
            return ae.getResourceTypeAsString() + ":" + ae.getOperationType().name();
        }
        return String.valueOf(context.getEvent().getEventProviderId());
    }
}
