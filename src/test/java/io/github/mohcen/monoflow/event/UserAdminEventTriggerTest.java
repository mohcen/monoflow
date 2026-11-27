package io.github.mohcen.monoflow.event;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import org.junit.jupiter.api.Test;

class UserAdminEventTriggerTest {

    @Test
    void userIdFromPath() {
        assertEquals("abc", UserAdminEventTrigger.userIdFromPath("users/abc"));
        assertEquals("abc", UserAdminEventTrigger.userIdFromPath("users/abc/groups/g1"));
        assertEquals("abc", UserAdminEventTrigger.userIdFromPath("users/abc/role-mappings/realm"));
        assertNull(UserAdminEventTrigger.userIdFromPath("users/count"));
        assertNull(UserAdminEventTrigger.userIdFromPath("users/profile"));
        assertNull(UserAdminEventTrigger.userIdFromPath("users/"));
        assertNull(UserAdminEventTrigger.userIdFromPath("groups/abc"));
        assertNull(UserAdminEventTrigger.userIdFromPath(null));
    }

    @Test
    void parseDefaultsToUserResource() {
        assertArrayEquals(new String[]{"USER", "UPDATE"}, UserAdminEventTrigger.parse("update"));
        assertArrayEquals(new String[]{"GROUP_MEMBERSHIP", "CREATE"}, UserAdminEventTrigger.parse("group_membership:create"));
    }

    @Test
    void matching() {
        List<String[]> w = List.of(UserAdminEventTrigger.parse("UPDATE"), UserAdminEventTrigger.parse("GROUP_MEMBERSHIP:*"));
        assertTrue(UserAdminEventTrigger.matches(w, "USER", "UPDATE"));
        assertFalse(UserAdminEventTrigger.matches(w, "USER", "CREATE"));
        assertTrue(UserAdminEventTrigger.matches(w, "GROUP_MEMBERSHIP", "DELETE"));
        assertTrue(UserAdminEventTrigger.matches(List.of(), "USER", "DELETE"));
        assertTrue(UserAdminEventTrigger.matches(List.<String[]>of(UserAdminEventTrigger.parse("*:DELETE")), "REALM_ROLE_MAPPING", "DELETE"));
    }
}
