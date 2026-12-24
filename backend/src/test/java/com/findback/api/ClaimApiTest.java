package com.findback.api;

import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.Map;

import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

class ClaimApiTest extends AbstractApiTest {

    private static final String TODAY = LocalDate.now().toString();

    private String bobToken;

    private String foundItem() throws Exception {
        return createItem(userToken, "FOUND", "Black Phone", "Electronics", "Library", TODAY);
    }

    private void assertItemStatus(String code, String status) throws Exception {
        mvc.perform(get("/api/items/" + code))
                .andExpect(jsonPath("$.status").value(status));
    }

    private String bob() throws Exception {
        if (bobToken == null) {
            bobToken = register("bob@example.com", "Bob");
        }
        return bobToken;
    }

    private void submit(String itemCode) throws Exception {
        mvc.perform(postJson(bob(), "/api/claims", claim(itemCode)))
                .andExpect(status().isCreated());
    }

    @Test
    void submittingAClaimMakesTheItemClaimPendingAndRecordsTheClaimant() throws Exception {
        String item = foundItem();

        mvc.perform(postJson(bob(), "/api/claims", claim(item)))
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", "/api/admin/claims/CL001"))
                .andExpect(jsonPath("$.code").value("CL001"))
                .andExpect(jsonPath("$.itemCode").value(item))
                .andExpect(jsonPath("$.status").value("PENDING"));

        assertItemStatus(item, "CLAIM_PENDING");

        Long claimant = jdbc.queryForObject(
                "select claimant_id from claims where public_code = 'CL001'", Long.class);
        Long bobId = jdbc.queryForObject(
                "select id from users where email = 'bob@example.com'", Long.class);
        org.junit.jupiter.api.Assertions.assertEquals(bobId, claimant);
    }

