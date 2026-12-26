package com.findback.api;

import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.hamcrest.Matchers.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

class AuthorizationApiTest extends AbstractApiTest {

    private static final String TODAY = LocalDate.now().toString();

    // Creates a found item by alice and a claim on it by bob (CL001).
    private String bobToken;

    private void aliceItemAndBobClaim() throws Exception {
        bobToken = register("bob@example.com", "Bob");
        String item = createItem(userToken, "FOUND", "Phone", "Electronics", "Library", TODAY);
        mvc.perform(postJson(bobToken, "/api/claims", claim(item))).andExpect(status().isCreated());
    }

    @Test
    void anonymousUsersCanBrowseButNotReportOrClaim() throws Exception {
        mvc.perform(get("/api/items")).andExpect(status().isOk());
        mvc.perform(get("/api/matches")).andExpect(status().isOk());
        mvc.perform(get("/api/actuator-not-here")).andExpect(status().isUnauthorized());

        mvc.perform(postJson(null, "/api/items",
                        item("LOST", "Phone", "Electronics", "Library", TODAY)))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.status").value(401));

        mvc.perform(postJson(null, "/api/claims", claim("FB001")))
                .andExpect(status().isUnauthorized());

        mvc.perform(get("/api/me")).andExpect(status().isUnauthorized());
        mvc.perform(get("/api/me/items")).andExpect(status().isUnauthorized());
        mvc.perform(get("/api/me/claims")).andExpect(status().isUnauthorized());
    }

    @Test
    void adminEndpointsRejectAnonymousAndNormalUsers() throws Exception {
        aliceItemAndBobClaim();

        String[][] adminCalls = {
                {"GET", "/api/admin/claims"}, {"GET", "/api/admin/claims/CL001"},
                {"POST", "/api/admin/claims/CL001/approve"},
                {"POST", "/api/admin/claims/CL001/reject"}};

        for (String[] call : adminCalls) {
            var anonymous = call[0].equals("GET") ? getAs(null, call[1])
                    : postJson(null, call[1], "{\"reason\":\"x\"}");
            mvc.perform(anonymous).andExpect(status().isUnauthorized());

            for (String token : new String[]{userToken, bobToken}) {
                var asUser = call[0].equals("GET") ? getAs(token, call[1])
                        : postJson(token, call[1], "{\"reason\":\"x\"}");
                mvc.perform(asUser)
                        .andExpect(status().isForbidden())
                        .andExpect(jsonPath("$.status").value(403))
                        .andExpect(content().string(not(containsString("amy@mail.com"))));
            }
        }

        // nothing was changed by the forbidden attempts
        mvc.perform(get("/api/items/FB001")).andExpect(jsonPath("$.status").value("CLAIM_PENDING"));

        // the admin can do all of it
        mvc.perform(getAs(adminToken, "/api/admin/claims")).andExpect(status().isOk());
        mvc.perform(postAs(adminToken, "/api/admin/claims/CL001/approve")).andExpect(status().isOk());
    }

    @Test
    void usersOnlySeeTheirOwnItemsAndTheyIncludeTheOwnContact() throws Exception {
        String bob = register("bob@example.com", "Bob");
        createItem(userToken, "LOST", "Alice Phone", "Electronics", "Library", TODAY);
        createItem(bob, "FOUND", "Bob Wallet", "Accessories", "Cafe", TODAY);

        mvc.perform(getAs(userToken, "/api/me/items"))
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].name").value("Alice Phone"))
                .andExpect(jsonPath("$[0].contact").value("secret@mail.com"));

