package com.findback.api;

import com.findback.repository.UserRepository;
import com.findback.service.AdminSeeder;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

import static org.junit.jupiter.api.Assertions.*;

class AdminSeederTest extends AbstractApiTest {

    @Autowired
    private UserRepository users;

    private AdminSeeder seeder(String email, String password) {
        return new AdminSeeder(users, encoder, email, password, "Campus Admin");
    }

    private String roleOf(String email) {
        return jdbc.queryForObject("select role from users where email = ?",
                String.class, email);
    }

    @Test
    void doesNothingWhenNotConfigured() {
        long before = users.count();
        seeder("", "").run(null);
        assertEquals(before, users.count());
    }

    @Test
    void createsAnAdminWithAHashedPassword() throws Exception {
        seeder(" New.Admin@Campus.edu ", "a-long-random-password").run(null);

        assertEquals("ADMIN", roleOf("new.admin@campus.edu"));

        String hash = jdbc.queryForObject(
                "select password_hash from users where email = 'new.admin@campus.edu'",
                String.class);
        assertTrue(hash.startsWith("$2"));
        assertNotEquals("a-long-random-password", hash);

        // and the seeded admin can really log in and use admin endpoints
        String token = login("new.admin@campus.edu", "a-long-random-password");
        mvc.perform(getAs(token, "/api/admin/claims"))
                .andExpect(org.springframework.test.web.servlet.result
                        .MockMvcResultMatchers.status().isOk());
    }

    @Test
    void runningAgainNeverChangesAnExistingAdmin() {
        seeder("boss@campus.edu", "first-long-password").run(null);
        String hash = jdbc.queryForObject(
                "select password_hash from users where email = 'boss@campus.edu'", String.class);

        seeder("boss@campus.edu", "second-long-password").run(null);

        assertEquals(hash, jdbc.queryForObject(
                "select password_hash from users where email = 'boss@campus.edu'", String.class));
        assertEquals(1, jdbc.queryForObject(
                "select count(*) from users where email = 'boss@campus.edu'", Integer.class));
    }

    @Test
    void anExistingNormalUserIsNotPromoted() {
        seeder("alice@example.com", "a-long-random-password").run(null);

        assertEquals("USER", roleOf("alice@example.com"));
    }

    @Test
    void weakOrIncompleteSettingsStopTheStartup() {
        assertThrows(IllegalStateException.class,
                () -> seeder("boss@campus.edu", "short").run(null));
        assertThrows(IllegalStateException.class,
                () -> seeder("boss@campus.edu", "").run(null));
        assertThrows(IllegalStateException.class,
                () -> seeder("", "a-long-random-password").run(null));
        assertThrows(IllegalStateException.class,
                () -> seeder("not-an-email", "a-long-random-password").run(null));

        assertEquals(0, jdbc.queryForObject(
                "select count(*) from users where email = 'boss@campus.edu'", Integer.class));
    }
}
