package io.github.mohcen.monoflow.condition;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;
import org.keycloak.models.workflow.WorkflowInvalidStateException;

class EventConditionTest {

    @Test
    void matchesClientPatterns() {
        EventCondition condition = new EventCondition(null, "web-*|shop", "event-client");
        assertTrue(condition.matches("web-mobile"));
        assertTrue(condition.matches("shop"));
        assertFalse(condition.matches("partner"));
        assertFalse(condition.matches(null));
    }

    @Test
    void needsAKeyForDetails() {
        assertThrows(WorkflowInvalidStateException.class, () -> new EventCondition(null, "form", "event-detail").validate());
        assertThrows(WorkflowInvalidStateException.class, () -> new EventCondition(null, " ", "event-client").validate());
        assertTrue(new EventCondition(null, "register_method=form", "event-detail").matches("form"));
    }
}