        mvc.perform(getAs(bob, "/api/me/items"))
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].name").value("Bob Wallet"));

        mvc.perform(getAs(adminToken, "/api/me/items")).andExpect(jsonPath("$", hasSize(0)));
    }

    @Test
    void usersOnlySeeTheirOwnClaims() throws Exception {
        aliceItemAndBobClaim();   // CL001 belongs to bob

        mvc.perform(getAs(bobToken, "/api/me/claims"))
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].code").value("CL001"));

        mvc.perform(getAs(bobToken, "/api/me/claims/cl001"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.proofDescription").value("cracked screen"));

        // alice did not submit it: she sees nothing, and gets the same 404
        // as for a claim that does not exist at all
        mvc.perform(getAs(userToken, "/api/me/claims")).andExpect(jsonPath("$", hasSize(0)));
        mvc.perform(getAs(userToken, "/api/me/claims/CL001")).andExpect(status().isNotFound());
        mvc.perform(getAs(userToken, "/api/me/claims/CL099")).andExpect(status().isNotFound());
        mvc.perform(getAs(userToken, "/api/me/claims/zzz")).andExpect(status().isBadRequest());
    }

    @Test
    void aUserSeesWhyTheirOwnClaimWasRejected() throws Exception {
        aliceItemAndBobClaim();

        mvc.perform(postJson(adminToken, "/api/admin/claims/CL001/reject",
                "{\"reason\":\"Proof does not match\"}")).andExpect(status().isOk());

        mvc.perform(getAs(bobToken, "/api/me/claims/CL001"))
                .andExpect(jsonPath("$.status").value("REJECTED"))
                .andExpect(jsonPath("$.rejectionReason").value("Proof does not match"));
    }

    @Test
    void anAdminCannotReviewTheirOwnClaim() throws Exception {
        String item = createItem(userToken, "FOUND", "Phone", "Electronics", "Library", TODAY);
        mvc.perform(postJson(adminToken, "/api/claims", claim(item)))
                .andExpect(status().isCreated());

        mvc.perform(postAs(adminToken, "/api/admin/claims/CL001/approve"))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.message").value("You cannot review your own claim."));

        mvc.perform(postJson(adminToken, "/api/admin/claims/CL001/reject", "{\"reason\":\"x\"}"))
                .andExpect(status().isForbidden());

        mvc.perform(get("/api/items/" + item)).andExpect(jsonPath("$.status").value("CLAIM_PENDING"));
    }

    @Test
    void roleChangesTakeEffectImmediatelyEvenWithAnOldToken() throws Exception {
        mvc.perform(getAs(adminToken, "/api/admin/claims")).andExpect(status().isOk());

        // admin is demoted: the token still says ADMIN but the database wins
        jdbc.update("update users set role = 'USER' where email = ?", ADMIN_EMAIL);

        mvc.perform(getAs(adminToken, "/api/admin/claims")).andExpect(status().isForbidden());
    }

    @Test
    void adminCanReturnAndCloseItemsButOnlyWhenEligible() throws Exception {
        aliceItemAndBobClaim();   // FB001 is CLAIM_PENDING
        String lost = createItem(userToken, "LOST", "Bag", "Bags", "Gym", TODAY);   // FB002

        // users and anonymous are refused
        for (String token : new String[]{null, userToken, bobToken}) {
            mvc.perform(postJson(token, "/api/admin/items/FB002/close", "{}"))
                    .andExpect(status().is(token == null ? 401 : 403));
        }
        mvc.perform(get("/api/items/" + lost)).andExpect(jsonPath("$.status").value("LOST"));

        // pending claim: neither action allowed
        mvc.perform(postAs(adminToken, "/api/admin/items/FB001/close")).andExpect(status().isConflict());
        mvc.perform(postAs(adminToken, "/api/admin/items/FB001/return")).andExpect(status().isConflict());

        // LOST item cannot be returned, can be closed once
        mvc.perform(postAs(adminToken, "/api/admin/items/FB002/return")).andExpect(status().isConflict());
        mvc.perform(postAs(adminToken, "/api/admin/items/FB002/close"))
                .andExpect(status().isOk()).andExpect(jsonPath("$.status").value("CLOSED"));
        mvc.perform(postAs(adminToken, "/api/admin/items/FB002/close")).andExpect(status().isConflict());

        // approved claim: item can be returned once, then nothing else
        mvc.perform(postAs(adminToken, "/api/admin/claims/CL001/approve")).andExpect(status().isOk());
        mvc.perform(postAs(adminToken, "/api/admin/items/FB001/close")).andExpect(status().isConflict());
        mvc.perform(postAs(adminToken, "/api/admin/items/FB001/return"))
                .andExpect(status().isOk()).andExpect(jsonPath("$.status").value("RETURNED"));
        mvc.perform(postAs(adminToken, "/api/admin/items/FB001/return")).andExpect(status().isConflict());

        mvc.perform(postAs(adminToken, "/api/admin/items/FB099/close")).andExpect(status().isNotFound());
    }
}
