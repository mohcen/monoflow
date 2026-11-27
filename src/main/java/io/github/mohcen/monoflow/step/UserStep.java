package io.github.mohcen.monoflow.step;

import io.github.mohcen.monoflow.support.Users;
import java.util.List;
import org.keycloak.component.ComponentModel;
import org.keycloak.models.KeycloakSession;
import org.keycloak.models.RealmModel;
import org.keycloak.models.UserModel;
import org.keycloak.models.workflow.WorkflowExecutionContext;
import org.keycloak.models.workflow.WorkflowStepProvider;

public abstract class UserStep implements WorkflowStepProvider {

    protected final KeycloakSession session;
    protected final ComponentModel model;

    protected UserStep(KeycloakSession session, ComponentModel model) {
        this.session = session;
        this.model = model;
    }

    protected abstract void run(WorkflowExecutionContext context, RealmModel realm, UserModel user);

    @Override
    public void run(WorkflowExecutionContext context) {
        RealmModel realm = session.getContext().getRealm();
        UserModel user = Users.of(session, context);
        if (user != null) {
            run(context, realm, user);
        }
    }

    protected String config(String key, String fallback) {
        List<String> v = model.getConfig().get(key);
        return v == null || v.isEmpty() || v.get(0) == null || v.get(0).isBlank() ? fallback : v.get(0);
    }

    protected List<String> configList(String key) {
        List<String> v = model.getConfig().get(key);
        return v == null ? List.of() : v;
    }

    @Override
    public void close() {
    }
}
