package com.findback.api;

import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.Map;

import static org.hamcrest.Matchers.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

class ItemApiTest extends AbstractApiTest {

    private static final String TODAY = LocalDate.now().toString();

    @Test
    void reportLostAndFoundItemsGetSequentialCodesAndInitialStatus() throws Exception {
        mvc.perform(postJson(userToken, "/api/items",
                        item("LOST", "Black Phone", "Electronics", "Library", TODAY)))
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", "/api/items/FB001"))
                .andExpect(jsonPath("$.code").value("FB001"))
                .andExpect(jsonPath("$.status").value("LOST"));

        mvc.perform(postJson(userToken, "/api/items",
                        item("FOUND", "Wallet", "Accessories", "Cafe", TODAY)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.code").value("FB002"))
                .andExpect(jsonPath("$.status").value("FOUND"));
    }

    @Test
    void reportedItemIsLinkedToTheLoggedInUser() throws Exception {
        createItem(userToken, "LOST", "Phone", "Electronics", "Library", TODAY);

        Long reporter = jdbc.queryForObject(
                "select reported_by from items where public_code = 'FB001'", Long.class);
        Long alice = jdbc.queryForObject(
                "select id from users where email = 'alice@example.com'", Long.class);

        org.junit.jupiter.api.Assertions.assertEquals(alice, reporter);
    }

    @Test
    void publicResponsesNeverContainContactDetails() throws Exception {
        String code = createItem(userToken, "FOUND", "Wallet", "Accessories", "Cafe", TODAY);

        // anonymous visitors
        mvc.perform(get("/api/items/" + code))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.contact").doesNotExist())
                .andExpect(content().string(not(containsString("secret@mail.com"))));

        mvc.perform(get("/api/items"))
                .andExpect(content().string(not(containsString("secret@mail.com"))));

        // and also for other logged-in users (even admins) on the public API
        mvc.perform(getAs(adminToken, "/api/items"))
                .andExpect(content().string(not(containsString("secret@mail.com"))));
    }

    @Test
    void blankAndMissingFieldsAreRejectedWithFieldErrors() throws Exception {
        Map<String, Object> bad = Map.of("type", "LOST", "name", "   ",
                "category", "", "location", "Library", "eventDate", TODAY,
                "description", "d", "contact", "c");

        mvc.perform(postJson(userToken, "/api/items", bad))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Validation failed."))
                .andExpect(jsonPath("$.fieldErrors.name").exists())
                .andExpect(jsonPath("$.fieldErrors.category").exists())
                .andExpect(jsonPath("$.fieldErrors.location").doesNotExist());
    }

    @Test
    void futureOrMalformedDatesAndUnknownTypesAreRejected() throws Exception {
        String future = LocalDate.now().plusDays(2).toString();

        mvc.perform(postJson(userToken, "/api/items",
                        item("LOST", "Phone", "Electronics", "Library", future)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.fieldErrors.eventDate").exists());

        mvc.perform(postJson(userToken, "/api/items",
                        item("LOST", "Phone", "Electronics", "Library", "2026-13-45")))
                .andExpect(status().isBadRequest());

        mvc.perform(postJson(userToken, "/api/items",
                        item("STOLEN", "Phone", "Electronics", "Library", TODAY)))
                .andExpect(status().isBadRequest());

        mvc.perform(postJson(userToken, "/api/items", "{not json"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void browseFiltersByTypeStatusCategoryAndSearchText() throws Exception {
        createItem(userToken, "LOST", "Black Phone", "Electronics", "Library", TODAY);
        createItem(userToken, "FOUND", "Blue Wallet", "Accessories", "Cafe", TODAY);
        createItem(userToken, "FOUND", "Silver Laptop", "Electronics", "Lab", TODAY);

        mvc.perform(get("/api/items")).andExpect(jsonPath("$", hasSize(3)))
                .andExpect(jsonPath("$[0].code").value("FB003"));   // newest first

        mvc.perform(get("/api/items").param("type", "FOUND"))
                .andExpect(jsonPath("$", hasSize(2)));

        mvc.perform(get("/api/items").param("status", "LOST"))
                .andExpect(jsonPath("$", hasSize(1)));

        mvc.perform(get("/api/items").param("category", "electronics"))
                .andExpect(jsonPath("$", hasSize(2)));

        mvc.perform(get("/api/items").param("q", "WALLET"))
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].name").value("Blue Wallet"));

        mvc.perform(get("/api/items").param("q", "library"))
                .andExpect(jsonPath("$", hasSize(1)));

        mvc.perform(get("/api/items").param("type", "NOPE"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void searchTextWildcardsAreTreatedAsPlainText() throws Exception {
        createItem(userToken, "LOST", "Black Phone", "Electronics", "Library", TODAY);

        mvc.perform(get("/api/items").param("q", "%"))
                .andExpect(jsonPath("$", hasSize(0)));
        mvc.perform(get("/api/items").param("q", "_lack"))
                .andExpect(jsonPath("$", hasSize(0)));
        mvc.perform(get("/api/items").param("q", "lack"))
                .andExpect(jsonPath("$", hasSize(1)));
    }

    @Test
    void frameworkErrorsKeepTheirOwnStatusAndTheSameJsonShape() throws Exception {
        mvc.perform(getAs(userToken, "/api/does-not-exist"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404));

        mvc.perform(as(userToken, org.springframework.test.web.servlet.request
                        .MockMvcRequestBuilders.post("/api/items")
                        .contentType("text/plain").content("x")))
                .andExpect(status().isUnsupportedMediaType())
                .andExpect(jsonPath("$.status").value(415));

        mvc.perform(as(userToken, org.springframework.test.web.servlet.request
                        .MockMvcRequestBuilders.post("/api/items")
                        .contentType("application/json")))
                .andExpect(status().isBadRequest());

        mvc.perform(as(userToken, delete("/api/items/FB001")))
                .andExpect(status().isMethodNotAllowed());
    }

    @Test
    void detailsLookupIsCaseInsensitiveAndValidatesTheCode() throws Exception {
        createItem(userToken, "LOST", "Black Phone", "Electronics", "Library", TODAY);

        mvc.perform(get("/api/items/fb001"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Black Phone"));

        mvc.perform(get("/api/items/FB999")).andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404));

        mvc.perform(get("/api/items/abc")).andExpect(status().isBadRequest());
    }

    @Test
    void matchesForAnItemUseTheV1Rules() throws Exception {
        String lost = createItem(userToken, "LOST", "Black Phone", "Electronics", "Library", TODAY);
        createItem(userToken, "FOUND", "Black Phone", "Electronics", "Library", TODAY);   // 100
        createItem(userToken, "FOUND", "Umbrella", "Electronics", "Library",
                LocalDate.now().minusDays(30).toString());                                // 55
        createItem(userToken, "FOUND", "Umbrella", "Sports", "Gym", TODAY);               // 20, dropped

        mvc.perform(get("/api/items/" + lost + "/matches"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(2)))
                .andExpect(jsonPath("$[0].score").value(100))
                .andExpect(jsonPath("$[0].foundItem.code").value("FB002"))
                .andExpect(jsonPath("$[1].score").value(55))
                .andExpect(content().string(not(containsString("secret@mail.com"))));

        // from the found item's side the same match is visible
        mvc.perform(get("/api/items/FB002/matches"))
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].lostItem.code").value("FB001"));

        mvc.perform(get("/api/matches")).andExpect(jsonPath("$", hasSize(2)));
    }
}
