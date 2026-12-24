package io.github.mohcen.monoflow.step;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.net.URI;
import java.util.Set;
import org.junit.jupiter.api.Test;

class HttpCallStepTest {

    @Test
    void hostAllowList() {
        Set<String> allowed = Set.of("hooks.example.com", "hooks.internal.local:80");
        assertTrue(HttpCallStep.hostAllowed(allowed, URI.create("https://hooks.example.com/x")));
        assertTrue(HttpCallStep.hostAllowed(allowed, URI.create("https://HOOKS.example.com:8443/x")));
        assertTrue(HttpCallStep.hostAllowed(allowed, URI.create("http://hooks.internal.local:80/api")));
        assertFalse(HttpCallStep.hostAllowed(allowed, URI.create("http://hooks.internal.local:8080/api")));
        assertFalse(HttpCallStep.hostAllowed(allowed, URI.create("https://hooks.example.com.evil.io/x")));
        assertFalse(HttpCallStep.hostAllowed(allowed, URI.create("http://169.254.169.254/latest")));
        assertFalse(HttpCallStep.hostAllowed(Set.of(), URI.create("https://hooks.example.com/x")));
    }

    @Test
    void onlyMonoflowEnvVars() {
        assertEquals("MONOFLOW_TOKEN", HttpCallStep.envName(" MONOFLOW_TOKEN "));
        assertNull(HttpCallStep.envName("KC_DB_PASSWORD"));
        assertNull(HttpCallStep.envName("MONOFLOW_"));
        assertNull(HttpCallStep.envName(null));
    }

    @Test
    void signatureCoversTimestampAndBody() {
        String signature = HttpCallStep.signature("secret", "1700000000", "{}");
        assertTrue(signature.startsWith("sha256="));
        assertEquals(71, signature.length());
        assertEquals(signature, HttpCallStep.signature("secret", "1700000000", "{}"));
        assertFalse(signature.equals(HttpCallStep.signature("secret", "1700000001", "{}")));
        assertFalse(signature.equals(HttpCallStep.signature("other", "1700000000", "{}")));
    }
}
