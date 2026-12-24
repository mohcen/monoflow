package io.github.mohcen.monoflow.step;

import io.github.mohcen.monoflow.support.Params;
import io.github.mohcen.monoflow.support.UserTemplate;
import io.github.mohcen.monoflow.support.Users;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import org.jboss.logging.Logger;
import org.keycloak.component.ComponentModel;
import org.keycloak.models.KeycloakSession;
import org.keycloak.models.RealmModel;
import org.keycloak.models.UserModel;
import org.keycloak.models.workflow.WorkflowExecutionContext;

public final class Steps {

    static final Logger LOG = Logger.getLogger("io.github.mohcen.monoflow");
    static final Set<String> RESERVED = Set.of("after", "priority", "uses", "with");

    private Steps() {
    }

    public static class SetEmailVerified extends UserStep {
        public SetEmailVerified(KeycloakSession session, ComponentModel model) {
            super(session, model);
        }

        @Override
        protected void run(WorkflowExecutionContext context, RealmModel realm, UserModel user) {
            user.setEmailVerified(Boolean.parseBoolean(config("value", "true")));
        }
    }

    public static class EnableUser extends UserStep {
        public EnableUser(KeycloakSession session, ComponentModel model) {
            super(session, model);
        }

        @Override
        protected void run(WorkflowExecutionContext context, RealmModel realm, UserModel user) {
            user.setEnabled(true);
        }
    }

    public static class LogoutUser extends UserStep {
        public LogoutUser(KeycloakSession session, ComponentModel model) {
            super(session, model);
        }

        @Override
        protected void run(WorkflowExecutionContext context, RealmModel realm, UserModel user) {
            List<org.keycloak.models.UserSessionModel> sessions = session.sessions().getUserSessionsStream(realm, user).toList();
            sessions.forEach(s -> session.sessions().removeUserSession(realm, s));
            LOG.debugf("logout-user: removed %d session(s) for user %s", sessions.size(), user.getId());
        }
    }

    public static class RemoveCredential extends UserStep {
        public RemoveCredential(KeycloakSession session, ComponentModel model) {
            super(session, model);
        }

        @Override
        protected void run(WorkflowExecutionContext context, RealmModel realm, UserModel user) {
            for (String type : Params.list(config("type", ""))) {
                String t = type.toLowerCase(Locale.ROOT);
                List<String> ids = user.credentialManager().getStoredCredentialsByTypeStream(t).map(c -> c.getId()).toList();
                ids.forEach(id -> user.credentialManager().removeStoredCredentialById(id));
                LOG.debugf("remove-credential: removed %d '%s' credential(s) for user %s", ids.size(), t, user.getId());
            }
        }
    }

    public static class SetAttributeTemplate extends UserStep {
        public SetAttributeTemplate(KeycloakSession session, ComponentModel model) {
            super(session, model);
        }

        @Override
        protected void run(WorkflowExecutionContext context, RealmModel realm, UserModel user) {
            Users.EventInfo event = Users.event(context);
            for (Map.Entry<String, List<String>> e : model.getConfig().entrySet()) {
                if (RESERVED.contains(e.getKey()) || e.getValue() == null) {
                    continue;
                }
                List<String> values = e.getValue().stream()
                        .map(v -> UserTemplate.render(v, realm, user, event, false))
                        .toList();
                user.setAttribute(e.getKey(), values);
            }
        }
    }

    public static class Log extends UserStep {
        public Log(KeycloakSession session, ComponentModel model) {
            super(session, model);
        }

        @Override
        protected void run(WorkflowExecutionContext context, RealmModel realm, UserModel user) {
            String msg = UserTemplate.render(config("message", "workflow step for ${username}"), realm, user, Users.event(context), false);
            switch (config("level", "info").toLowerCase(Locale.ROOT)) {
                case "warn" -> LOG.warn(msg);
                case "debug" -> LOG.debug(msg);
                default -> LOG.info(msg);
            }
        }
    }
}
