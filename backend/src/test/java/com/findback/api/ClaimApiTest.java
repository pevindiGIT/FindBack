package com.findback.api;

import org.junit.jupiter.api.Test;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders;

import java.util.Map;

import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@TestPropertySource(properties = "findback.open-admin=true")
class ClaimApiTest extends AbstractApiTest {

    private static final String TODAY = java.time.LocalDate.now().toString();

    private String foundItem() throws Exception {
        return createItem("FOUND", "Black Phone", "Electronics", "Library", TODAY);
    }

    private void assertItemStatus(String code, String status) throws Exception {
        mvc.perform(get("/api/items/" + code))
                .andExpect(jsonPath("$.status").value(status));
    }

    private void submit(String itemCode) throws Exception {
        postJson("/api/claims", claim(itemCode));
    }

    @Test
    void submittingAClaimMakesTheItemClaimPending() throws Exception {
        String item = foundItem();

        mvc.perform(post("/api/claims").contentType("application/json")
                        .content(json.writeValueAsString(claim(item))))
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", "/api/admin/claims/CL001"))
                .andExpect(jsonPath("$.code").value("CL001"))
                .andExpect(jsonPath("$.itemCode").value(item))
                .andExpect(jsonPath("$.status").value("PENDING"));

        assertItemStatus(item, "CLAIM_PENDING");
    }

    @Test
    void duplicateClaimsAreRefused() throws Exception {
        String item = foundItem();
        submit(item);

        mvc.perform(post("/api/claims").contentType("application/json")
                        .content(json.writeValueAsString(claim(item))))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.message")
                        .value("Item is not available for claiming (status: CLAIM_PENDING)."));
    }

    @Test
    void lostUnknownAndMalformedItemsCannotBeClaimed() throws Exception {
        String lost = createItem("LOST", "Wallet", "Accessories", "Cafe", TODAY);

        mvc.perform(post("/api/claims").contentType("application/json")
                        .content(json.writeValueAsString(claim(lost))))
                .andExpect(status().isConflict());

        mvc.perform(post("/api/claims").contentType("application/json")
                        .content(json.writeValueAsString(claim("FB999"))))
                .andExpect(status().isNotFound());

        mvc.perform(post("/api/claims").contentType("application/json")
                        .content(json.writeValueAsString(claim("XYZ"))))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.fieldErrors.itemCode").exists());

        mvc.perform(post("/api/claims").contentType("application/json")
                        .content(json.writeValueAsString(Map.of("itemCode", "FB001",
                                "claimantName", " ", "claimantContact", "",
                                "proofDescription", ""))))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.fieldErrors.claimantName").exists())
                .andExpect(jsonPath("$.fieldErrors.claimantContact").exists())
                .andExpect(jsonPath("$.fieldErrors.proofDescription").exists());
    }

    @Test
    void closedItemsCannotBeClaimed() throws Exception {
        String item = foundItem();
        jdbc.update("update items set status = 'CLOSED' where public_code = ?", item);

        mvc.perform(post("/api/claims").contentType("application/json")
                        .content(json.writeValueAsString(claim(item))))
                .andExpect(status().isConflict());
    }

    @Test
    void approvingAClaimApprovesTheItem() throws Exception {
        String item = foundItem();
        submit(item);

        mvc.perform(post("/api/admin/claims/CL001/approve"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("APPROVED"))
                .andExpect(jsonPath("$.reviewedAt").exists());

        assertItemStatus(item, "APPROVED");

        // a decided claim cannot be decided again
        mvc.perform(post("/api/admin/claims/CL001/approve"))
                .andExpect(status().isConflict());
        mvc.perform(post("/api/admin/claims/CL001/reject")
                        .contentType("application/json").content("{\"reason\":\"late\"}"))
                .andExpect(status().isConflict());
    }

    @Test
    void rejectionNeedsAReasonAndReturnsTheItemToFound() throws Exception {
        String item = foundItem();
        submit(item);

        mvc.perform(post("/api/admin/claims/CL001/reject")
                        .contentType("application/json").content("{\"reason\":\"  \"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.fieldErrors.reason").exists());

        mvc.perform(post("/api/admin/claims/CL001/reject")
                        .contentType("application/json").content("{}"))
                .andExpect(status().isBadRequest());

        // nothing changed yet
        assertItemStatus(item, "CLAIM_PENDING");

        mvc.perform(post("/api/admin/claims/CL001/reject")
                        .contentType("application/json")
                        .content("{\"reason\":\"Proof does not match\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("REJECTED"))
                .andExpect(jsonPath("$.rejectionReason").value("Proof does not match"));

        assertItemStatus(item, "FOUND");

        // reason is persisted and shown in history
        mvc.perform(get("/api/admin/claims/CL001"))
                .andExpect(jsonPath("$.rejectionReason").value("Proof does not match"));

        // the item can be claimed again
        mvc.perform(post("/api/claims").contentType("application/json")
                        .content(json.writeValueAsString(claim(item))))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.code").value("CL002"));
    }

    @Test
    void claimHistoryListsAndFiltersAndSearchesByCode() throws Exception {
        String a = foundItem();
        String b = createItem("FOUND", "Wallet", "Accessories", "Cafe", TODAY);
        submit(a);
        submit(b);
        mvc.perform(post("/api/admin/claims/CL001/approve")).andExpect(status().isOk());

        mvc.perform(get("/api/admin/claims"))
                .andExpect(jsonPath("$", hasSize(2)))
                .andExpect(jsonPath("$[0].code").value("CL002"));   // newest first

        mvc.perform(get("/api/admin/claims").param("status", "PENDING"))
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].code").value("CL002"));

        mvc.perform(get("/api/admin/claims").param("status", "REJECTED"))
                .andExpect(jsonPath("$", hasSize(0)));

        mvc.perform(get("/api/admin/claims/cl001"))
                .andExpect(jsonPath("$.claimantName").value("Amy"))
                .andExpect(jsonPath("$.claimantContact").value("amy@mail.com"));

        mvc.perform(get("/api/admin/claims/CL099")).andExpect(status().isNotFound());
        mvc.perform(get("/api/admin/claims/zzz")).andExpect(status().isBadRequest());
        mvc.perform(get("/api/admin/claims").param("status", "NOPE"))
                .andExpect(status().isBadRequest());
        mvc.perform(post("/api/admin/claims/CL099/approve")).andExpect(status().isNotFound());
    }

    @Test
    void itemsWithPendingOrApprovedClaimsLeaveMatching() throws Exception {
        createItem("LOST", "Black Phone", "Electronics", "Library", TODAY);
        String found = foundItem();

        mvc.perform(get("/api/matches")).andExpect(jsonPath("$", hasSize(1)));

        submit(found);
        mvc.perform(get("/api/matches")).andExpect(jsonPath("$", hasSize(0)));

        mvc.perform(MockMvcRequestBuilders.post("/api/admin/claims/CL001/reject")
                .contentType("application/json").content("{\"reason\":\"no\"}"));
        mvc.perform(get("/api/matches")).andExpect(jsonPath("$", hasSize(1)));
    }
}
