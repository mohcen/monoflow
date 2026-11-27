package io.github.mohcen.monoflow;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import io.github.mohcen.monoflow.support.Durations;
import io.github.mohcen.monoflow.support.Globs;
import io.github.mohcen.monoflow.support.Params;
import io.github.mohcen.monoflow.support.UserTemplate;
import java.util.List;
import org.junit.jupiter.api.Test;

class SupportTest {

    @Test
    void durations() {
        assertEquals(45_000L, Durations.toMillis("45s"));
        assertEquals(600_000L, Durations.toMillis("10m"));
        assertEquals(7_200_000L, Durations.toMillis("2H"));
        assertEquals(2_592_000_000L, Durations.toMillis("30d"));
        assertEquals(604_800_000L, Durations.toMillis("1w"));
        assertThrows(IllegalArgumentException.class, () -> Durations.toMillis("10"));
        assertThrows(IllegalArgumentException.class, () -> Durations.toMillis("xm"));
        assertThrows(IllegalArgumentException.class, () -> Durations.toMillis(""));
    }

    @Test
    void globs() {
        assertTrue(Globs.matches("*@example.org", "Driver@EXAMPLE.org"));
        assertFalse(Globs.matches("*@example.org", "driver@example.org.evil"));
        assertTrue(Globs.matches("op-??", "op-12"));
        assertFalse(Globs.matches("op-??", "op-123"));
        assertTrue(Globs.matches("a.b", "a.b"));
        assertFalse(Globs.matches("a.b", "axb"));
        assertFalse(Globs.matches("*", null));
    }

    @Test
    void globToLikeEscapesWildcards() {
        assertEquals("%@example.org", Globs.toLike("*@EXAMPLE.org"));
        assertEquals("a!%b!_c_", Globs.toLike("a%b_c?"));
        assertEquals("x!!y", Globs.toLike("x!y"));
    }

    @Test
    void params() {
        assertEquals(List.of("a", "b"), Params.list(" a , ,b "));
        assertEquals(List.of(), Params.list(null));
        assertArrayEquals(new String[]{"email", "*@x.y"}, Params.keyValue("email = *@x.y"));
        assertNull(Params.keyValue("email"));
        assertNull(Params.keyValue("=x"));
        assertNull(Params.keyValue("k="));
    }

    @Test
    void templateHelpers() {
        assertEquals("example.org", UserTemplate.emailDomain("A@Example.ORG"));
        assertEquals("", UserTemplate.emailDomain("nodomain"));
        assertEquals("", UserTemplate.emailDomain(null));
        assertEquals("a\\\"b\\\\c\\nd\\u0001", UserTemplate.jsonEscape("a\"b\\c\nd\u0001"));
    }

    @Test
    void templateRenderWithoutUser() {
        assertEquals("x--y", UserTemplate.render("x-${email}-${unknown}y", null, null, "LOGIN", false));
        assertEquals("ev=LOGIN", UserTemplate.render("ev=${event}", null, null, "LOGIN", false));
    }
}
