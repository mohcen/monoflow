package io.github.mohcen.monoflow.event;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Map;
import org.junit.jupiter.api.Test;
import org.keycloak.events.Event;
import org.keycloak.events.EventType;

class SignUpTriggerTest {

    @Test
    void onlyFinishedSignUps() {
        SignUpTrigger trigger = new SignUpTrigger(null, null, "sign-up");
        Event event = new Event();
        event.setUserId("u");
        event.setType(EventType.UPDATE_PROFILE);
        assertFalse(trigger.supports(event));
        event.setDetails(Map.of("monogate_scenario", "guest"));
        assertTrue(trigger.supports(event));
        event.setType(EventType.LOGIN);
        assertFalse(trigger.supports(event));
    }

    @Test
    void picksScenarios() {
        SignUpTrigger trigger = new SignUpTrigger(null, "guest, partner-*", "sign-up");
        assertTrue(trigger.matches("guest"));
        assertTrue(trigger.matches("partner-eu"));
        assertFalse(trigger.matches("default"));
        assertTrue(new SignUpTrigger(null, null, "sign-up").matches("default"));
    }
}
