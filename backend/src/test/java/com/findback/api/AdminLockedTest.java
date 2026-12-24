package com.findback.api;

import org.junit.jupiter.api.Test;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

// Default configuration: admin endpoints are closed until authentication exists.
class AdminLockedTest extends AbstractApiTest {

    @Test
    void adminEndpointsAreForbiddenByDefault() throws Exception {
        mvc.perform(get("/api/admin/claims")).andExpect(status().isForbidden());
        mvc.perform(get("/api/admin/claims/CL001")).andExpect(status().isForbidden());
        mvc.perform(post("/api/admin/claims/CL001/approve")).andExpect(status().isForbidden());
        mvc.perform(post("/api/admin/claims/CL001/reject")
                .contentType("application/json").content("{\"reason\":\"x\"}"))
                .andExpect(status().isForbidden());
    }

    @Test
    void publicEndpointsStayOpen() throws Exception {
        mvc.perform(get("/api/items")).andExpect(status().isOk());
        mvc.perform(get("/api/matches")).andExpect(status().isOk());
    }
}
