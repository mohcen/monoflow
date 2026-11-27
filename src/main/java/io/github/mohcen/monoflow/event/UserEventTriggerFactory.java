package io.github.mohcen.monoflow.event;

import io.github.mohcen.monoflow.support.Params;
import java.util.EnumSet;
import java.util.Locale;
import java.util.Set;
import org.keycloak.Config;
import org.keycloak.events.EventType;
import org.keycloak.models.KeycloakSession;
import org.keycloak.models.workflow.WorkflowEventProviderFactory;

public class UserEventTriggerFactory implements WorkflowEventProviderFactory<UserEventTrigger> {

    public static final String ID = "user-event";

    static final Set<EventType> DEFAULT_TYPES = EnumSet.of(
            EventType.REGISTER,
            EventType.LOGIN,
            EventType.LOGIN_ERROR,
            EventType.LOGOUT,
            EventType.VERIFY_EMAIL,
            EventType.SEND_VERIFY_EMAIL,
            EventType.UPDATE_PROFILE,
            EventType.UPDATE_EMAIL,
            EventType.UPDATE_PASSWORD,
            EventType.UPDATE_CREDENTIAL,
            EventType.REMOVE_CREDENTIAL,
            EventType.UPDATE_TOTP,
            EventType.REMOVE_TOTP,
            EventType.RESET_PASSWORD,
            EventType.CUSTOM_REQUIRED_ACTION,
            EventType.DELETE_ACCOUNT,
            EventType.IDENTITY_PROVIDER_LOGIN,
            EventType.IDENTITY_PROVIDER_FIRST_LOGIN,
            EventType.IDENTITY_PROVIDER_LINK_ACCOUNT,
            EventType.FEDERATED_IDENTITY_LINK,
            EventType.REMOVE_FEDERATED_IDENTITY,
            EventType.USER_DISABLED_BY_PERMANENT_LOCKOUT,
            EventType.USER_DISABLED_BY_TEMPORARY_LOCKOUT);

    private Set<EventType> listened = DEFAULT_TYPES;

    @Override
    public void init(Config.Scope config) {
        String types = config.get("types");
        if (types != null && !types.isBlank()) {
            Set<EventType> set = EnumSet.noneOf(EventType.class);
            for (String t : Params.list(types)) {
                set.add(EventType.valueOf(t.toUpperCase(Locale.ROOT)));
            }
            listened = set;
        }
    }

    @Override
    public UserEventTrigger create(KeycloakSession session, String configParameter) {
        return new UserEventTrigger(session, configParameter, ID, listened);
    }

    @Override
    public String getId() {
        return ID;
    }
}