    @Test
    void duplicateClaimsAreRefused() throws Exception {
        String item = foundItem();
        submit(item);

        mvc.perform(postJson(bob(), "/api/claims", claim(item)))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.message")
                        .value("Item is not available for claiming (status: CLAIM_PENDING)."));
    }

    @Test
    void lostUnknownAndMalformedItemsCannotBeClaimed() throws Exception {
        String lost = createItem(userToken, "LOST", "Wallet", "Accessories", "Cafe", TODAY);

        mvc.perform(postJson(bob(), "/api/claims", claim(lost)))
                .andExpect(status().isConflict());

        mvc.perform(postJson(bob(), "/api/claims", claim("FB999")))
                .andExpect(status().isNotFound());

        mvc.perform(postJson(bob(), "/api/claims", claim("XYZ")))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.fieldErrors.itemCode").exists());

        mvc.perform(postJson(bob(), "/api/claims", Map.of("itemCode", "FB001",
                        "claimantName", " ", "claimantContact", "",
                        "proofDescription", "")))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.fieldErrors.claimantName").exists())
                .andExpect(jsonPath("$.fieldErrors.claimantContact").exists())
                .andExpect(jsonPath("$.fieldErrors.proofDescription").exists());
    }

    @Test
    void closedItemsCannotBeClaimed() throws Exception {
        String item = foundItem();
        jdbc.update("update items set status = 'CLOSED' where public_code = ?", item);

        mvc.perform(postJson(bob(), "/api/claims", claim(item)))
                .andExpect(status().isConflict());
    }

    @Test
    void approvingAClaimApprovesTheItemAndRecordsTheReviewer() throws Exception {
        String item = foundItem();
        submit(item);

        mvc.perform(postAs(adminToken, "/api/admin/claims/CL001/approve"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("APPROVED"))
                .andExpect(jsonPath("$.reviewedAt").exists());

        assertItemStatus(item, "APPROVED");

        Long reviewer = jdbc.queryForObject(
                "select reviewed_by from claims where public_code = 'CL001'", Long.class);
        Long adminId = jdbc.queryForObject(
                "select id from users where email = ?", Long.class, ADMIN_EMAIL);
        org.junit.jupiter.api.Assertions.assertEquals(adminId, reviewer);

        // a decided claim cannot be decided again
        mvc.perform(postAs(adminToken, "/api/admin/claims/CL001/approve"))
                .andExpect(status().isConflict());
        mvc.perform(postJson(adminToken, "/api/admin/claims/CL001/reject", "{\"reason\":\"late\"}"))
                .andExpect(status().isConflict());
    }

    @Test
    void rejectionNeedsAReasonAndReturnsTheItemToFound() throws Exception {
        String item = foundItem();
        submit(item);

        mvc.perform(postJson(adminToken, "/api/admin/claims/CL001/reject", "{\"reason\":\"  \"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.fieldErrors.reason").exists());

        mvc.perform(postJson(adminToken, "/api/admin/claims/CL001/reject", "{}"))
                .andExpect(status().isBadRequest());

        assertItemStatus(item, "CLAIM_PENDING");

        mvc.perform(postJson(adminToken, "/api/admin/claims/CL001/reject",
                        "{\"reason\":\"Proof does not match\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("REJECTED"))
                .andExpect(jsonPath("$.rejectionReason").value("Proof does not match"));

        assertItemStatus(item, "FOUND");

        mvc.perform(getAs(adminToken, "/api/admin/claims/CL001"))
                .andExpect(jsonPath("$.rejectionReason").value("Proof does not match"));

        // the item can be claimed again
        mvc.perform(postJson(bob(), "/api/claims", claim(item)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.code").value("CL002"));
    }

    @Test
    void claimHistoryListsAndFiltersAndSearchesByCode() throws Exception {
        String a = foundItem();
        String b = createItem(userToken, "FOUND", "Wallet", "Accessories", "Cafe", TODAY);
        submit(a);
        submit(b);
        mvc.perform(postAs(adminToken, "/api/admin/claims/CL001/approve"))
                .andExpect(status().isOk());

        mvc.perform(getAs(adminToken, "/api/admin/claims"))
                .andExpect(jsonPath("$", hasSize(2)))
                .andExpect(jsonPath("$[0].code").value("CL002"));   // newest first

        mvc.perform(getAs(adminToken, "/api/admin/claims").param("status", "PENDING"))
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].code").value("CL002"));

        mvc.perform(getAs(adminToken, "/api/admin/claims").param("status", "REJECTED"))
                .andExpect(jsonPath("$", hasSize(0)));

        mvc.perform(getAs(adminToken, "/api/admin/claims/cl001"))
                .andExpect(jsonPath("$.claimantName").value("Amy"))
                .andExpect(jsonPath("$.claimantContact").value("amy@mail.com"));

        mvc.perform(getAs(adminToken, "/api/admin/claims/CL099")).andExpect(status().isNotFound());
        mvc.perform(getAs(adminToken, "/api/admin/claims/zzz")).andExpect(status().isBadRequest());
        mvc.perform(getAs(adminToken, "/api/admin/claims").param("status", "NOPE"))
                .andExpect(status().isBadRequest());
        mvc.perform(postAs(adminToken, "/api/admin/claims/CL099/approve"))
                .andExpect(status().isNotFound());
    }

    @Test
    void itemsWithPendingOrApprovedClaimsLeaveMatching() throws Exception {
        createItem(userToken, "LOST", "Black Phone", "Electronics", "Library", TODAY);
        String found = foundItem();

        mvc.perform(get("/api/matches")).andExpect(jsonPath("$", hasSize(1)));

        submit(found);
        mvc.perform(get("/api/matches")).andExpect(jsonPath("$", hasSize(0)));

        mvc.perform(postJson(adminToken, "/api/admin/claims/CL001/reject", "{\"reason\":\"no\"}"));
        mvc.perform(get("/api/matches")).andExpect(jsonPath("$", hasSize(1)));
    }
}
