package io.github.mohcen.monoflow.event;

import io.github.mohcen.monoflow.support.Params;
import java.util.List;
import java.util.Locale;
import org.keycloak.events.admin.AdminEvent;
import org.keycloak.models.KeycloakSession;
import org.keycloak.models.workflow.AbstractWorkflowEventProvider;
import org.keycloak.models.workflow.ResourceType;
import org.keycloak.models.workflow.WorkflowEvent;
import org.keycloak.models.workflow.WorkflowExecutionContext;

public class UserAdminEventTrigger extends AbstractWorkflowEventProvider {

    private final List<String[]> wanted;

    public UserAdminEventTrigger(KeycloakSession session, String configParameter, String providerId) {
        super(session, configParameter, providerId);
        this.wanted = Params.list(configParameter).stream().map(UserAdminEventTrigger::parse).toList();
    }

    static String[] parse(String token) {
        String t = token.toUpperCase(Locale.ROOT);
        int i = t.indexOf(':');
        return i < 0 ? new String[]{"USER", t} : new String[]{t.substring(0, i), t.substring(i + 1)};
    }

    static String userIdFromPath(String path) {
        if (path == null || !path.startsWith("users/")) {
            return null;
        }
        String rest = path.substring("users/".length());
        int slash = rest.indexOf('/');
        String id = slash < 0 ? rest : rest.substring(0, slash);
        return id.isEmpty() || "count".equals(id) || "profile".equals(id) ? null : id;
    }

    static boolean matches(List<String[]> wanted, String resourceType, String operation) {
        if (wanted.isEmpty()) {
            return true;
        }
        for (String[] w : wanted) {
            boolean typeOk = "*".equals(w[0]) || w[0].equals(resourceType);
            boolean opOk = "*".equals(w[1]) || w[1].equals(operation);
            if (typeOk && opOk) {
                return true;
            }
        }
        return false;
    }

    @Override
    public ResourceType getSupportedResourceType() {
        return ResourceType.USERS;
    }

    @Override
    public boolean supports(AdminEvent adminEvent) {
        return adminEvent != null && adminEvent.getOperationType() != null && userIdFromPath(adminEvent.getResourcePath()) != null;
    }

    @Override
    public WorkflowEvent create(AdminEvent adminEvent) {
        if (!supports(adminEvent)) {
            return null;
        }
        return new WorkflowEvent(getSupportedResourceType(), userIdFromPath(adminEvent.getResourcePath()), adminEvent, providerId);
    }

    @Override
    public boolean evaluate(WorkflowExecutionContext context) {
        if (!super.evaluate(context)) {
            return false;
        }
        Object e = context.getEvent().getEvent();
        if (!(e instanceof AdminEvent ae)) {
            return false;
        }
        return matches(wanted, ae.getResourceTypeAsString(), ae.getOperationType().name());
    }
}
