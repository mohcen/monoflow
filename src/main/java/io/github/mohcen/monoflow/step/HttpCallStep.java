package io.github.mohcen.monoflow.step;

import io.github.mohcen.monoflow.support.Durations;
import io.github.mohcen.monoflow.support.UserTemplate;
import io.github.mohcen.monoflow.support.Users;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.function.Function;
import org.keycloak.component.ComponentModel;
import org.keycloak.models.KeycloakSession;
import org.keycloak.models.RealmModel;
import org.keycloak.models.UserModel;
import org.keycloak.models.workflow.WorkflowExecutionContext;

public class HttpCallStep extends UserStep {

    static final String HEADER = "header.";
    static final String HEADER_ENV = "header-env.";
    static final String ENV_PREFIX = "MONOFLOW_";
    static final Set<String> METHODS = Set.of("GET", "POST", "PUT", "PATCH", "DELETE");

    private final HttpClient client;
    private final Set<String> allowedHosts;
    private final Function<String, String> env;

    public HttpCallStep(KeycloakSession session, ComponentModel model, HttpClient client, Set<String> allowedHosts, Function<String, String> env) {
        super(session, model);
        this.client = client;
        this.allowedHosts = allowedHosts;
        this.env = env;
    }

    static boolean hostAllowed(Set<String> allowed, URI uri) {
        if (uri.getHost() == null) {
            return false;
        }
        String host = uri.getHost().toLowerCase(Locale.ROOT);
        String hostPort = uri.getPort() < 0 ? host : host + ":" + uri.getPort();
        return allowed.contains(host) || allowed.contains(hostPort);
    }

    static String envName(String requested) {
        if (requested == null) {
            return null;
        }
        String n = requested.trim();
        return n.startsWith(ENV_PREFIX) && n.length() > ENV_PREFIX.length() ? n : null;
    }

    @Override
    protected void run(WorkflowExecutionContext context, RealmModel realm, UserModel user) {
        boolean failOnError = Boolean.parseBoolean(config("fail-on-error", "false"));
        try {
            call(context, realm, user);
        } catch (RuntimeException e) {
            Steps.LOG.warnf("http-call failed for user %s: %s", user.getId(), e.getMessage());
            if (failOnError) {
                throw e;
            }
        }
    }

    private void call(WorkflowExecutionContext context, RealmModel realm, UserModel user) {
        String url = config("url", null);
        if (url == null) {
            throw new IllegalStateException("'url' is not set");
        }
        if (url.contains("${")) {
            throw new IllegalStateException("'url' must not contain template variables");
        }
        URI uri = URI.create(url);
        String scheme = uri.getScheme() == null ? "" : uri.getScheme().toLowerCase(Locale.ROOT);
        if (!scheme.equals("https") && !scheme.equals("http")) {
            throw new IllegalStateException("only http and https URLs are allowed");
        }
        if (!hostAllowed(allowedHosts, uri)) {
            throw new IllegalStateException("host '" + uri.getHost() + "' is not in allowed-hosts");
        }
        String method = config("method", "POST").toUpperCase(Locale.ROOT);
        if (!METHODS.contains(method)) {
            throw new IllegalStateException("unsupported method " + method);
        }
        String contentType = config("content-type", "application/json");
        boolean json = contentType.toLowerCase(Locale.ROOT).contains("json");
        String body = UserTemplate.render(config("body", ""), realm, user, Users.eventName(context), json);
        long timeout = Durations.toMillis(config("timeout", "5s"));

        HttpRequest.Builder req = HttpRequest.newBuilder(uri).timeout(Duration.ofMillis(timeout));
        for (Map.Entry<String, List<String>> e : model.getConfig().entrySet()) {
            String k = e.getKey();
            if (e.getValue() == null || e.getValue().isEmpty()) {
                continue;
            }
            if (k.startsWith(HEADER_ENV)) {
                String name = envName(e.getValue().get(0));
                if (name == null) {
                    throw new IllegalStateException("header-env values must name an env var starting with " + ENV_PREFIX);
                }
                String secret = env.apply(name);
                if (secret == null) {
                    throw new IllegalStateException("env var " + name + " is not set");
                }
                req.header(k.substring(HEADER_ENV.length()), secret);
            } else if (k.startsWith(HEADER)) {
                req.header(k.substring(HEADER.length()), UserTemplate.render(e.getValue().get(0), realm, user, Users.eventName(context), false));
            }
        }
        boolean hasBody = !method.equals("GET") && !method.equals("DELETE");
        if (hasBody) {
            req.header("Content-Type", contentType);
        }
        req.method(method, hasBody ? HttpRequest.BodyPublishers.ofString(body) : HttpRequest.BodyPublishers.noBody());

        HttpResponse<Void> resp;
        try {
            resp = client.send(req.build(), HttpResponse.BodyHandlers.discarding());
        } catch (java.io.IOException e) {
            throw new IllegalStateException("request to " + uri.getHost() + " failed: " + e.getClass().getSimpleName());
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException("request to " + uri.getHost() + " interrupted");
        }
        if (resp.statusCode() >= 300) {
            throw new IllegalStateException(method + " " + uri.getHost() + uri.getPath() + " returned " + resp.statusCode());
        }
        Steps.LOG.debugf("http-call: %s %s%s -> %d for user %s", method, uri.getHost(), uri.getPath(), resp.statusCode(), user.getId());
    }
}
