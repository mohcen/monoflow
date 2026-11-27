package io.github.mohcen.monoflow.condition;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import org.junit.jupiter.api.Test;

class EmailDomainWorkflowConditionTest {

    @Test
    void parsesDomainList() {
        assertEquals(List.of("@example.org", "@example.com"),
                EmailDomainWorkflowConditionProvider.parse(" @EXAMPLE.org , example.com,"));
    }

    @Test
    void matchesSuffixIgnoringCase() {
        List<String> s = EmailDomainWorkflowConditionProvider.parse("example.org");
        assertTrue(EmailDomainWorkflowConditionProvider.matches(s, "Driver.One@Example.ORG"));
        assertFalse(EmailDomainWorkflowConditionProvider.matches(s, "driver@example.org.evil.com"));
        assertFalse(EmailDomainWorkflowConditionProvider.matches(s, "driver@notexample.org2"));
        assertFalse(EmailDomainWorkflowConditionProvider.matches(s, null));
    }

    @Test
    void requiresAtSign() {
        List<String> s = EmailDomainWorkflowConditionProvider.parse("example.org");
        assertFalse(EmailDomainWorkflowConditionProvider.matches(s, "userexample.org"));
    }
}
