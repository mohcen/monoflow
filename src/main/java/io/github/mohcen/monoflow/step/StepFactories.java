package io.github.mohcen.monoflow.step;

import io.github.mohcen.monoflow.support.Params;
import java.net.http.HttpClient;
import java.time.Duration;
import java.util.Locale;
import java.util.Set;
import java.util.function.BiFunction;
import java.util.stream.Collectors;
import org.keycloak.Config;
import org.keycloak.component.ComponentModel;
import org.keycloak.models.KeycloakSession;
import org.keycloak.models.workflow.ResourceType;
import org.keycloak.models.workflow.WorkflowStepProvider;
import org.keycloak.models.workflow.WorkflowStepProviderFactory;

public final class StepFactories {

    private StepFactories() {
    }

    public abstract static class Base implements WorkflowStepProviderFactory<WorkflowStepProvider> {
        private final String id;
        private final String help;
        private final BiFunction<KeycloakSession, ComponentModel, WorkflowStepProvider> ctor;

        protected Base(String id, String help, BiFunction<KeycloakSession, ComponentModel, WorkflowStepProvider> ctor) {
            this.id = id;
            this.help = help;
            this.ctor = ctor;
        }

        @Override
        public WorkflowStepProvider create(KeycloakSession session, ComponentModel model) {
            return ctor.apply(session, model);
        }

        @Override
        public String getId() {
            return id;
        }

        @Override
        public String getHelpText() {
            return help;
        }

        @Override
        public Set<ResourceType> getSupportedResourceTypes() {
            return Set.of(ResourceType.USERS);
        }
    }

    public static class SetEmailVerified extends Base {
        public SetEmailVerified() {
            super("set-email-verified", "Sets the user's emailVerified flag (with: value=true|false)", Steps.SetEmailVerified::new);
        }
    }

    public static class EnableUser extends Base {
        public EnableUser() {
            super("enable-user", "Enables the user", Steps.EnableUser::new);
        }
    }

    public static class LogoutUser extends Base {
        public LogoutUser() {
            super("logout-user", "Ends all sessions of the user", Steps.LogoutUser::new);
        }
    }

    public static class RemoveCredential extends Base {
        public RemoveCredential() {
            super("remove-credential", "Removes the user's credentials of the given types (with: type=otp)", Steps.RemoveCredential::new);
        }
    }

    public static class SetAttributeTemplate extends Base {
        public SetAttributeTemplate() {
            super("set-user-attribute-template", "Sets user attributes from templates such as ${emailDomain}", Steps.SetAttributeTemplate::new);
        }
    }

    public static class Log extends Base {
        public Log() {
            super("log", "Writes a message to the Keycloak log (with: message, level)", Steps.Log::new);
        }
    }

    public static class HttpCall implements WorkflowStepProviderFactory<WorkflowStepProvider> {

        private Set<String> allowedHosts = Set.of();
        private HttpClient client;

        @Override
        public void init(Config.Scope config) {
            allowedHosts = Params.list(config.get("allowed-hosts")).stream()
                    .map(h -> h.toLowerCase(Locale.ROOT))
                    .collect(Collectors.toUnmodifiableSet());
            client = HttpClient.newBuilder()
                    .connectTimeout(Duration.ofSeconds(5))
                    .followRedirects(HttpClient.Redirect.NEVER)
                    .build();
        }

        @Override
        public WorkflowStepProvider create(KeycloakSession session, ComponentModel model) {
            return new HttpCallStep(session, model, client, allowedHosts, System::getenv);
        }

        @Override
        public String getId() {
            return "http-call";
        }

        @Override
        public String getHelpText() {
            return "Calls an HTTP endpoint on an allow-listed host (with: url, method, body, header.X, header-env.X)";
        }

        @Override
        public Set<ResourceType> getSupportedResourceTypes() {
            return Set.of(ResourceType.USERS);
        }
    }
}
